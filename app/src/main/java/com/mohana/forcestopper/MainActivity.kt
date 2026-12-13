package com.mohana.forcestopper

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var enableBtn: Button
    private lateinit var list: ListView
    private var apps: List<Pair<String, String>> = emptyList() // label to package

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        val pad = (16 * d).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }
        status = TextView(this).apply { textSize = 15f }
        enableBtn = Button(this).apply {
            text = "Enable accessibility service"
            setOnClickListener { showDisclosure() }
        }
        val showSystem = CheckBox(this).apply {
            text = "Show system apps"
            setOnCheckedChangeListener { _, checked -> loadApps(checked) }
        }
        list = ListView(this).apply { choiceMode = ListView.CHOICE_MODE_MULTIPLE }
        val go = Button(this).apply {
            text = "Force stop selected"
            setOnClickListener { runSelected() }
        }

        root.addView(status)
        root.addView(enableBtn)
        root.addView(showSystem)
        root.addView(
            list,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        root.addView(go)
        setContentView(root)
        loadApps(false)
    }

    override fun onResume() {
        super.onResume()
        val on = ForceStopService.instance != null
        status.text = if (on) "Service is ON. Pick apps and tap Force stop."
        else "Service is OFF. Enable it first."
        enableBtn.text = if (on) "Accessibility settings" else "Enable accessibility service"
    }

    private fun loadApps(showSystem: Boolean) {
        val pm = packageManager
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = pm.queryIntentActivities(launcher, 0)
            .map { it.activityInfo.applicationInfo }
            .distinctBy { it.packageName }
            .filter {
                it.packageName != packageName && (showSystem ||
                        (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
                        (it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)
            }
            .map { pm.getApplicationLabel(it).toString() to it.packageName }
            .sortedBy { it.first.lowercase() }
        list.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            apps.map { it.first }
        )
    }

    private fun runSelected() {
        val svc = ForceStopService.instance
        if (svc == null) {
            showDisclosure()
            return
        }
        val checked = list.checkedItemPositions
        val selected = apps.indices.filter { checked.get(it) }.map { apps[it].second }
        if (selected.isEmpty()) {
            Toast.makeText(this, "Select at least one app", Toast.LENGTH_SHORT).show()
            return
        }
        svc.start(selected)
    }

    private fun showDisclosure() {
        AlertDialog.Builder(this)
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
}
