package com.mohana.forcestopper

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ForceStopService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: ForceStopService? = null

        // Text only. View IDs are NOT used: on some phones "right_button" is Uninstall.
        private val FORCE_LABELS = listOf("Force stop")
        private val CONFIRM_LABELS = listOf("OK", "Force stop")
        private const val STEP_TIMEOUT_MS = 8000L
    }

    private enum class Step { IDLE, WAIT_FORCE, WAIT_CONFIRM }

    private val handler = Handler(Looper.getMainLooper())
    private val queue = ArrayDeque<String>()
    private var step = Step.IDLE
    private var total = 0
    private var done = 0
    private var currentPkg: String? = null
    private val timeout = Runnable { next() }

    override fun onServiceConnected() {
        instance = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        handler.removeCallbacksAndMessages(null)
        step = Step.IDLE
        return super.onUnbind(intent)
    }

    override fun onInterrupt() {}

    /** Called by the UI: force-stops each package one after another. */
    fun start(packages: List<String>) {
        queue.clear()
        // Whitelisted apps are never force-stopped
        val wl = Store.whitelist(this)
        queue.addAll(packages.filter { !wl.contains(it) })
        total = queue.size
        done = 0
        next()
    }

    private fun next() {
        handler.removeCallbacks(timeout)
        val pkg = queue.removeFirstOrNull()
        currentPkg = pkg
        if (pkg == null) {
            step = Step.IDLE
            toast("Finished: $done of $total apps stopped")
            openSelf()
            return
        }
        step = Step.WAIT_FORCE
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", pkg, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
            handler.postDelayed(timeout, STEP_TIMEOUT_MS)
        } catch (e: Exception) {
            next()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (step == Step.IDLE) return
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() == packageName) return

        when (step) {
            Step.WAIT_FORCE -> {
                if (cancelIfUninstallDialog(root)) return
                val btn = findByText(root, FORCE_LABELS)
                if (btn != null) {
                    if (!btn.isEnabled) {
                        // App is not running (button greyed out) -> skip it
                        handler.post { next() }
                    } else if (click(btn)) {
                        step = Step.WAIT_CONFIRM
                        handler.removeCallbacks(timeout)
                        handler.postDelayed(timeout, STEP_TIMEOUT_MS)
                    }
                }
            }
            Step.WAIT_CONFIRM -> {
                if (cancelIfUninstallDialog(root)) return
                // Still on the App info page (it has an "Uninstall" button): wait, never click
                if (screenText(root).contains("uninstall")) return
                val ok = root.findAccessibilityNodeInfosByViewId("android:id/button1")
                    .firstOrNull() ?: findByText(root, CONFIRM_LABELS)
                if (ok != null && click(ok)) {
                    step = Step.IDLE
                    done++
                    currentPkg?.let { pk ->
                        val name = try {
                            packageManager.getApplicationLabel(packageManager.getApplicationInfo(pk, 0)).toString()
                        } catch (e: Exception) {
                            pk
                        }
                        Store.recordKill(this, pk, name)
                    }
                    handler.removeCallbacks(timeout)
                    handler.postDelayed({ next() }, 700)
                }
            }
            Step.IDLE -> {}
        }
    }

    /** All visible text on the window, lowercase. */
    private fun screenText(root: AccessibilityNodeInfo): String {
        val sb = StringBuilder()
        fun walk(n: AccessibilityNodeInfo?) {
            if (n == null) return
            n.text?.let { sb.append(it).append(' ') }
            n.contentDescription?.let { sb.append(it).append(' ') }
            for (i in 0 until n.childCount) walk(n.getChild(i))
        }
        walk(root)
        return sb.toString().lowercase()
    }

    /**
     * Safety net: if an uninstall confirmation dialog is ever showing,
     * press Cancel (never OK), skip this app and move on.
     */
    private fun cancelIfUninstallDialog(root: AccessibilityNodeInfo): Boolean {
        val positive = root.findAccessibilityNodeInfosByViewId("android:id/button1").firstOrNull()
        if (positive != null && screenText(root).contains("uninstall")) {
            val cancel = root.findAccessibilityNodeInfosByViewId("android:id/button2").firstOrNull()
            if (cancel != null) click(cancel) else performGlobalAction(GLOBAL_ACTION_BACK)
            handler.postDelayed({ next() }, 500)
            step = Step.IDLE
            return true
        }
        return false
    }

    private fun findByText(root: AccessibilityNodeInfo, labels: List<String>): AccessibilityNodeInfo? {
        for (label in labels) {
            for (n in root.findAccessibilityNodeInfosByText(label)) {
                val t = n.text?.toString()?.trim() ?: continue
                if (t.equals(label, ignoreCase = true)) return n
            }
        }
        return null
    }

    private fun click(node: AccessibilityNodeInfo): Boolean {
        var n: AccessibilityNodeInfo? = node
        while (n != null) {
            if (n.isClickable && n.isEnabled) {
                return n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            n = n.parent
        }
        return false
    }

    private fun openSelf() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }

    private fun toast(msg: String) {
        Toast.makeText(applicationContext, msg, Toast.LENGTH_LONG).show()
    }
}
