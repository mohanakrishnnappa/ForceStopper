package com.mohana.forcestopper

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.app.Activity
import org.json.JSONArray
import org.json.JSONObject

/** Saved settings, whitelist and kill history. */
object Store {
    class Kill(val t: Long, val pkg: String, val name: String)

    private fun p(c: Context) =
        c.applicationContext.getSharedPreferences("fs_prefs", Context.MODE_PRIVATE)

    // Theme: 0 = system, 1 = light, 2 = dark (default: light)
    fun themeMode(c: Context): Int = p(c).getInt("mode", 1)
    fun setThemeMode(c: Context, m: Int) = p(c).edit().putInt("mode", m).apply()
    fun accent(c: Context): Int = p(c).getInt("accent", 2) // 2 = Green
    fun setAccent(c: Context, i: Int) = p(c).edit().putInt("accent", i).apply()

    // Which kinds of running apps Home shows and kills (default: user apps only)
    fun showUser(c: Context): Boolean = p(c).getBoolean("f_user", true)
    fun showSystem(c: Context): Boolean = p(c).getBoolean("f_sys", false)
    fun setFilter(c: Context, user: Boolean, system: Boolean) =
        p(c).edit().putBoolean("f_user", user).putBoolean("f_sys", system).apply()

    // Whitelist
    fun whitelist(c: Context): Set<String> =
        HashSet(p(c).getStringSet("wl", emptySet()) ?: emptySet())

    fun isWhitelisted(c: Context, pkg: String) = whitelist(c).contains(pkg)

    fun setWhitelisted(c: Context, pkg: String, on: Boolean) {
        val s = whitelist(c).toMutableSet()
        if (on) s.add(pkg) else s.remove(pkg)
        p(c).edit().putStringSet("wl", s).apply()
    }

    fun clearWhitelist(c: Context) = p(c).edit().remove("wl").apply()

    // Kill history (kept for 30 days)
    @Synchronized
    fun recordKill(c: Context, pkg: String, name: String) {
        val now = System.currentTimeMillis()
        val cutoff = now - 30L * 86400000L
        val old = try { JSONArray(p(c).getString("kills", "[]")) } catch (e: Exception) { JSONArray() }
        val out = JSONArray()
        for (i in 0 until old.length()) {
            val o = old.getJSONObject(i)
            if (o.getLong("t") >= cutoff) out.put(o)
        }
        out.put(JSONObject().put("t", now).put("p", pkg).put("n", name))
        p(c).edit().putString("kills", out.toString()).apply()
    }

    @Synchronized
    fun kills(c: Context): List<Kill> {
        val arr = try { JSONArray(p(c).getString("kills", "[]")) } catch (e: Exception) { JSONArray() }
        val list = ArrayList<Kill>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(Kill(o.getLong("t"), o.getString("p"), o.optString("n", o.getString("p"))))
        }
        return list
    }

    fun clearKills(c: Context) = p(c).edit().remove("kills").apply()
}

/** Colors for the current theme (light / dark / system) and accent. */
object Pal {
    val accentNames = listOf("Orange", "Blue", "Green", "Purple", "Pink", "Teal")
    val accentHex = listOf("#E8602C", "#2F80ED", "#27AE60", "#9B51E0", "#EB5C8B", "#00A6A6")

    var dark = false
    var bg = 0
    var card = 0
    var cardSel = 0
    var text = 0
    var sub = 0
    var accent = 0
    val green = Color.parseColor("#3DDC84")
    val red = Color.parseColor("#FF5252")

    fun load(c: Context) {
        dark = when (Store.themeMode(c)) {
            1 -> false
            2 -> true
            else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
        }
        accent = Color.parseColor(accentHex[Store.accent(c).coerceIn(0, accentHex.size - 1)])
        if (dark) {
            bg = Color.parseColor("#101012")
            card = Color.parseColor("#1B1B1F")
            text = Color.WHITE
            sub = Color.parseColor("#9A9AA2")
        } else {
            bg = Color.parseColor("#F4F4F6")
            card = Color.WHITE
            text = Color.parseColor("#16161A")
            sub = Color.parseColor("#6E6E78")
        }
        cardSel = mix(card, accent, 0.18f)
    }

    fun mix(a: Int, b: Int, t: Float): Int {
        val r = (Color.red(a) + (Color.red(b) - Color.red(a)) * t).toInt()
        val g = (Color.green(a) + (Color.green(b) - Color.green(a)) * t).toInt()
        val bl = (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t).toInt()
        return Color.rgb(r, g, bl)
    }

    fun styleWindow(a: Activity) {
        val w = a.window
        w.setBackgroundDrawable(ColorDrawable(bg))
        w.statusBarColor = bg
        w.navigationBarColor = bg
        var f = w.decorView.systemUiVisibility
        val lightStatus = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        val lightNav = if (Build.VERSION.SDK_INT >= 26) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
        f = if (dark) f and lightStatus.inv() and lightNav.inv() else f or lightStatus or lightNav
        w.decorView.systemUiVisibility = f
    }
}
