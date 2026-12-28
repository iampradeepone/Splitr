package app.splitr.ui

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * One annotation, three previews: light, dark and 200% font on a 360dp phone (the smallest
 * screen Splitr designs for). Put it on any preview function instead of a bare @Preview.
 */
@Preview(name = "Light", widthDp = 360, showBackground = true, backgroundColor = 0xFFF3F3EF)
@Preview(name = "Dark", widthDp = 360, showBackground = true, backgroundColor = 0xFF0D1211, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Large font", widthDp = 360, showBackground = true, backgroundColor = 0xFFF3F3EF, fontScale = 2f)
annotation class SplitrPreviews
