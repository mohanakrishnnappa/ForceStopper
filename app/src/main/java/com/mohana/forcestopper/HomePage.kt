package com.mohana.forcestopper

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Home: big counter of running apps, three shortcut buttons
 * (App manager / White-list / Running apps) and the KILL button.
 * The filter icon (top right) picks User apps, System apps or both.
 */
class HomePage(
    private val a: Activity,
    private val onOpen: (Int) -> Unit,
    private val onFilterChanged: () -> Unit
) {
    private lateinit var hex: HexView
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
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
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
            TextView(a).apply {
                text = "KILL"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                letterSpacing = 0.12f
                setTextColor(Color.WHITE)
            },
            a.params(wrap, wrap, 0f, 12)
        )
        root.addView(
            fab,
            FrameLayout.LayoutParams(wrap, wrap, Gravity.BOTTOM or Gravity.END).apply {
                setMargins(0, 0, a.dp(20), a.dp(20))
            }
        )

        return root
    }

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
    fun render() {
        val user = Store.showUser(a)
        val sys = Store.showSystem(a)
        val wl = Store.whitelist(a)
        val running = AppRepo.running(user, sys)
        targets = running.filter { !wl.contains(it.pkg) }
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
