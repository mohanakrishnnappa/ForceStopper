package com.mohana.forcestopper

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

/**
 * Sub page opened from Home or Settings.
 *  MANAGER   - every app, protected ones carry a "Protected" badge, tap the shield to protect.
 *  WHITELIST - only protected apps, tap the shield to remove protection (asks first).
 *  RUNNING   - running apps for the current User / System filter.
 */
class AppsPage(
    private val a: Activity,
    private val mode: Int,
    private val onBack: () -> Unit,
    private val onChanged: () -> Unit,
    private val onAdd: () -> Unit
) {
    companion object {
        const val MANAGER = 0
        const val WHITELIST = 1
        const val RUNNING = 2
    }

    private class Holder(
        val icon: ImageView,
        val name: TextView,
        val badge: TextView,
        val sub: TextView,
        val shield: ShieldView,
        val stop: View
    )

    private lateinit var subtitle: TextView
    private lateinit var search: EditText
    private lateinit var emptyText: TextView
    private lateinit var protectedToggle: TextView
    private var showProtected = false // Running apps page: protected apps stay hidden until tapped

    private var items: List<AppItem> = emptyList()
    private var wl: Set<String> = emptySet()
    private val adapter = AppAdapter()

    val view: LinearLayout = build()

    private fun build(): LinearLayout {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Pal.bg)
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(8))
            isClickable = true // swallow touches so the page underneath never reacts
        }

        // Header
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = FrameLayout(a).apply {
            setOnClickListener { onBack() }
            addView(
                GlyphView(a, GlyphView.BACK).apply { color = Pal.text },
                FrameLayout.LayoutParams(a.dp(26), a.dp(26), Gravity.CENTER)
            )
        }
        header.addView(back, a.params(a.dp(40), a.dp(40)))
        val titles = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(
            a.label(
                when (mode) {
                    MANAGER -> "App manager"
                    WHITELIST -> "White-list"
                    else -> "Running apps"
                }, 22f, Pal.text, true
            )
        )
        subtitle = a.label("", 13f, Pal.sub)
        titles.addView(subtitle)
        header.addView(titles, a.params(0, wrap, 1f, 6))
        if (mode == WHITELIST) {
            header.addView(a.pill("Add apps", true) { onAdd() }, a.params(wrap, wrap))
        }
        root.addView(header, a.params(match, wrap))

        // Search
        search = EditText(a).apply {
            hint = "Search apps"
            setHintTextColor(Pal.sub)
            setTextColor(Pal.text)
            textSize = 15f
            isSingleLine = true
            background = a.shape(Pal.card, 14)
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
                override fun onTextChanged(s: CharSequence?, x: Int, y: Int, z: Int) {}
                override fun afterTextChanged(s: Editable?) { render() }
            })
        }
        root.addView(search, a.params(match, wrap, 0f, 0, 12))

        // Running apps page: tap to show / hide the protected apps
        protectedToggle = a.pill("", false) {
            showProtected = !showProtected
            render()
        }.apply { visibility = View.GONE }
        root.addView(protectedToggle, a.params(wrap, wrap, 0f, 0, 10))

        // List
        val list = ListView(a).apply {
            divider = ColorDrawable(Color.TRANSPARENT)
            dividerHeight = a.dp(8)
            selector = ColorDrawable(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, a.dp(4), 0, a.dp(8))
            adapter = this@AppsPage.adapter
            setOnItemClickListener { _, _, position, _ -> onRowAction(items[position]) }
        }
        emptyText = a.label("Loading apps…", 14f, Pal.sub).apply { gravity = Gravity.CENTER }
        val frame = FrameLayout(a)
        frame.addView(list, FrameLayout.LayoutParams(match, match))
        frame.addView(emptyText, FrameLayout.LayoutParams(match, match))
        list.emptyView = emptyText
        root.addView(frame, a.params(match, 0, 1f, 0, 4))
        return root
    }

    /** Rebuilds the list from the shared app list. */
    fun render() {
        wl = Store.whitelist(a)
        val q = search.text.toString().trim().lowercase()
        val base = when (mode) {
            MANAGER -> AppRepo.apps
            WHITELIST -> AppRepo.apps.filter { wl.contains(it.pkg) }
            else -> AppRepo.running(Store.showUser(a), Store.showSystem(a))
                .sortedBy { wl.contains(it.pkg) } // protected apps go to the bottom
        }
        val protectedCount = if (mode == RUNNING) base.count { wl.contains(it.pkg) } else 0
        if (mode == RUNNING) {
            protectedToggle.visibility = if (protectedCount > 0) View.VISIBLE else View.GONE
            protectedToggle.text = if (showProtected) "Hide protected apps ($protectedCount)" else "Show protected apps ($protectedCount)"
            a.stylePill(protectedToggle, showProtected)
        }
        val shown = if (mode == RUNNING && !showProtected) base.filter { !wl.contains(it.pkg) } else base
        items = shown.filter {
            q.isEmpty() || it.label.lowercase().contains(q) || it.pkg.lowercase().contains(q)
        }

        subtitle.text = when (mode) {
            MANAGER -> "${base.size} apps · ${wl.size} protected"
            WHITELIST -> "${base.size} protected app" + if (base.size == 1) "" else "s"
            else -> {
                val toKill = base.count { !wl.contains(it.pkg) }
                "${base.size} running · $toKill will be killed"
            }
        }
        emptyText.text = when {
            !AppRepo.loaded -> "Loading apps…"
            q.isNotEmpty() -> "No apps match your search"
            mode == WHITELIST -> "No protected apps yet.\nTap \"Add apps\" to protect some."
            mode == RUNNING -> "No running apps found"
            else -> "No apps found"
        }
        adapter.notifyDataSetChanged()
    }

    private fun onRowAction(app: AppItem) {
        when (mode) {
            MANAGER -> if (wl.contains(app.pkg)) confirmRemove(app) else protect(app)
            WHITELIST -> confirmRemove(app)
            else -> {}
        }
    }

    /** Force-stops only the tapped app. */
    private fun stopOne(app: AppItem) {
        val svc = ForceStopService.instance
        if (svc == null) {
            a.showAccessibilityDisclosure()
            return
        }
        if (wl.contains(app.pkg)) {
            Toast.makeText(a, "${app.label} is protected. Remove protection to stop it.", Toast.LENGTH_SHORT).show()
            return
        }
        svc.start(listOf(app.pkg))
    }

    private fun protect(app: AppItem) {
        Store.setWhitelisted(a, app.pkg, true)
        onChanged()
    }

    private fun confirmRemove(app: AppItem) {
        a.dialog()
            .setTitle("Remove protection?")
            .setMessage("${app.label} will no longer be protected and can be killed again.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove") { _, _ ->
                Store.setWhitelisted(a, app.pkg, false)
                onChanged()
            }
            .show()
    }

    private inner class AppAdapter : BaseAdapter() {
        override fun getCount() = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int) = position.toLong()

        private fun buildRow(): LinearLayout {
            val row = LinearLayout(a).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(a.dp(12), a.dp(10), a.dp(8), a.dp(10))
            }
            val icon = ImageView(a)
            row.addView(icon, a.params(a.dp(42), a.dp(42)))

            val texts = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            val nameRow = LinearLayout(a).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val name = a.label("", 15f, Pal.text, true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            nameRow.addView(name, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f))
            val badge = TextView(a).apply {
                text = "Protected"
                textSize = 10f
                setTextColor(Pal.accent)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                background = a.shape(Pal.mix(Pal.card, Pal.accent, 0.18f), 8)
                setPadding(a.dp(7), a.dp(2), a.dp(7), a.dp(2))
            }
            nameRow.addView(badge, a.params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 8))
            texts.addView(nameRow)
            val sub = a.label("", 11f, Pal.sub).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            texts.addView(sub)
            row.addView(texts, a.params(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12))

            val shield = ShieldView(a)
            row.addView(shield, a.params(a.dp(40), a.dp(40), 0f, 4))

            // Running apps page only: force-stops just this one app
            val stop = FrameLayout(a).apply {
                background = a.shape(Pal.accent, 20)
                visibility = View.GONE
                addView(
                    GlyphView(a, GlyphView.STOP).apply { color = Color.WHITE },
                    FrameLayout.LayoutParams(a.dp(26), a.dp(26), Gravity.CENTER)
                )
            }
            row.addView(stop, a.params(a.dp(40), a.dp(40), 0f, 4))
            row.tag = Holder(icon, name, badge, sub, shield, stop)
            return row
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val item = items[position]
            val row = (convertView as? LinearLayout) ?: buildRow()
            val h = row.tag as Holder
            val prot = wl.contains(item.pkg)

            h.icon.setImageDrawable(item.icon)
            h.name.text = item.label
            h.sub.text = if (item.system) "System app" else "User app"
            h.badge.visibility = if (mode != WHITELIST && prot) View.VISIBLE else View.GONE

            if (mode == RUNNING) {
                h.shield.visibility = View.GONE
                h.stop.visibility = View.VISIBLE
                h.stop.setOnClickListener { stopOne(item) }
            } else {
                h.stop.visibility = View.GONE
                h.shield.visibility = View.VISIBLE
                h.shield.on = prot
                h.shield.invalidate()
                h.shield.setOnClickListener { onRowAction(item) }
            }
            row.background = if (prot) {
                a.shape(Pal.card, 14, Pal.mix(Pal.card, Pal.accent, 0.5f), 1)
            } else {
                a.shape(Pal.card, 14, Pal.card, 1)
            }
            row.alpha = if (mode == RUNNING && prot) 0.6f else 1f
            return row
        }
    }
}
