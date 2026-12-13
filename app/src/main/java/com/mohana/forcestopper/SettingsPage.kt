package com.mohana.forcestopper

import android.app.Activity
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Tab 3: theme (system / light / dark), accent color and protected (whitelist) apps. */
class SettingsPage(
    private val a: Activity,
    private val onThemeChanged: () -> Unit,
    private val onOpen: (Int) -> Unit,
    private val onChanged: () -> Unit
) {

    private val wlCount: TextView = a.label("", 13f, Pal.sub)

    val view: ScrollView

    init {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val box = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(16))
        }
        box.addView(a.label("Settings", 22f, Pal.text, true))
        box.addView(a.label("Make the app look the way you like", 13f, Pal.sub))

        // Theme mode
        box.addView(a.label("THEME", 12f, Pal.sub, true), a.params(wrap, wrap, 0f, 4, 20))
        val themeCard = a.card()
        val seg = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        val modes = listOf("System", "Light", "Dark")
        val cur = Store.themeMode(a)
        for (i in modes.indices) {
            val b = a.pill(modes[i], i == cur) {
                if (i != Store.themeMode(a)) {
                    Store.setThemeMode(a, i)
                    onThemeChanged()
                }
            }
            b.textSize = 13f
            b.setPadding(a.dp(12), a.dp(11), a.dp(12), a.dp(11))
            seg.addView(b, a.params(0, wrap, 1f, if (i == 0) 0 else 8))
        }
        themeCard.addView(seg)
        themeCard.addView(
            a.label("System follows your phone's dark mode setting.", 12f, Pal.sub),
            a.params(wrap, wrap, 0f, 0, 10)
        )
        box.addView(themeCard, a.params(match, wrap, 0f, 0, 8))

        // Accent color
        box.addView(a.label("ACCENT COLOR", 12f, Pal.sub, true), a.params(wrap, wrap, 0f, 4, 20))
        val colorCard = a.card()
        val grid = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        val chosen = Store.accent(a)
        for (i in Pal.accentHex.indices) {
            val cell = LinearLayout(a).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setOnClickListener {
                    if (i != Store.accent(a)) {
                        Store.setAccent(a, i)
                        onThemeChanged()
                    }
                }
            }
            val dotColor = android.graphics.Color.parseColor(Pal.accentHex[i])
            cell.addView(ColorDot(a, dotColor, i == chosen), a.params(a.dp(44), a.dp(44)))
            cell.addView(
                a.label(Pal.accentNames[i], 10f, if (i == chosen) Pal.text else Pal.sub),
                a.params(wrap, wrap, 0f, 0, 4)
            )
            grid.addView(cell, a.params(0, wrap, 1f))
        }
        colorCard.addView(grid)
        box.addView(colorCard, a.params(match, wrap, 0f, 0, 8))

        // Protected apps (whitelist)
        box.addView(a.label("PROTECTED APPS", 12f, Pal.sub, true), a.params(wrap, wrap, 0f, 4, 20))
        val wlCard = a.card()
        val wlTexts = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        wlTexts.addView(a.label("White-list", 15f, Pal.text, true))
        wlTexts.addView(wlCount)
        wlCard.addView(wlTexts)
        val wlButtons = LinearLayout(a).apply { orientation = LinearLayout.HORIZONTAL }
        wlButtons.addView(a.pill("Add apps", true) { onOpen(AppsPage.MANAGER) }, a.params(wrap, wrap))
        wlButtons.addView(a.pill("View list", false) { onOpen(AppsPage.WHITELIST) }, a.params(wrap, wrap, 0f, 8))
        wlButtons.addView(a.pill("Clear all", false) {
            if (Store.whitelist(a).isEmpty()) return@pill
            a.dialog()
                .setTitle("Clear whitelist?")
                .setMessage("All protected apps can be killed again.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear") { _, _ ->
                    Store.clearWhitelist(a)
                    onChanged()
                }
                .show()
        }, a.params(wrap, wrap, 0f, 8))
        wlCard.addView(wlButtons, a.params(wrap, wrap, 0f, 0, 12))
        wlCard.addView(
            a.label("Protected apps are never killed. Pick them with Add apps, or tap a shield in the App manager. Remove protection from the White-list page on Home.", 12f, Pal.sub),
            a.params(wrap, wrap, 0f, 0, 10)
        )
        box.addView(wlCard, a.params(match, wrap, 0f, 0, 8))

        // About
        val version = try {
            a.packageManager.getPackageInfo(a.packageName, 0).versionName
        } catch (e: Exception) {
            ""
        }
        box.addView(
            a.label("Force Stopper v$version", 12f, Pal.sub).apply { gravity = Gravity.CENTER },
            a.params(match, wrap, 0f, 0, 24)
        )

        view = ScrollView(a).apply {
            isVerticalScrollBarEnabled = false
            addView(box)
        }
        refresh()
    }

    fun refresh() {
        val n = Store.whitelist(a).size
        wlCount.text = if (n == 0) "No apps protected yet" else "$n app" + (if (n == 1) "" else "s") + " protected"
    }
}
