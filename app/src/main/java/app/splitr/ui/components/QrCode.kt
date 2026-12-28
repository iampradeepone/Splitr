package app.splitr.ui.components

import app.splitr.ui.theme.Radius

import app.splitr.R
import app.splitr.str
import app.splitr.ui.theme.Art
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * A branded QR code with the Arrow S in the middle, drawn like the ones on shared cards (Sharing.kt):
 * dots that touch are joined and the corners are nearly square, because stricter scanners miss
 * separate dots and rounder corners.
 */
@Composable
fun QrCode(
    text: String,
    size: Dp,
    modifier: Modifier = Modifier,
    ink: Color = Art.Evergreen,
    accent: Color = Art.Evergreen,
    description: String = str(R.string.qr_code_to_join_this_group),
) {
    val matrix = remember(text) {
        QRCodeWriter().encode(
            text, BarcodeFormat.QR_CODE, 0, 0,
            mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0),
        )
    }
    Box(
        modifier.size(size).clip(RoundedCornerShape(Radius.xl)).background(Color.White).padding(16.dp)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val n = matrix.width
        // The middle left clear for the mark; the error correction covers it
        val logo = (n * 0.17f).toInt().let { if (it % 2 == n % 2) it else it + 1 }
        val side = size - 32.dp
        Canvas(Modifier.size(side)) {
            val cell = this.size.minDimension / n
            val logoStart = (n - logo) / 2
            fun on(x: Int, y: Int): Boolean {
                if (x >= n || y >= n || !matrix.get(x, y)) return false
                val finder = (x < 7 && y < 7) || (x >= n - 7 && y < 7) || (x < 7 && y >= n - 7)
                return !finder && !(x in logoStart until logoStart + logo && y in logoStart until logoStart + logo)
            }
            for (y in 0 until n) for (x in 0 until n) if (on(x, y)) {
                val c = Offset((x + 0.5f) * cell, (y + 0.5f) * cell)
                drawCircle(ink, radius = cell / 2, center = c)
                if (on(x + 1, y)) drawRect(ink, Offset(c.x, c.y - cell / 2), Size(cell, cell))
                if (on(x, y + 1)) drawRect(ink, Offset(c.x - cell / 2, c.y), Size(cell, cell))
            }
            listOf(Offset(0f, 0f), Offset((n - 7) * cell, 0f), Offset(0f, (n - 7) * cell)).forEach { o ->
                drawRect(ink, o + Offset(cell / 2, cell / 2), Size(cell * 6, cell * 6), style = Stroke(cell, join = StrokeJoin.Round))
                drawRoundRect(accent, o + Offset(cell * 2, cell * 2), Size(cell * 3, cell * 3), CornerRadius(cell * 0.4f))
            }
        }
        ArrowSLogo(Modifier.size(side * ((logo - 0.6f) / n)), tile = Art.Evergreen, cornerFraction = 0.26f)
    }
}
