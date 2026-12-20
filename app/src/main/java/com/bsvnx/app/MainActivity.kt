package com.bsvnx.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 24, 28, 24)
            setBackgroundColor(0xFF101010.toInt())
        }
        fun label(s: String, size: Float = 18f) = TextView(this).apply {
            text = s
            textSize = size
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }
        root.addView(label("BSVNX", 30f))
        root.addView(label("Painel flutuante • Android 11+", 14f))
        root.addView(label("Utilitários independentes. Não altera o Brawl Stars.", 13f))
        val start = Button(this).apply { text = "ATIVAR PAINEL FLUTUANTE" }
        start.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val i = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(i)
                Toast.makeText(
                    this,
                    "Autorize aparecer sobre outros apps e volte aqui.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                startService(Intent(this, FloatingPanelService::class.java))
                Toast.makeText(this, "Painel ativado.", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(start)
        val stop = Button(this).apply { text = "DESATIVAR PAINEL" }
        stop.setOnClickListener {
            stopService(Intent(this, FloatingPanelService::class.java))
        }
        root.addView(stop)
        root.addView(label(
            "A opção de privacidade protege somente a janela do BSVNX; não oculta outros apps.",
            12f
        ))
        setContentView(root)
    }
}
