package com.mohana.forcestopper

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable

class AppItem(
    val label: String,
    val pkg: String,
<<<<<<< Updated upstream
<<<<<<< HEAD
    val stopped: Boolean,
    val system: Boolean,
    iconLoader: () -> Drawable
) {
    /** Decoded only when a list row actually needs it. */
    val icon: Drawable by lazy(iconLoader)
}
=======
    val icon: Drawable,
    val stopped: Boolean,
    val system: Boolean
)
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
    val stopped: Boolean,
    val system: Boolean,
    private val iconLoader: () -> Drawable
) {
    private var cachedIcon: Drawable? = null

    /** Decoded only when a list row actually needs it. */
    val icon: Drawable
        get() {
            val c = cachedIcon
            if (c != null) return c
            val d = iconLoader()
            cachedIcon = d
            return d
        }
}
>>>>>>> Stashed changes

/** Shared list of launcher apps, loaded in the background and read by every page. */
object AppRepo {
    // ApplicationInfo.FLAG_STOPPED: set for apps never opened or already force-stopped
    private const val FLAG_STOPPED = 0x00200000

    @Volatile
    var apps: List<AppItem> = emptyList()
        private set

    @Volatile
    var loaded = false
        private set

    private var loadId = 0

    /** Loads every launcher app (except this one) and then calls [done] on the UI thread. */
    fun load(a: Activity, done: () -> Unit) {
        val myId = ++loadId
        Thread {
            val pm = a.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val result = try {
                pm.queryIntentActivities(launcher, 0)
                    .map { it.activityInfo.applicationInfo }
                    .distinctBy { it.packageName }
                    .filter { it.packageName != a.packageName }
                    .map { ai ->
                        val sys = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                                (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                        val stopped = (ai.flags and FLAG_STOPPED) != 0
<<<<<<< Updated upstream
<<<<<<< HEAD
=======
>>>>>>> Stashed changes
                        AppItem(pm.getApplicationLabel(ai).toString(), ai.packageName, stopped, sys) {
                            try {
                                pm.getApplicationIcon(ai)
                            } catch (e: Exception) {
                                pm.defaultActivityIcon
                            }
                        }
<<<<<<< Updated upstream
=======
                        AppItem(
                            pm.getApplicationLabel(ai).toString(),
                            ai.packageName,
                            pm.getApplicationIcon(ai),
                            stopped,
                            sys
                        )
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
>>>>>>> Stashed changes
                    }
                    .sortedBy { it.label.lowercase() }
            } catch (e: Exception) {
                emptyList()
            }
            a.runOnUiThread {
                if (myId != loadId) return@runOnUiThread
                apps = result
                loaded = true
                done()
            }
        }.start()
    }

    /** Running (not stopped) apps that match the user / system filter. Protected apps included. */
    fun running(user: Boolean, system: Boolean): List<AppItem> =
        apps.filter { !it.stopped && ((it.system && system) || (!it.system && user)) }
}
