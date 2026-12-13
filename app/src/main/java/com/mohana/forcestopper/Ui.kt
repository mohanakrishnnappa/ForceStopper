package com.mohana.forcestopper

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun Context.shape(color: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
        if (strokeDp > 0) setStroke(dp(strokeDp), strokeColor)
    }

fun Context.label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
    TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

fun Context.stylePill(tv: TextView, active: Boolean) {
    tv.setTextColor(if (active) Color.WHITE else Pal.sub)
    tv.background = if (active) shape(Pal.accent, 20) else shape(Pal.card, 20)
}

fun Context.pill(text: String, active: Boolean, onClick: () -> Unit): TextView =
    TextView(this).apply {
        this.text = text
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setPadding(dp(12), dp(7), dp(12), dp(7))
        setOnClickListener { onClick() }
        stylePill(this, active)
    }

fun Context.params(w: Int, h: Int, weight: Float = 0f, left: Int = 0, top: Int = 0): LinearLayout.LayoutParams =
    LinearLayout.LayoutParams(w, h, weight).apply {
        setMargins(dp(left), dp(top), 0, 0)
    }

fun Context.card(): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = shape(Pal.card, 16)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }

fun Context.dialog(): AlertDialog.Builder =
    AlertDialog.Builder(
        this,
        if (Pal.dark) android.R.style.Theme_Material_Dialog_Alert
        else android.R.style.Theme_Material_Light_Dialog_Alert
    )

/** Prominent disclosure shown before sending the user to the accessibility settings. */
fun Activity.showAccessibilityDisclosure() {
    dialog()
        .setTitle("Accessibility Service API")
        .setMessage(
            "This app uses this API to automate the force-stop operation. " +
                    "The service temporarily accesses window content to locate specific " +
                    "buttons in the system settings. It may perform automated click " +
                    "actions to complete this feature.\n\n" +
                    "Data accessed through this API will never be collected or shared.\n\n" +
                    "Tip: if the switch is greyed out, open this app's App info, tap the " +
                    "three-dot menu and choose \"Allow restricted settings\"."
        )
        .setNegativeButton("Cancel", null)
        .setPositiveButton("Continue") { _, _ ->
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        .show()
}
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes

/** Soft top-left to bottom-right gradient with rounded corners. */
fun Context.gradient(c1: Int, c2: Int, radiusDp: Int): GradientDrawable =
    GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(c1, c2)).apply {
        cornerRadius = dp(radiusDp).toFloat()
    }

/** Gentle "press in" feedback. Clicks still work because the listener never consumes the touch. */
@SuppressLint("ClickableViewAccessibility")
fun View.pressEffect(scale: Float = 0.96f) {
    setOnTouchListener { v, e ->
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> v.animate().scaleX(scale).scaleY(scale).setDuration(90).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
        }
        false
    }
}
<<<<<<< Updated upstream
=======
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
