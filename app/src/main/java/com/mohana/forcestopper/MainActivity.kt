package com.mohana.forcestopper

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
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

class MainActivity : Activity() {

    private class AppItem(val label: String, val pkg: String, val icon: Drawable)

    private class Holder(
        val icon: ImageView,
        val name: TextView,
        val pkg: TextView,
        val check: CheckBox
    )

    private val bg = Color.parseColor("#101012")
    private val card = Color.parseColor("#1B1B1F")
    private val cardSel = Color.parseColor("#2A1B14")
    private val accent = Color.parseColor("#E8602C")
    private val sub = Color.parseColor("#9A9AA2")
    private val green = Color.parseColor("#3DDC84")
    private val red = Color.parseColor("#FF5252")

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
    private var shown: List<AppItem> = emptyList()
    private val selected = LinkedHashSet<String>()
    private var showSystem = false
    private var loading = true
    private var loadId = 0
    // ApplicationInfo.FLAG_STOPPED: set for apps never opened or already force-stopped
    private val flagStopped = 0x00200000
    private val adapter = AppAdapter()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeDp > 0) setStroke(dp(strokeDp), strokeColor)
        }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun pill(text: String, filled: Boolean, onClick: () -> Unit) =
        TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(if (filled) Color.WHITE else sub)
            background = if (filled) shape(accent, 20) else shape(card, 20)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            setOnClickListener { onClick() }
        }

    private fun params(w: Int, h: Int, weight: Float = 0f, left: Int = 0, top: Int = 0) =
        LinearLayout.LayoutParams(w, h, weight).apply {
            setMargins(dp(left), dp(top), 0, 0)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = ImageView(this).apply { setImageResource(R.drawable.ic_launcher) }
        header.addView(logo, params(dp(44), dp(44)))
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(label("Force Stopper", 22f, Color.WHITE, true))
        titles.addView(label("Stop background apps in one tap", 13f, sub))
        header.addView(titles, params(wrap, wrap, 0f, 12))
        root.addView(header, params(match, wrap))

        // Status card
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(card, 16)
            setPadding(dp(16), dp(12), dp(12), dp(12))
        }
        dot = View(this)
        statusCard.addView(dot, params(dp(10), dp(10)))
        status = label("", 14f, Color.WHITE)
        statusCard.addView(status, params(0, wrap, 1f, 12))
        enableBtn = pill("Enable", true) { showDisclosure() }
        statusCard.addView(enableBtn, params(wrap, wrap))
        root.addView(statusCard, params(match, wrap, 0f, 0, 16))

        // Search
        search = EditText(this).apply {
            hint = "Search apps"
            setHintTextColor(sub)
            setTextColor(Color.WHITE)
            textSize = 15f
            isSingleLine = true
            background = shape(card, 14)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) { applyFilter() }
            })
        }
        root.addView(search, params(match, wrap, 0f, 0, 12))

        // Controls
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        sysBtn = pill("System apps: off", false) {
            showSystem = !showSystem
            updateSysBtn()
            loadApps()
        }
        controls.addView(sysBtn, params(wrap, wrap))
        controls.addView(pill("All", false) { selectAll() }, params(wrap, wrap, 0f, 8))
        controls.addView(pill("Clear", false) {
            selected.clear()
            adapter.notifyDataSetChanged()
            updateCount()
        }, params(wrap, wrap, 0f, 8))
        countText = label("0 selected", 12f, sub).apply { gravity = Gravity.END }
        controls.addView(countText, params(0, wrap, 1f, 8))
        root.addView(controls, params(match, wrap, 0f, 0, 12))

        // List
        list = ListView(this).apply {
            divider = ColorDrawable(Color.TRANSPARENT)
            dividerHeight = dp(8)
            selector = ColorDrawable(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, dp(4), 0, dp(8))
            adapter = this@MainActivity.adapter
            setOnItemClickListener { _, _, position, _ ->
                val item = shown[position]
                if (!selected.add(item.pkg)) selected.remove(item.pkg)
                this@MainActivity.adapter.notifyDataSetChanged()
                updateCount()
            }
        }
        emptyText = label("Loading apps…", 14f, sub).apply { gravity = Gravity.CENTER }
        val listFrame = FrameLayout(this)
        listFrame.addView(list, FrameLayout.LayoutParams(match, match))
        listFrame.addView(emptyText, FrameLayout.LayoutParams(match, match))
        list.emptyView = emptyText
        root.addView(listFrame, params(match, 0, 1f, 0, 4))

        // Action button
        goBtn = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = shape(accent, 16)
            setPadding(0, dp(16), 0, dp(16))
            setOnClickListener { runSelected() }
        }
        root.addView(goBtn, params(match, wrap, 0f, 0, 8))

        setContentView(root)
        updateSysBtn()
        updateCount()
    }

    override fun onResume() {
        super.onResume()
        val on = ForceStopService.instance != null
        status.text = if (on) "Service is ON. Pick apps and tap Force stop."
        else "Service is OFF. Enable it first."
        dot.background = shape(if (on) green else red, 5)
        enableBtn.text = if (on) "Settings" else "Enable"
        loadApps() // refresh so already-stopped apps disappear
    }

    private fun updateSysBtn() {
        sysBtn.text = if (showSystem) "System apps: on" else "System apps: off"
        sysBtn.setTextColor(if (showSystem) Color.WHITE else sub)
        sysBtn.background = if (showSystem) shape(accent, 20) else shape(card, 20)
    }

    private fun updateCount() {
        val n = selected.size
        countText.text = "$n selected"
        goBtn.text = if (n == 0) "Select apps to stop"
        else "Force stop $n app" + if (n == 1) "" else "s"
        goBtn.alpha = if (n == 0) 0.45f else 1f
    }

    private fun selectAll() {
        shown.forEach { selected.add(it.pkg) }
        adapter.notifyDataSetChanged()
        updateCount()
    }

    private fun applyFilter() {
        val q = search.text.toString().trim().lowercase()
        shown = if (q.isEmpty()) allApps
        else allApps.filter { it.label.lowercase().contains(q) || it.pkg.lowercase().contains(q) }
        emptyText.text = if (loading) "Loading apps…" else "No running apps found"
        adapter.notifyDataSetChanged()
        updateCount()
    }

    private fun loadApps() {
        loading = true
        applyFilter()
        val includeSystem = showSystem
        val myId = ++loadId
        Thread {
            val pm = packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val result = pm.queryIntentActivities(launcher, 0)
                .map { it.activityInfo.applicationInfo }
                .distinctBy { it.packageName }
                .filter {
                    it.packageName != packageName &&
                            (it.flags and flagStopped) == 0 && (includeSystem ||
                            (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
                            (it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)
                }
                .map { AppItem(pm.getApplicationLabel(it).toString(), it.packageName, pm.getApplicationIcon(it)) }
                .sortedBy { it.label.lowercase() }
            runOnUiThread {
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
        if (selected.isEmpty()) {
            Toast.makeText(this, "Select at least one app", Toast.LENGTH_SHORT).show()
            return
        }
        svc.start(selected.toList())
    }

    private fun showDisclosure() {
        AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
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

    private inner class AppAdapter : BaseAdapter() {
        override fun getCount() = shown.size
        override fun getItem(position: Int): Any = shown[position]
        override fun getItemId(position: Int) = position.toLong()

        private fun buildRow(): LinearLayout {
            val row = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }
            val icon = ImageView(this@MainActivity)
            row.addView(icon, params(dp(42), dp(42)))
            val texts = LinearLayout(this@MainActivity).apply { orientation = LinearLayout.VERTICAL }
            val name = label("", 15f, Color.WHITE, true).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val pkg = label("", 11f, sub).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            texts.addView(name)
            texts.addView(pkg)
            row.addView(texts, params(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 12))
            val check = CheckBox(this@MainActivity).apply {
                buttonTintList = ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(accent, sub)
                )
                isClickable = false
                isFocusable = false
            }
            row.addView(check, params(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            row.tag = Holder(icon, name, pkg, check)
            return row
        }

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val row = (convertView as? LinearLayout) ?: buildRow()
            val h = row.tag as Holder
            val item = shown[position]
            val isSel = selected.contains(item.pkg)
            h.icon.setImageDrawable(item.icon)
            h.name.text = item.label
            h.pkg.text = item.pkg
            h.check.isChecked = isSel
            row.background = if (isSel) shape(cardSel, 14, accent, 1) else shape(card, 14, card, 1)
            return row
        }
    }
}
