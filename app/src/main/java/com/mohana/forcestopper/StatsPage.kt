package com.mohana.forcestopper

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Tab 2: how many apps were force-stopped in the last 7 days. */
class StatsPage(private val a: Activity) {

    private val box = LinearLayout(a).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(16))
    }

    val view = ScrollView(a).apply {
        isVerticalScrollBarEnabled = false
        addView(box)
    }

    init {
        refresh()
    }

    fun refresh() {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        box.removeAllViews()

        // Day boundaries: 7 days ending today
        val starts = LongArray(8)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        for (i in 0..7) {
            starts[i] = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        val fmt = SimpleDateFormat("EEE", Locale.getDefault())
        val labels = ArrayList<String>()
        for (i in 0..6) labels.add(if (i == 6) "Today" else fmt.format(Date(starts[i])))

        val week = Store.kills(a).filter { it.t >= starts[0] }
        val counts = IntArray(7)
        for (k in week) {
            for (i in 6 downTo 0) {
                if (k.t >= starts[i]) {
                    counts[i]++
                    break
                }
            }
        }

        box.addView(a.label("Stats", 22f, Pal.text, true))
        box.addView(a.label("Apps force-stopped in the last 7 days", 13f, Pal.sub))

        // Summary cards
        val summary = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        fun stat(num: String, cap: String, left: Int) {
            val c = a.card().apply { setPadding(a.dp(14), a.dp(12), a.dp(14), a.dp(12)) }
            c.addView(a.label(num, 26f, Pal.accent, true))
            c.addView(a.label(cap, 12f, Pal.sub))
            summary.addView(c, a.params(0, wrap, 1f, left))
        }
        stat(week.size.toString(), "Total stopped", 0)
        stat(counts[6].toString(), "Today", 8)
        stat(week.map { it.pkg }.toSet().size.toString(), "Different apps", 8)
        box.addView(summary, a.params(match, wrap, 0f, 0, 16))

        // Chart
        val chartCard = a.card()
        chartCard.addView(a.label("Last 7 days", 14f, Pal.text, true))
        chartCard.addView(BarChartView(a, labels, counts), a.params(match, a.dp(190), 0f, 0, 8))
        box.addView(chartCard, a.params(match, wrap, 0f, 0, 12))

        // Most stopped apps
        box.addView(a.label("MOST STOPPED", 12f, Pal.sub, true), a.params(wrap, wrap, 0f, 4, 20))
        if (week.isEmpty()) {
            val empty = a.card()
            empty.addView(a.label("Nothing stopped yet. Tap KILL on the Home tab and your stats will appear here.", 13f, Pal.sub))
            box.addView(empty, a.params(match, wrap, 0f, 0, 8))
        } else {
            val top = week.groupBy { it.pkg }.entries.sortedByDescending { it.value.size }.take(5)
            val max = top[0].value.size
            for (entry in top) {
                val c = entry.value.size
                val row = LinearLayout(a).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = a.shape(Pal.card, 14)
                    setPadding(a.dp(12), a.dp(10), a.dp(14), a.dp(10))
                }
                val icon = ImageView(a)
                try {
                    icon.setImageDrawable(a.packageManager.getApplicationIcon(entry.key))
                } catch (x: Exception) {
                    icon.visibility = View.INVISIBLE
                }
                row.addView(icon, a.params(a.dp(36), a.dp(36)))

                val mid = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
                mid.addView(a.label(entry.value.last().name, 14f, Pal.text, true).apply {
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                })
                val bar = LinearLayout(a).apply {
                    orientation = LinearLayout.HORIZONTAL
                    background = a.shape(Pal.mix(Pal.card, Pal.sub, 0.2f), 3)
                }
                bar.addView(
                    View(a).apply { background = a.shape(Pal.accent, 3) },
                    LinearLayout.LayoutParams(0, a.dp(6), c.toFloat())
                )
                if (max - c > 0) {
                    bar.addView(View(a), LinearLayout.LayoutParams(0, a.dp(6), (max - c).toFloat()))
                }
                mid.addView(bar, a.params(match, a.dp(6), 0f, 0, 6))
                row.addView(mid, a.params(0, wrap, 1f, 12))

                row.addView(a.label(c.toString() + "x", 14f, Pal.accent, true), a.params(wrap, wrap, 0f, 12))
                box.addView(row, a.params(match, wrap, 0f, 0, 8))
            }
        }

        // Reset
        if (week.isNotEmpty()) {
            val reset = a.pill("Reset stats", false) {
                a.dialog()
                    .setTitle("Reset stats?")
                    .setMessage("This clears your 7-day history. It cannot be undone.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Reset") { _, _ ->
                        Store.clearKills(a)
                        refresh()
                    }
                    .show()
            }
            box.addView(reset, a.params(wrap, wrap, 0f, 0, 16))
        }
    }
}
