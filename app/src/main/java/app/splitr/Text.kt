package app.splitr

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes

/**
 * App text from strings.xml, usable anywhere: composables, click handlers, notices, workers.
 *
 * [AppText.res] starts as the Application's resources (so background workers can read text)
 * and MainActivity swaps in its own on create, which carry the per-app language. A language change
 * recreates the activity, so text read during composition is always in the current language.
 */
object AppText {
    @Volatile
    var res: Resources? = null
}

/** A string from strings.xml, with optional format arguments (%1$s, %2$s…). */
fun str(@StringRes id: Int, vararg args: Any?): String {
    val r = AppText.res ?: return ""
    return if (args.isEmpty()) r.getString(id) else r.getString(id, *args)
}

/** "1 expense" / "3 expenses": a plurals resource whose items take the count as %1$d. */
fun pluralStr(@PluralsRes id: Int, count: Int): String =
    AppText.res?.getQuantityString(id, count, count) ?: count.toString()

/** [pluralStr] with one more word in it: "3 payments left in Goa trip". */
fun pluralStr(@PluralsRes id: Int, count: Int, name: String): String =
    AppText.res?.getQuantityString(id, count, count, name) ?: count.toString()
