package com.mohana.forcestopper

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** Shell with the 3-tab footer bar: Home, Stats, Settings. Sub pages open on top of the tabs. */
class MainActivity : Activity() {

    companion object {
        var lastTab = 0
    }

    private lateinit var home: HomePage
    private lateinit var stats: StatsPage
    private lateinit var settings: SettingsPage
    private lateinit var subHost: FrameLayout
    private var sub: AppsPage? = null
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

        home = HomePage(this, { openSub(it) }, { dataChanged() })
        stats = StatsPage(this)
        settings = SettingsPage(this, { recreate() }, { openSub(it) }, { dataChanged() })

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Pal.bg)
        }
        val frame = FrameLayout(this)
        pages.add(home.view)
        pages.add(stats.view)
        pages.add(settings.view)
        for (p in pages) frame.addView(p, FrameLayout.LayoutParams(match, match))
        subHost = FrameLayout(this).apply { visibility = View.GONE }
        frame.addView(subHost, FrameLayout.LayoutParams(match, match))
        root.addView(frame, LinearLayout.LayoutParams(match, 0, 1f))

        val line = View(this).apply { setBackgroundColor(Pal.mix(Pal.bg, Pal.sub, 0.2f)) }
        root.addView(line, LinearLayout.LayoutParams(match, dp(1)))
        root.addView(buildNav(), LinearLayout.LayoutParams(match, wrap))

        setContentView(root)
        select(lastTab)
    }

    override fun onResume() {
        super.onResume()
<<<<<<< Updated upstream
<<<<<<< HEAD
        home.onResume()
=======
        home.refreshService()
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
        home.onResume()
>>>>>>> Stashed changes
        stats.refresh()
        settings.refresh()
        reload()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            sub != null -> closeSub()
            lastTab != 0 -> select(0)
            else -> super.onBackPressed()
        }
    }

    /** Re-reads the installed / running apps, then refreshes every page that shows them. */
    private fun reload() {
        AppRepo.load(this) { dataChanged() }
    }

    /** Whitelist or filter changed: redraw everything that depends on them. */
    private fun dataChanged() {
        home.render()
        settings.refresh()
        sub?.render()
    }

    private fun openSub(mode: Int) {
        val page = AppsPage(this, mode, { closeSub() }, { dataChanged() }, { openSub(AppsPage.MANAGER) })
        sub = page
        subHost.removeAllViews()
        subHost.addView(page.view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        subHost.visibility = View.VISIBLE
        page.render()
    }

    private fun closeSub() {
        sub = null
        subHost.removeAllViews()
        subHost.visibility = View.GONE
    }

    private fun buildNav(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Pal.card)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val names = listOf("Home", "Stats", "Settings")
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
        closeSub()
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
            0 -> home.render()
            1 -> stats.refresh()
            else -> settings.refresh()
        }
    }
}
