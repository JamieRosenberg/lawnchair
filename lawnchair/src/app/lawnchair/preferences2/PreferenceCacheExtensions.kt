package app.lawnchair.preferences2

import app.lawnchair.LawnchairApp
import com.patrykmichalik.opto.core.PreferenceImpl

/**
 * Current value of this preference from [PreferenceManager2]'s in-memory cache, without the
 * blocking DataStore read that firstBlocking() does. Backport of upstream #6897 (core only).
 *
 * During [PreferenceManager2] initialisation, pass `this` as [prefs2] to avoid a recursive init.
 */
@JvmOverloads
fun <C, S> PreferenceImpl<C, S>.firstCached(
    prefs2: PreferenceManager2 = PreferenceManager2.getInstance(LawnchairApp.instance),
): C {
    val stored = prefs2.getCachedPreferences()[key] ?: return defaultValue
    return runCatching { parse(stored) }.getOrDefault(defaultValue)
}
