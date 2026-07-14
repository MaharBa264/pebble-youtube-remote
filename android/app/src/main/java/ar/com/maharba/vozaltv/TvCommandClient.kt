package ar.com.maharba.vozaltv

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.security.MessageDigest

class TvCommandClient {
    fun play(address: String, pairingCode: String, videoId: String) {
        val timestamp = System.currentTimeMillis() / 1000
        val signature = sha256("$pairingCode|$timestamp|$videoId")
        val payload = "PLAY|$timestamp|$videoId|$signature".toByteArray(Charsets.UTF_8)
        DatagramSocket().use { socket ->
            socket.soTimeout = 3_000
            socket.send(DatagramPacket(payload, payload.size, InetAddress.getByName(address), 42424))
            val reply = ByteArray(64)
            val packet = DatagramPacket(reply, reply.size)
            socket.receive(packet)
            val response = String(packet.data, 0, packet.length, Charsets.UTF_8)
            if (response != "OK") throw IllegalStateException(response.removePrefix("ERROR|").ifBlank { "El TV no confirmo" })
        }
    }

    private fun sha256(value: String) = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
