package com.mohana.forcestopper

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class SplashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Pal.load(this)
        Pal.styleWindow(this)
        val d = resources.displayMetrics.density

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Pal.bg)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.splash_icon)
            alpha = 0f
            scaleX = 0.5f
            scaleY = 0.5f
        }
        root.addView(logo, LinearLayout.LayoutParams((180 * d).toInt(), (180 * d).toInt()))

        val tagline = TextView(this).apply {
            text = "Stop background apps in one tap"
            textSize = 14f
            setTextColor(Pal.sub)
            gravity = Gravity.CENTER
            alpha = 0f
            translationY = 24 * d
            setPadding(0, (16 * d).toInt(), 0, 0)
        }
        root.addView(tagline)

        setContentView(root)

        logo.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(700).setInterpolator(OvershootInterpolator()).start()
        tagline.animate().alpha(1f).translationY(0f)
            .setStartDelay(550).setDuration(500).start()

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }, 1800)
    }
}
