package ar.com.maharba.vozaltv.tv

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.net.Inet4Address
import java.net.NetworkInterface
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("receiver", MODE_PRIVATE)
        val code = prefs.getString("code", null) ?: Random.nextInt(100000, 999999).toString().also {
            prefs.edit().putString("code", it).apply()
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(80, 50, 80, 50); setBackgroundColor(Color.rgb(16, 16, 16))
        }
        layout.addView(TextView(this).apply {
            text = "Voz al TV"; textSize = 38f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }, matchWrap())
        layout.addView(TextView(this).apply {
            text = "Codigo de vinculacion\n$code"; textSize = 30f
            setTextColor(Color.rgb(239, 83, 80)); gravity = Gravity.CENTER; setPadding(0, 35, 0, 20)
        }, matchWrap())
        layout.addView(TextView(this).apply {
            text = "Direccion del TV: ${localAddress()}"; textSize = 22f
            setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }, matchWrap())
        status = TextView(this).apply {
            textSize = 20f; setTextColor(Color.WHITE); gravity = Gravity.CENTER; setPadding(0, 25, 0, 25)
        }
        layout.addView(status, matchWrap())
        layout.addView(Button(this).apply {
            text = "Habilitar y empezar"; setOnClickListener { enableReceiver() }
        }, matchWrap())
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        if (Settings.canDrawOverlays(this)) startReceiver()
        else status.text = "Falta permitir Mostrar sobre otras aplicaciones"
    }

    private fun enableReceiver() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else startReceiver()
    }

    private fun startReceiver() {
        ContextCompat.startForegroundService(this, Intent(this, TvReceiverService::class.java))
        status.text = "Receptor activo. Ya podes volver a YouTube."
    }

    private fun localAddress(): String = runCatching {
        NetworkInterface.getNetworkInterfaces().toList().flatMap { it.inetAddresses.toList() }
            .first { !it.isLoopbackAddress && it is Inet4Address }.hostAddress ?: "No encontrada"
    }.getOrDefault("No encontrada")

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
}

