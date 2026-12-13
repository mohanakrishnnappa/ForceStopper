package com.mohana.forcestopper

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** Shell with the 3-tab footer bar: Stopper, Stats, Settings. */
class MainActivity : Activity() {

    companion object {
        var lastTab = 0
    }

    private lateinit var stopper: StopperPage
    private lateinit var stats: StatsPage
    private lateinit var settings: SettingsPage
    private val pages = ArrayList<View>()
    private val navItems = ArrayList<LinearLayout>()
    private val navIcons = ArrayList<NavIcon>()
    private val navLabels = ArrayList<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Pal.load(this)
        Pal.styleWindow(this)

        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        stopper = StopperPage(this)
        stats = StatsPage(this)
        settings = SettingsPage(this) { recreate() }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Pal.bg)
        }
        val frame = FrameLayout(this)
        pages.add(stopper.view)
        pages.add(stats.view)
        pages.add(settings.view)
        for (p in pages) frame.addView(p, FrameLayout.LayoutParams(match, match))
        root.addView(frame, LinearLayout.LayoutParams(match, 0, 1f))

        val line = View(this).apply { setBackgroundColor(Pal.mix(Pal.bg, Pal.sub, 0.2f)) }
        root.addView(line, LinearLayout.LayoutParams(match, dp(1)))
        root.addView(buildNav(), LinearLayout.LayoutParams(match, wrap))

        setContentView(root)
        select(lastTab)
    }

    override fun onResume() {
        super.onResume()
        stopper.refresh()
        stats.refresh()
        settings.refresh()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (lastTab != 0) select(0) else super.onBackPressed()
    }

    private fun buildNav(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Pal.card)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val names = listOf("Stopper", "Stats", "Settings")
        for (i in names.indices) {
            val icon = NavIcon(this, i)
            val tv = label(names[i], 11f, Pal.sub, true)
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, dp(6), 0, dp(6))
                setOnClickListener { select(i) }
            }
            item.addView(icon, params(dp(24), dp(24)))
            item.addView(tv, params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 2))
            nav.addView(item, params(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, if (i == 0) 0 else 6))
            navItems.add(item)
            navIcons.add(icon)
            navLabels.add(tv)
        }
        return nav
    }

    private fun select(i: Int) {
        lastTab = i
        for (idx in pages.indices) {
            pages[idx].visibility = if (idx == i) View.VISIBLE else View.GONE
            val on = idx == i
            navIcons[idx].color = if (on) Pal.accent else Pal.sub
            navIcons[idx].invalidate()
            navLabels[idx].setTextColor(if (on) Pal.accent else Pal.sub)
            navItems[idx].background = if (on) shape(Pal.mix(Pal.card, Pal.accent, 0.16f), 14) else null
        }
        when (i) {
            0 -> stopper.onShown()
            1 -> stats.refresh()
            else -> settings.refresh()
        }
    }
}
