package com.mohana.forcestopper

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

/** Tab 1: choose apps and force stop them. Whitelisted apps are shown first and never stopped. */
class StopperPage(private val a: Activity) {

    private class AppItem(
        val label: String,
        val pkg: String,
        val icon: Drawable,
        val stopped: Boolean,
        val system: Boolean
    )

    private class Row(val header: String?, val app: AppItem?)

    private class Holder(
        val icon: ImageView,
        val name: TextView,
        val pkg: TextView,
        val shield: ShieldView,
        val check: CheckBox
    )

    private lateinit var dot: View
    private lateinit var status: TextView
    private lateinit var enableBtn: TextView
    private lateinit var search: EditText
    private lateinit var sysBtn: TextView
    private lateinit var countText: TextView
    private lateinit var list: ListView
    private lateinit var emptyText: TextView
    private lateinit var goBtn: TextView

    private var allApps: List<AppItem> = emptyList()
    private var rows: List<Row> = emptyList()
    private var runningShown: List<AppItem> = emptyList()
    private var wl: Set<String> = emptySet()
    private val selected = LinkedHashSet<String>()
    private var showSystem = false
    private var loading = true
    private var loadId = 0

    // ApplicationInfo.FLAG_STOPPED: set for apps never opened or already force-stopped
    private val flagStopped = 0x00200000
    private val adapter = AppAdapter()

    val view: LinearLayout

    init {
        view = build()
    }

    private fun build(): LinearLayout {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(a).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(a.dp(16), a.dp(12), a.dp(16), a.dp(8))
        }

        // Header
        val header = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(LogoView(a), a.params(a.dp(44), a.dp(44)))
        val titles = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(a.label("Force Stopper", 22f, Pal.text, true))
        titles.addView(a.label("Stop background apps in one tap", 13f, Pal.sub))
        header.addView(titles, a.params(wrap, wrap, 0f, 12))
        root.addView(header, a.params(match, wrap))

        // Status card
        val statusCard = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = a.shape(Pal.card, 16)
            setPadding(a.dp(16), a.dp(12), a.dp(12), a.dp(12))
        }
        dot = View(a)
        statusCard.addView(dot, a.params(a.dp(10), a.dp(10)))
        status = a.label("", 14f, Pal.text)
        statusCard.addView(status, a.params(0, wrap, 1f, 12))
        enableBtn = a.pill("Enable", true) { showDisclosure() }
        statusCard.addView(enableBtn, a.params(wrap, wrap))
        root.addView(statusCard, a.params(match, wrap, 0f, 0, 16))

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
                override fun afterTextChanged(s: Editable?) { applyFilter() }
            })
        }
        root.addView(search, a.params(match, wrap, 0f, 0, 12))

        // Controls
        val controls = LinearLayout(a).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        sysBtn = a.pill("System apps: off", false) {
            showSystem = !showSystem
            updateSysBtn()
            loadApps()
        }
        controls.addView(sysBtn, a.params(wrap, wrap))
        controls.addView(a.pill("All", false) {
            runningShown.forEach { selected.add(it.pkg) }
            adapter.notifyDataSetChanged()
            updateCount()
        }, a.params(wrap, wrap, 0f, 8))
        controls.addView(a.pill("Clear", false) {
            selected.clear()
            adapter.notifyDataSetChanged()
            updateCount()
        }, a.params(wrap, wrap, 0f, 8))
        countText = a.label("0 selected", 12f, Pal.sub).apply { gravity = Gravity.END }
        controls.addView(countText, a.params(0, wrap, 1f, 8))
        root.addView(controls, a.params(match, wrap, 0f, 0, 12))

        // List
        list = ListView(a).apply {
            divider = ColorDrawable(Color.TRANSPARENT)
            dividerHeight = a.dp(8)
            selector = ColorDrawable(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, a.dp(4), 0, a.dp(8))
            adapter = this@StopperPage.adapter
            setOnItemClickListener { _, _, position, _ ->
                val app = rows[position].app
                if (app != null) {
                    if (wl.contains(app.pkg)) {
                        Toast.makeText(a, "Protected by whitelist. Tap the shield to remove it.", Toast.LENGTH_SHORT).show()
                    } else {
                        if (!selected.add(app.pkg)) selected.remove(app.pkg)
                        this@StopperPage.adapter.notifyDataSetChanged()
                        updateCount()
                    }
                }
            }
        }
        emptyText = a.label("Loading apps…", 14f, Pal.sub).apply { gravity = Gravity.CENTER }
        val listFrame = FrameLayout(a)
        listFrame.addView(list, FrameLayout.LayoutParams(match, match))
        listFrame.addView(emptyText, FrameLayout.LayoutParams(match, match))
        list.emptyView = emptyText
        root.addView(listFrame, a.params(match, 0, 1f, 0, 4))

        // Action button
        goBtn = TextView(a).apply {
            gravity = Gravity.CENTER
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = a.shape(Pal.accent, 16)
            setPadding(0, a.dp(16), 0, a.dp(16))
            setOnClickListener { runSelected() }
        }
        root.addView(goBtn, a.params(match, wrap, 0f, 0, 8))

        updateSysBtn()
        updateCount()
        return root
    }

    /** Called from onResume. */
    fun refresh() {
        val on = ForceStopService.instance != null
        status.text = if (on) "Service is ON. Pick apps and tap Force stop."
        else "Service is OFF. Enable it first."
        dot.background = a.shape(if (on) Pal.green else Pal.red, 5)
        enableBtn.text = if (on) "Settings" else "Enable"
        loadApps() // refresh so already-stopped apps disappear
    }

    /** Called when the tab is shown again (whitelist may have changed in Settings). */
    fun onShown() {
        applyFilter()
    }

    private fun updateSysBtn() {
        sysBtn.text = if (showSystem) "System apps: on" else "System apps: off"
        a.stylePill(sysBtn, showSystem)
    }

    private fun updateCount() {
        val n = selected.size
        countText.text = "$n selected"
        goBtn.text = if (n == 0) "Select apps to stop"
        else "Force stop $n app" + if (n == 1) "" else "s"
        goBtn.alpha = if (n == 0) 0.45f else 1f
    }

    private fun applyFilter() {
        wl = Store.whitelist(a)
        val q = search.text.toString().trim().lowercase()
        fun match(i: AppItem) =
            q.isEmpty() || i.label.lowercase().contains(q) || i.pkg.lowercase().contains(q)

        val prot = allApps.filter { wl.contains(it.pkg) && match(it) }
        val running = allApps.filter {
            !wl.contains(it.pkg) && !it.stopped && (showSystem || !it.system) && match(it)
        }
        val out = ArrayList<Row>()
        if (prot.isNotEmpty()) {
            out.add(Row("Protected (" + prot.size + ")", null))
            prot.forEach { out.add(Row(null, it)) }
        }
        if (running.isNotEmpty()) {
            out.add(Row("Running apps (" + running.size + ")", null))
            running.forEach { out.add(Row(null, it)) }
        }
        rows = out
        runningShown = running
        selected.removeAll(wl)
        emptyText.text = if (loading) "Loading apps…" else "No running apps found"
        adapter.notifyDataSetChanged()
        updateCount()
    }

    private fun toggleWhitelist(pkg: String) {
        Store.setWhitelisted(a, pkg, !wl.contains(pkg))
        selected.remove(pkg)
        applyFilter()
    }

    private fun loadApps() {
        loading = true
        applyFilter()
        val includeSystem = showSystem
        val keep = Store.whitelist(a)
        val myId = ++loadId
        Thread {
            val pm = a.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val result = pm.queryIntentActivities(launcher, 0)
                .map { it.activityInfo.applicationInfo }
                .distinctBy { it.packageName }
                .filter { it.packageName != a.packageName }
                .map { ai ->
                    val sys = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                            (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    val stopped = (ai.flags and flagStopped) != 0
                    Triple(ai, sys, stopped)
                }
                // load icons only for apps that can actually be shown
                .filter { (ai, sys, stopped) ->
                    keep.contains(ai.packageName) || (!stopped && (includeSystem || !sys))
                }
                .map { (ai, sys, stopped) ->
                    AppItem(pm.getApplicationLabel(ai).toString(), ai.packageName, pm.getApplicationIcon(ai), stopped, sys)
                }
                .sortedBy { it.label.lowercase() }
            a.runOnUiThread {
                if (myId != loadId) return@runOnUiThread
                allApps = result
                selected.retainAll(result.map { it.pkg }.toSet())
                loading = false
                applyFilter()
            }
        }.start()
    }

    private fun runSelected() {
        val svc = ForceStopService.instance
        if (svc == null) {
            showDisclosure()
            return
        }
        val pkgs = selected.filter { !wl.contains(it) }
        if (pkgs.isEmpty()) {
            Toast.makeText(a, "Select at least one app", Toast.LENGTH_SHORT).show()
            return
        }
        svc.start(pkgs)
    }

    private fun showDisclosure() {
        a.dialog()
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
                a.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            .show()
    }

    private inner class AppAdapter : BaseAdapter() {
        override fun getCount() = rows.size
        override fun getItem(position: Int): Any = rows[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getViewTypeCount() = 2
        override fun getItemViewType(position: Int) = if (rows[position].header != null) 0 else 1
        override fun areAllItemsEnabled() = false
        override fun isEnabled(position: Int) = rows[position].app != null

        private fun buildRow(): LinearLayout {
            val row = LinearLayout(a).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(a.dp(12), a.dp(10), a.dp(8), a.dp(10))
            }
            val icon = ImageView(a)
            row.addView(icon, a.params(a.dp(42), a.dp(42)))
            val texts = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            val name = a.label("", 15f, Pal.text, true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val pkg = a.label("", 11f, Pal.sub).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            texts.addView(name)
            texts.addView(pkg)
            row.addView(texts, a.params(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12))
            val shield = ShieldView(a)
            row.addView(shield, a.params(a.dp(36), a.dp(36), 0f, 4))
            val check = CheckBox(a).apply {
                buttonTintList = ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(Pal.accent, Pal.sub)
                )
                isClickable = false
                isFocusable = false
            }
            row.addView(check, a.params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            row.tag = Holder(icon, name, pkg, shield, check)
            return row
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val r = rows[position]
            val title = r.header
            if (title != null) {
                val tv = (convertView as? TextView)
                    ?: a.label("", 12f, Pal.sub, true).apply { setPadding(a.dp(4), a.dp(8), 0, a.dp(2)) }
                tv.text = title.uppercase()
                return tv
            }
            val item = r.app!!
            val row = (convertView as? LinearLayout) ?: buildRow()
            val h = row.tag as Holder
            val prot = wl.contains(item.pkg)
            val isSel = selected.contains(item.pkg)
            h.icon.setImageDrawable(item.icon)
            h.name.text = item.label
            h.pkg.text = item.pkg
            h.shield.on = prot
            h.shield.invalidate()
            h.shield.setOnClickListener { toggleWhitelist(item.pkg) }
            h.check.isChecked = isSel
            h.check.visibility = if (prot) View.INVISIBLE else View.VISIBLE
            row.background = when {
                prot -> a.shape(Pal.card, 14, Pal.mix(Pal.card, Pal.accent, 0.5f), 1)
                isSel -> a.shape(Pal.cardSel, 14, Pal.accent, 1)
                else -> a.shape(Pal.card, 14, Pal.card, 1)
            }
            return row
        }
    }
}
