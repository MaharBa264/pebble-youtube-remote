package ar.com.maharba.vozaltv.tv

import android.app.*
import android.content.Intent
import android.net.Uri
import android.os.IBinder
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.security.MessageDigest
import java.util.concurrent.Executors
import kotlin.math.abs

class TvReceiverService : Service() {
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var running = true
    private var socket: DatagramSocket? = null

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel("receiver", "Receptor Voz al TV", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val pending = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        startForeground(42424, Notification.Builder(this, "receiver")
            .setContentTitle("Voz al TV activo").setContentText("Esperando ordenes del Pebble")
            .setSmallIcon(android.R.drawable.ic_media_play).setContentIntent(pending).build())
        executor.execute(::listen)
    }

    private fun listen() {
        val code = getSharedPreferences("receiver", MODE_PRIVATE).getString("code", "") ?: ""
        runCatching {
            DatagramSocket(42424).use { server ->
                socket = server
                while (running) {
                    val buffer = ByteArray(1024)
                    val packet = DatagramPacket(buffer, buffer.size)
                    server.receive(packet)
                    val response = handle(String(packet.data, 0, packet.length, Charsets.UTF_8), code)
                    val bytes = response.toByteArray(Charsets.UTF_8)
                    server.send(DatagramPacket(bytes, bytes.size, packet.address, packet.port))
                }
            }
        }
    }

    private fun handle(command: String, code: String): String {
        val fields = command.split('|')
        if (fields.size != 4 || fields[0] != "PLAY") return "ERROR|Orden invalida"
        val timestamp = fields[1].toLongOrNull() ?: return "ERROR|Hora invalida"
        if (abs(System.currentTimeMillis() / 1000 - timestamp) > 60) return "ERROR|Orden vencida"
        val videoId = fields[2]
        if (!videoId.matches(Regex("[A-Za-z0-9_-]{11}"))) return "ERROR|Video invalido"
        val expected = sha256("$code|$timestamp|$videoId")
        if (!MessageDigest.isEqual(expected.toByteArray(), fields[3].toByteArray())) return "ERROR|Codigo incorrecto"
        openYouTube(videoId)
        return "OK"
    }

    private fun openYouTube(videoId: String) {
        val web = Uri.parse("https://www.youtube.com/watch?v=$videoId")
        val direct = Intent(Intent.ACTION_VIEW, web).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); setPackage("com.google.android.youtube.tv")
        }
        runCatching { startActivity(direct) }.onFailure {
            startActivity(Intent(Intent.ACTION_VIEW, web).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun sha256(value: String) = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    override fun onDestroy() {
        running = false; socket?.close(); executor.shutdownNow(); super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
