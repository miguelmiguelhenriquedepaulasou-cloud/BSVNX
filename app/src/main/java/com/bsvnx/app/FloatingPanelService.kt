package com.bsvnx.app

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.CountDownTimer
import android.view.*
import android.widget.*
import android.graphics.Color
import android.view.WindowManager

class FloatingPanelService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var timer: CountDownTimer? = null
    private var remaining = 10
    private var timerText: TextView? = null
    private var privacy = false

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h,
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    )

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val b = TextView(this).apply {
            text = "B"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(0xFF333333.toInt())
            setPadding(18, 12, 18, 12)
        }
        bubble = b
        val p = params(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 160
        }
        wm.addView(b, p)
        b.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0
            var sy = 0
            var downX = 0f
            var downY = 0f
            var moved = false
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                val lp = b.layoutParams as WindowManager.LayoutParams
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        sx = lp.x; sy = lp.y
                        downX = e.rawX; downY = e.rawY
                        moved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (e.rawX - downX).toInt()
                        val dy = (e.rawY - downY).toInt()
                        if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > 8) moved = true
                        lp.x = sx + dx
                        lp.y = sy + dy
                        wm.updateViewLayout(b, lp)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) {
                            if (panel == null) showPanel() else hidePanel()
                        }
                        return true
                    }
                }
                return false
            }
        })
    }

    private fun showPanel() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xEE171717.toInt())
        }
        fun button(s: String, action: () -> Unit) {
            box.addView(Button(this).apply {
                text = s
                setOnClickListener { action() }
            })
        }
        box.addView(TextView(this).apply {
            text = "BSVNX  •  @bsVDNX"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(4, 8, 4, 12)
        })
        timerText = TextView(this).apply {
            text = "Temporizador manual: ${remaining}s"
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8)
        }
        box.addView(timerText)
        button("INICIAR / REINICIAR 10s") {
            timer?.cancel()
            remaining = 10
            updateTimer()
            timer = object : CountDownTimer(10000, 1000) {
                override fun onTick(ms: Long) {
                    remaining = ((ms + 999) / 1000).toInt()
                    updateTimer()
                }
                override fun onFinish() {
                    remaining = 0
                    updateTimer()
                    Toast.makeText(
                        this@FloatingPanelService,
                        "Temporizador finalizado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.start()
        }
        button("PRIVACIDADE DO BSVNX: ${if (privacy) "ATIVA" else "DESATIVADA"}") {
            privacy = !privacy
            (box.getChildAt(3) as? Button)?.text =
                "PRIVACIDADE DO BSVNX: ${if (privacy) "ATIVA" else "DESATIVADA"}"
            val lp = panel?.layoutParams as? WindowManager.LayoutParams
            if (lp != null) {
                if (privacy) lp.flags = lp.flags or WindowManager.LayoutParams.FLAG_SECURE
                else lp.flags = lp.flags and WindowManager.LayoutParams.FLAG_SECURE.inv()
                wm.updateViewLayout(panel, lp)
            }
        }
        button("FECHAR PAINEL") { hidePanel() }
        panel = box
        val lp = params(300, WindowManager.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER
        }
        if (privacy) lp.flags = lp.flags or WindowManager.LayoutParams.FLAG_SECURE
        wm.addView(box, lp)
    }

    private fun updateTimer() {
        timerText?.text = "Temporizador manual: ${remaining}s"
    }

    private fun hidePanel() {
        panel?.let { wm.removeView(it) }
        panel = null
        timerText = null
    }

    override fun onDestroy() {
        timer?.cancel()
        hidePanel()
        bubble?.let { wm.removeView(it) }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
