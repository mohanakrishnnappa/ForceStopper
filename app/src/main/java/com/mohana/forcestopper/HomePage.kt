package com.mohana.forcestopper

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
<<<<<<< Updated upstream
<<<<<<< HEAD
import android.view.animation.DecelerateInterpolator
=======
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
import android.view.animation.DecelerateInterpolator
>>>>>>> Stashed changes
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
import java.util.Calendar

/**
 * Home: header with service status + filter chip, animated hexagon counter,
 * stats strip, three shortcut cards and the KILL bar.
 * The filter chip picks User apps, System apps or both; only those are counted and killed.
<<<<<<< Updated upstream
=======

/**
 * Home: big counter of running apps, three shortcut buttons
 * (App manager / White-list / Running apps) and the KILL button.
 * The filter icon (top right) picks User apps, System apps or both.
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
 */
class HomePage(
    private val a: Activity,
    private val onOpen: (Int) -> Unit,
    private val onFilterChanged: () -> Unit
) {
    private lateinit var hex: HexView
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
    private lateinit var hint: TextView
    private lateinit var chipText: TextView
    private lateinit var dot: View
    private lateinit var status: TextView
    private lateinit var statProt: TextView
    private lateinit var statToday: TextView
    private lateinit var statWeek: TextView
    private lateinit var subMgr: TextView
    private lateinit var subWl: TextView
    private lateinit var subRun: TextView
    private lateinit var killTitle: TextView
    private lateinit var killSub: TextView
    private lateinit var killBtn: LinearLayout

    private val sections = ArrayList<View>()
    private var introPlayed = false
    private var targets: List<AppItem> = emptyList()

    val view: LinearLayout = build()

    private fun build(): LinearLayout {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(12))
        }

        // ---- Header: logo, title + service status, filter chip
<<<<<<< Updated upstream
=======
    private lateinit var caption: TextView
    private lateinit var dot: View
    private lateinit var status: TextView

    private var targets: List<AppItem> = emptyList()

    val view: FrameLayout = build()

    private fun build(): FrameLayout {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val column = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(8))
        }

        // Header: home icon, title, filter icon on the right
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
        header.addView(LogoView(a), a.params(a.dp(40), a.dp(40)))
        val titles = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(a.label("Force Stopper", 19f, Pal.text, true))
        val statusRow = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setOnClickListener { if (ForceStopService.instance == null) a.showAccessibilityDisclosure() }
        }
        dot = View(a)
        statusRow.addView(dot, a.params(a.dp(7), a.dp(7)))
        status = a.label("", 12f, Pal.sub)
        statusRow.addView(status, a.params(wrap, wrap, 0f, 6))
        titles.addView(statusRow, a.params(wrap, wrap, 0f, 0, 2))
        header.addView(titles, a.params(0, wrap, 1f, 12))

        val chip = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.shape(Pal.card, 20)
            setPadding(a.dp(12), a.dp(9), a.dp(14), a.dp(9))
            setOnClickListener { showFilter() }
            pressEffect()
        }
        chip.addView(GlyphView(a, GlyphView.FILTER).apply { color = Pal.accent }, a.params(a.dp(16), a.dp(16)))
        chipText = a.label("", 12f, Pal.text, true)
        chip.addView(chipText, a.params(wrap, wrap, 0f, 8))
        header.addView(chip, a.params(wrap, wrap))
        root.addView(header, a.params(match, wrap))
        sections.add(header)

        // ---- Hero counter (takes all spare height, so it scales on every screen)
        hex = HexView(a)
        root.addView(hex, a.params(match, 0, 1f, 0, 4))
        sections.add(hex)
        hint = a.label("", 13f, Pal.sub).apply { gravity = Gravity.CENTER }
        root.addView(hint, a.params(match, wrap, 0f, 0, 2))
        sections.add(hint)

        // ---- Stats strip
        val strip = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.shape(Pal.card, 18)
            setPadding(a.dp(8), a.dp(12), a.dp(8), a.dp(12))
        }
        strip.addView(statCell("Protected") { statProt = it }, a.params(0, wrap, 1f))
        strip.addView(vDivider(), a.params(a.dp(1), a.dp(28)))
        strip.addView(statCell("Killed today") { statToday = it }, a.params(0, wrap, 1f))
        strip.addView(vDivider(), a.params(a.dp(1), a.dp(28)))
        strip.addView(statCell("Last 7 days") { statWeek = it }, a.params(0, wrap, 1f))
        root.addView(strip, a.params(match, wrap, 0f, 0, 12))
        sections.add(strip)

        // ---- Three shortcut cards (separate from the footer bar)
        val cards = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        cards.addView(
            shortcut(GlyphView.GRID, "App manager", { subMgr = it }) { onOpen(AppsPage.MANAGER) },
            a.params(0, wrap, 1f)
        )
        cards.addView(
            shortcut(GlyphView.SHIELD, "White-list", { subWl = it }) { onOpen(AppsPage.WHITELIST) },
            a.params(0, wrap, 1f, 10)
        )
        cards.addView(
            shortcut(GlyphView.LIST, "Running apps", { subRun = it }) { onOpen(AppsPage.RUNNING) },
            a.params(0, wrap, 1f, 10)
        )
        root.addView(cards, a.params(match, wrap, 0f, 0, 12))
        sections.add(cards)

        // ---- KILL bar: summary on the left, button on the right
        val bar = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(a.dp(4), 0, 0, 0)
        }
        val txt = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        killTitle = a.label("", 16f, Pal.text, true)
        killSub = a.label("", 12f, Pal.sub)
        txt.addView(killTitle)
        txt.addView(killSub)
        bar.addView(txt, a.params(0, wrap, 1f))

        killBtn = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.gradient(Pal.mix(Pal.accent, Color.WHITE, 0.15f), Pal.mix(Pal.accent, Color.BLACK, 0.12f), 28)
            elevation = a.dp(6).toFloat()
            setPadding(a.dp(22), a.dp(15), a.dp(28), a.dp(15))
            setOnClickListener { kill() }
            pressEffect(0.94f)
        }
        killBtn.addView(GlyphView(a, GlyphView.STOP).apply { color = Color.WHITE }, a.params(a.dp(24), a.dp(24)))
        killBtn.addView(
<<<<<<< Updated upstream
=======
        header.addView(GlyphView(a, GlyphView.HOME).apply { color = Pal.sub }, a.params(a.dp(28), a.dp(28)))
        header.addView(a.label("Home", 22f, Pal.text, true), a.params(0, wrap, 1f, 16))
        val filterBtn = FrameLayout(a).apply {
            setOnClickListener { showFilter() }
            addView(
                GlyphView(a, GlyphView.FILTER).apply { color = Pal.sub },
                FrameLayout.LayoutParams(a.dp(26), a.dp(26), Gravity.CENTER)
            )
        }
        header.addView(filterBtn, a.params(a.dp(44), a.dp(44)))
        column.addView(header, a.params(match, wrap))

        // Counter
        val center = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        hex = HexView(a)
        center.addView(hex, a.params(a.dp(250), a.dp(250)))
        caption = a.label("", 13f, Pal.sub).apply { gravity = Gravity.CENTER }
        center.addView(caption, a.params(wrap, wrap, 0f, 0, 10))

        val statusRow = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.shape(Pal.card, 20)
            setPadding(a.dp(14), a.dp(8), a.dp(14), a.dp(8))
            setOnClickListener { if (ForceStopService.instance == null) a.showAccessibilityDisclosure() }
        }
        dot = View(a)
        statusRow.addView(dot, a.params(a.dp(8), a.dp(8)))
        status = a.label("", 12f, Pal.sub)
        statusRow.addView(status, a.params(wrap, wrap, 0f, 8))
        center.addView(statusRow, a.params(wrap, wrap, 0f, 0, 12))
        column.addView(center, a.params(match, 0, 1f))

        column.addView(divider(), a.params(match, a.dp(1)))

        // Three shortcut buttons (separate from the footer bar)
        val buttons = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, a.dp(18), 0, a.dp(18))
        }
        buttons.addView(shortcut(GlyphView.GRID, "App manager") { onOpen(AppsPage.MANAGER) }, a.params(0, wrap, 1f))
        buttons.addView(shortcut(GlyphView.SHIELD, "White-list") { onOpen(AppsPage.WHITELIST) }, a.params(0, wrap, 1f))
        buttons.addView(shortcut(GlyphView.LIST, "Running apps") { onOpen(AppsPage.RUNNING) }, a.params(0, wrap, 1f))
        column.addView(buttons, a.params(match, wrap))

        // room for the KILL button
        column.addView(View(a), a.params(match, a.dp(84)))

        val root = FrameLayout(a)
        root.addView(column, FrameLayout.LayoutParams(match, match))

        // KILL button, bottom right
        val fab = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.shape(Pal.accent, 30)
            elevation = a.dp(6).toFloat()
            setPadding(a.dp(22), a.dp(15), a.dp(28), a.dp(15))
            setOnClickListener { kill() }
        }
        fab.addView(GlyphView(a, GlyphView.STOP).apply { color = Color.WHITE }, a.params(a.dp(24), a.dp(24)))
        fab.addView(
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
            TextView(a).apply {
                text = "KILL"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                letterSpacing = 0.12f
                setTextColor(Color.WHITE)
            },
            a.params(wrap, wrap, 0f, 12)
        )
<<<<<<< Updated upstream
<<<<<<< HEAD
        bar.addView(killBtn, a.params(wrap, wrap))
        root.addView(bar, a.params(match, wrap, 0f, 0, 16))
        sections.add(bar)
=======
        root.addView(
            fab,
            FrameLayout.LayoutParams(wrap, wrap, Gravity.BOTTOM or Gravity.END).apply {
                setMargins(0, 0, a.dp(20), a.dp(20))
            }
        )
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
        bar.addView(killBtn, a.params(wrap, wrap))
        root.addView(bar, a.params(match, wrap, 0f, 0, 16))
        sections.add(bar)
>>>>>>> Stashed changes

        return root
    }

<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
    private fun vDivider() = View(a).apply { setBackgroundColor(Pal.mix(Pal.card, Pal.sub, 0.22f)) }

    private fun statCell(caption: String, out: (TextView) -> Unit): LinearLayout {
        val cell = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val num = a.label("0", 20f, Pal.text, true)
        out(num)
        cell.addView(num)
        cell.addView(a.label(caption, 11f, Pal.sub))
        return cell
    }

    private fun shortcut(kind: Int, title: String, out: (TextView) -> Unit, onClick: () -> Unit): LinearLayout {
        val card = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = a.shape(Pal.card, 18)
            setPadding(a.dp(6), a.dp(14), a.dp(6), a.dp(12))
            setOnClickListener { onClick() }
            pressEffect()
        }
        val circle = FrameLayout(a).apply { background = a.shape(Pal.mix(Pal.card, Pal.accent, 0.16f), 22) }
        circle.addView(
            GlyphView(a, kind).apply { color = Pal.accent },
            FrameLayout.LayoutParams(a.dp(22), a.dp(22), Gravity.CENTER)
        )
        card.addView(circle, a.params(a.dp(44), a.dp(44)))
        card.addView(
            a.label(title, 13f, Pal.text, true).apply { gravity = Gravity.CENTER },
            a.params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 10)
        )
        val sub = a.label("", 11f, Pal.sub).apply { gravity = Gravity.CENTER }
        out(sub)
        card.addView(sub, a.params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 2))
        return card
    }

    /** Called from onResume: service status and kill statistics (the only data that changes outside the app). */
    fun onResume() {
        val on = ForceStopService.instance != null
        status.text = if (on) "Service is on" else "Service is off · tap to enable"
        dot.background = a.shape(if (on) Pal.green else Pal.red, 4)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val today = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val weekStart = cal.timeInMillis
        val kills = Store.kills(a)
        statToday.text = kills.count { it.t >= today }.toString()
        statWeek.text = kills.count { it.t >= weekStart }.toString()
    }

    /** Recalculates everything that depends on the app list, the whitelist and the filter. */
<<<<<<< Updated upstream
=======
    private fun divider() = View(a).apply { setBackgroundColor(Pal.mix(Pal.bg, Pal.sub, 0.2f)) }

    private fun shortcut(kind: Int, text: String, onClick: () -> Unit): LinearLayout {
        val cell = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setOnClickListener { onClick() }
        }
        val circle = FrameLayout(a).apply { background = a.shape(Pal.card, 32) }
        circle.addView(
            GlyphView(a, kind).apply { color = Pal.sub },
            FrameLayout.LayoutParams(a.dp(28), a.dp(28), Gravity.CENTER)
        )
        cell.addView(circle, a.params(a.dp(64), a.dp(64)))
        cell.addView(a.label(text, 13f, Pal.sub), a.params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 8))
        return cell
    }

    /** Service status line. Called from onResume. */
    fun refreshService() {
        val on = ForceStopService.instance != null
        status.text = if (on) "Service is ON" else "Service is OFF. Tap to enable"
        dot.background = a.shape(if (on) Pal.green else Pal.red, 4)
    }

    /** Recalculates the counter from the shared app list, the whitelist and the filter. */
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
    fun render() {
        val user = Store.showUser(a)
        val sys = Store.showSystem(a)
        val wl = Store.whitelist(a)
        val running = AppRepo.running(user, sys)
        targets = running.filter { !wl.contains(it.pkg) }
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
        val n = targets.size
        val skipped = running.size - n
        val loaded = AppRepo.loaded

        hex.caption = if (n == 1) "App" else "Apps"
        if (loaded) hex.setCount(n, true) else hex.invalidate()

        chipText.text = when {
            user && sys -> "User + system"
            sys -> "System apps"
            else -> "User apps"
        }
        hint.text = when {
            !loaded -> "Scanning your apps…"
            skipped > 0 -> "$skipped protected app" + (if (skipped == 1) "" else "s") + " will be skipped"
            n == 0 -> "All clean. Nothing running."
            else -> "Running in the background"
        }

        statProt.text = wl.size.toString()
        subMgr.text = if (loaded) "${AppRepo.apps.size} apps" else "…"
        subWl.text = "${wl.size} protected"
        subRun.text = if (loaded) "${running.size} running" else "…"

        killTitle.text = when {
            !loaded -> "Scanning…"
            n == 0 -> "Nothing to kill"
            else -> "$n app" + (if (n == 1) "" else "s") + " ready"
        }
        val sysCount = targets.count { it.system }
        killSub.text = if (sysCount > 0) "Includes $sysCount system app" + (if (sysCount == 1) "" else "s")
        else "Tap KILL to stop them"
        killBtn.alpha = if (n == 0) 0.5f else 1f

        playIntro()
    }

    /** One-time staggered fade-in of the sections. */
    private fun playIntro() {
        if (introPlayed) return
        introPlayed = true
        val rise = a.dp(14).toFloat()
        sections.forEachIndexed { i, v ->
            if (v === hex) return@forEachIndexed // the hexagon has its own count-up
            v.alpha = 0f
            v.translationY = rise
            v.animate().alpha(1f).translationY(0f)
                .setStartDelay(i * 60L).setDuration(380)
                .setInterpolator(DecelerateInterpolator()).start()
        }
<<<<<<< Updated upstream
=======
        val skipped = running.size - targets.size

        hex.number = if (AppRepo.loaded) targets.size.toString() else "…"
        hex.caption = if (targets.size == 1) "App" else "Apps"
        hex.invalidate()

        val kind = when {
            user && sys -> "User + system apps"
            sys -> "System apps only"
            else -> "User apps only"
        }
        caption.text = if (skipped > 0) "$kind · $skipped protected" else kind
        refreshService()
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
    }

    private fun showFilter() {
        val checked = booleanArrayOf(Store.showUser(a), Store.showSystem(a))
        a.dialog()
            .setTitle("Apps to kill")
            .setMultiChoiceItems(arrayOf("User apps", "System apps"), checked) { _, i, on ->
                checked[i] = on
            }
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Apply") { _, _ ->
                if (!checked[0] && !checked[1]) {
                    Toast.makeText(a, "Pick at least one type", Toast.LENGTH_SHORT).show()
                } else {
                    Store.setFilter(a, checked[0], checked[1])
                    onFilterChanged()
                }
            }
            .show()
    }

    private fun kill() {
        val svc = ForceStopService.instance
        if (svc == null) {
            a.showAccessibilityDisclosure()
            return
        }
        val list = targets
        if (list.isEmpty()) {
            Toast.makeText(a, "No running apps to kill", Toast.LENGTH_SHORT).show()
            return
        }
        val pkgs = list.map { it.pkg }
        val sysCount = list.count { it.system }
        if (sysCount > 0) {
            a.dialog()
                .setTitle("Kill system apps too?")
                .setMessage(
                    "$sysCount of ${list.size} apps are system apps. " +
                            "Stopping them can briefly affect your phone. Continue?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Kill") { _, _ -> svc.start(pkgs) }
                .show()
        } else {
            svc.start(pkgs)
        }
    }
}
