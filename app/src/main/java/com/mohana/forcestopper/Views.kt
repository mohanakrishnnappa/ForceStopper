package com.mohana.forcestopper

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/** App logo: accent circle with a white stop square. */
class LogoView(ctx: Context) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val s = minOf(w, h)
        p.style = Paint.Style.FILL
        p.color = Pal.accent
        c.drawCircle(w / 2, h / 2, s / 2, p)
        p.color = Color.WHITE
        c.drawRoundRect(
            RectF(w / 2 - s * 0.185f, h / 2 - s * 0.185f, w / 2 + s * 0.185f, h / 2 + s * 0.185f),
            s * 0.04f, s * 0.04f, p
        )
    }
}

/** Footer icons: 0 = home, 1 = stats, 2 = settings. */
class NavIcon(ctx: Context, private val kind: Int) : View(ctx) {
    var color = Color.GRAY
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.color = color
        when (kind) {
            0 -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.09f
                p.strokeJoin = Paint.Join.ROUND
                p.strokeCap = Paint.Cap.ROUND
                val house = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.9f, h * 0.5f)
                    lineTo(w * 0.78f, h * 0.5f)
                    lineTo(w * 0.78f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.5f)
                    lineTo(w * 0.1f, h * 0.5f)
                    close()
                }
                c.drawPath(house, p)
            }
            1 -> {
                p.style = Paint.Style.FILL
                val fr = floatArrayOf(0.4f, 0.7f, 1f)
                for (i in 0..2) {
                    val l = w * (0.14f + i * 0.28f)
                    val top = h * (0.92f - fr[i] * 0.78f)
                    c.drawRoundRect(RectF(l, top, l + w * 0.2f, h * 0.92f), w * 0.05f, w * 0.05f, p)
                }
            }
            else -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.08f
                p.strokeCap = Paint.Cap.ROUND
                val ys = floatArrayOf(0.25f, 0.5f, 0.75f)
                val xs = floatArrayOf(0.32f, 0.68f, 0.42f)
                for (i in 0..2) {
                    p.style = Paint.Style.STROKE
                    c.drawLine(w * 0.12f, h * ys[i], w * 0.88f, h * ys[i], p)
                    p.style = Paint.Style.FILL
                    c.drawCircle(w * xs[i], h * ys[i], w * 0.11f, p)
                }
            }
        }
    }
}

/** Whitelist shield: outline when off, filled with a tick when on. */
class ShieldView(ctx: Context) : View(ctx) {
    var on = false
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.24f)
            lineTo(w * 0.82f, h * 0.52f)
            quadTo(w * 0.82f, h * 0.80f, w * 0.5f, h * 0.90f)
            quadTo(w * 0.18f, h * 0.80f, w * 0.18f, h * 0.52f)
            lineTo(w * 0.18f, h * 0.24f)
            close()
        }
        p.strokeJoin = Paint.Join.ROUND
        p.strokeCap = Paint.Cap.ROUND
        if (on) {
            p.style = Paint.Style.FILL
            p.color = Pal.accent
            c.drawPath(path, p)
            p.style = Paint.Style.STROKE
            p.color = Color.WHITE
            p.strokeWidth = w * 0.07f
            c.drawLine(w * 0.38f, h * 0.50f, w * 0.47f, h * 0.60f, p)
            c.drawLine(w * 0.47f, h * 0.60f, w * 0.64f, h * 0.40f, p)
        } else {
            p.style = Paint.Style.STROKE
            p.color = Pal.sub
            p.strokeWidth = w * 0.06f
            c.drawPath(path, p)
        }
    }
}

/** Round color swatch for the accent picker. */
class ColorDot(ctx: Context, private val color: Int, private val chosen: Boolean) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val r = minOf(w, h) / 2
        p.style = Paint.Style.FILL
        p.color = color
        c.drawCircle(w / 2, h / 2, if (chosen) r * 0.78f else r * 0.9f, p)
        if (chosen) {
            p.style = Paint.Style.STROKE
            p.color = color
            p.strokeWidth = r * 0.12f
            c.drawCircle(w / 2, h / 2, r * 0.96f, p)
            p.color = Color.WHITE
            p.strokeWidth = r * 0.14f
            p.strokeCap = Paint.Cap.ROUND
            c.drawLine(w * 0.36f, h * 0.52f, w * 0.46f, h * 0.63f, p)
            c.drawLine(w * 0.46f, h * 0.63f, w * 0.66f, h * 0.38f, p)
        }
    }
}

/** 7-day bar chart. */
class BarChartView(ctx: Context, private val labels: List<String>, private val values: IntArray) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        val w = width.toFloat()
        val h = height.toFloat()
        val labelH = 24 * d
        val topPad = 22 * d
        val chartH = h - labelH - topPad
        val maxV = maxOf(values.maxOrNull() ?: 0, 1)
        val n = values.size
        val slot = w / n
        val barW = slot * 0.52f
        val base = topPad + chartH

        p.style = Paint.Style.STROKE
        p.strokeWidth = 1 * d
        p.color = Pal.mix(Pal.card, Pal.sub, 0.3f)
        c.drawLine(0f, base, w, base, p)

        p.style = Paint.Style.FILL
        p.textAlign = Paint.Align.CENTER
        for (i in 0 until n) {
            val cx = slot * i + slot / 2
            val bh = if (values[i] == 0) 3 * d else chartH * values[i] / maxV
            val top = base - bh
            p.color = when {
                values[i] == 0 -> Pal.mix(Pal.card, Pal.sub, 0.3f)
                i == n - 1 -> Pal.accent
                else -> Pal.mix(Pal.card, Pal.accent, 0.6f)
            }
            c.drawRoundRect(RectF(cx - barW / 2, top, cx + barW / 2, base), 6 * d, 6 * d, p)
            if (values[i] > 0) {
                p.color = Pal.text
                p.textSize = 12 * d
                c.drawText(values[i].toString(), cx, top - 5 * d, p)
            }
            p.color = if (i == n - 1) Pal.text else Pal.sub
            p.textSize = 11 * d
            c.drawText(labels[i], cx, h - 6 * d, p)
        }
    }
}

/** Big heptagon with the number of apps inside, like the reference screenshot. */
class HexView(ctx: Context) : View(ctx) {
    var number = "0"
    var caption = "Apps"
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun poly(cx: Float, cy: Float, r: Float): Path {
        val path = Path()
        val n = 7
        for (i in 0 until n) {
            val ang = Math.PI / 2 + i * 2 * Math.PI / n // one corner points down
            val x = cx + (r * Math.cos(ang)).toFloat()
            val y = cy + (r * Math.sin(ang)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2
        val cy = h / 2 - 0.03f * minOf(w, h)
        val r = minOf(w, h) / 2 * 0.94f
        p.pathEffect = CornerPathEffect(r * 0.14f)

        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.5f * d
        p.color = Pal.mix(Pal.bg, Pal.accent, 0.28f)
        c.drawPath(poly(cx, cy, r), p)
        p.color = Pal.mix(Pal.bg, Pal.accent, 0.4f)
        c.drawPath(poly(cx, cy, r * 0.9f), p)

        p.style = Paint.Style.FILL
        p.color = Pal.accent
        c.drawPath(poly(cx, cy, r * 0.78f), p)

        p.pathEffect = null
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.DEFAULT_BOLD
        p.textSize = r * 0.62f
        c.drawText(number, cx, cy + r * 0.1f, p)
        p.typeface = Typeface.DEFAULT
        p.textSize = r * 0.19f
        c.drawText(caption, cx, cy + r * 0.42f, p)
    }
}

/** Small line icons used on the Home page and page headers. */
class GlyphView(ctx: Context, private val kind: Int) : View(ctx) {
    companion object {
        const val HOME = 0
        const val GRID = 1
        const val SHIELD = 2
        const val LIST = 3
        const val FILTER = 4
        const val BACK = 5
        const val STOP = 6
    }

    var color = Color.GRAY
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        p.color = color
        when (kind) {
            HOME -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.09f
                val house = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.9f, h * 0.5f)
                    lineTo(w * 0.78f, h * 0.5f)
                    lineTo(w * 0.78f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.5f)
                    lineTo(w * 0.1f, h * 0.5f)
                    close()
                }
                c.drawPath(house, p)
            }
            GRID -> {
                p.style = Paint.Style.FILL
                for (r in 0..2) for (col in 0..2) {
                    val l = w * (0.14f + col * 0.30f)
                    val t = h * (0.14f + r * 0.30f)
                    c.drawRoundRect(RectF(l, t, l + w * 0.2f, t + h * 0.2f), w * 0.04f, w * 0.04f, p)
                }
            }
            SHIELD -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.10f)
                    lineTo(w * 0.84f, h * 0.23f)
                    lineTo(w * 0.84f, h * 0.52f)
                    quadTo(w * 0.84f, h * 0.82f, w * 0.5f, h * 0.92f)
                    quadTo(w * 0.16f, h * 0.82f, w * 0.16f, h * 0.52f)
                    lineTo(w * 0.16f, h * 0.23f)
                    close()
                }
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.08f
                c.drawPath(path, p)
                c.drawLine(w * 0.36f, h * 0.50f, w * 0.46f, h * 0.61f, p)
                c.drawLine(w * 0.46f, h * 0.61f, w * 0.66f, h * 0.38f, p)
            }
            LIST -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.08f
                val ys = floatArrayOf(0.26f, 0.5f, 0.74f)
                for (y in ys) {
                    p.style = Paint.Style.STROKE
                    c.drawLine(w * 0.44f, h * y, w * 0.9f, h * y, p)
                    p.style = Paint.Style.FILL
                    c.drawCircle(w * 0.2f, h * y, w * 0.07f, p)
                }
            }
            FILTER -> {
                p.strokeWidth = w * 0.08f
                val ys = floatArrayOf(0.25f, 0.5f, 0.75f)
                val xs = floatArrayOf(0.32f, 0.68f, 0.42f)
                for (i in 0..2) {
                    p.style = Paint.Style.STROKE
                    c.drawLine(w * 0.12f, h * ys[i], w * 0.88f, h * ys[i], p)
                    p.style = Paint.Style.FILL
                    c.drawCircle(w * xs[i], h * ys[i], w * 0.11f, p)
                }
            }
            BACK -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.09f
                c.drawLine(w * 0.6f, h * 0.2f, w * 0.3f, h * 0.5f, p)
                c.drawLine(w * 0.3f, h * 0.5f, w * 0.6f, h * 0.8f, p)
                c.drawLine(w * 0.3f, h * 0.5f, w * 0.82f, h * 0.5f, p)
            }
            else -> { // STOP
                p.style = Paint.Style.STROKE
                p.strokeWidth = w * 0.09f
                c.drawCircle(w / 2, h / 2, w * 0.38f, p)
                p.style = Paint.Style.FILL
                c.drawRoundRect(RectF(w * 0.36f, h * 0.36f, w * 0.64f, h * 0.64f), w * 0.05f, w * 0.05f, p)
            }
        }
    }
}
