package app.splitr.ui.components

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.heightIn
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.offset
import app.splitr.ui.theme.Radius

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T

/**
 * A gentle prompt about the group ("No tolls yet", "Time to settle up"): a sage icon badge, a line
 * of bold text and one of detail, one action, and a close button when it can be dismissed.
 */
@Composable
fun HintCard(
    icon: ImageVector,
    title: String,
    body: String,
    /** Null when the page already has the button, so it isn't there twice. */
    action: String? = null,
    onAction: () -> Unit = {},
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
    tone: HintTone = HintTone.Honey,
) {
    // Nudges: a tinted card, the icon on a white tile, one action as a small white button
    val (bg, ink) = when (tone) {
        HintTone.Honey -> C.BrassTint to C.BrassText
        HintTone.Mint -> C.MoneyInTint to C.MoneyIn
    }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(bg)
            .padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(C.Surface), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = ink, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).padding(top = 1.dp)) {
                Text(title, style = T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold))
                Text(body, style = T.meta.copy(color = C.Graphite), modifier = Modifier.padding(top = 2.dp))
            }
            if (onDismiss != null) {
                val dismissLabel = stringResource(R.string.dismiss)
                // A 48dp target around a quiet look; it sits in the corner without crowding the text
                Box(
                    Modifier.offset(y = (-8).dp).minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = dismissLabel },
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Close, null, tint = C.Muted, modifier = Modifier.size(14.dp)) }
            }
        }
        if (action != null) Row(Modifier.fillMaxWidth().padding(top = 10.dp, start = 48.dp, end = 8.dp)) {
            Text(
                action,
                style = T.label.copy(color = ink, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.heightIn(min = 36.dp).clip(RoundedCornerShape(4.dp)).background(C.Surface)
                    .clickable(role = Role.Button, onClick = onAction).padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

/** The tint of a [HintCard]: honey for a tip, mint for good news. */
enum class HintTone { Honey, Mint }
