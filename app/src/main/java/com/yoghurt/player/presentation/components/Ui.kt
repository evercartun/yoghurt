package com.yoghurt.player.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yoghurt.player.R
import com.yoghurt.player.presentation.theme.*

@Composable
fun YoIcon(@DrawableRes id: Int, description: String?, tint: Color = LocalPalette.current.ink, size: Dp = 20.dp) =
    Icon(painterResource(id), description, Modifier.size(size), tint)

@Composable
fun CircleButton(
    @DrawableRes icon: Int, description: String, onClick: () -> Unit,
    container: Color = LocalPalette.current.chip, tint: Color = LocalPalette.current.ink,
    size: Dp = 44.dp, iconSize: Dp = 21.dp
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(container).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { YoIcon(icon, description, tint, iconSize) }
}

@Composable
fun Overline(text: String, color: Color = LocalPalette.current.muted) =
    Text(text, color = color, style = body(10, 14, FontWeight.Bold, 1.65f))

@Composable
fun SectionHeading(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), LocalPalette.current.ink, style = display(28, 36))
        action?.invoke()
    }
}

@Composable
fun ScreenHeader(
    overline: String, title: String, subtitle: String, onBack: (() -> Unit)? = null,
    overlineColor: Color = LocalPalette.current.muted, ink: Color = LocalPalette.current.ink,
    muted: Color = LocalPalette.current.muted, chip: Color = LocalPalette.current.chip,
    action: (@Composable () -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp)) {
        Row(Modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                CircleButton(R.drawable.ic_arrow_left, "Back", onBack, chip, ink)
                Spacer(Modifier.width(10.dp))
            }
            Box(Modifier.weight(1f)) { Overline(overline, overlineColor) }
            action?.invoke()
        }
        Text(title, color = ink, style = display(42, 50, -1.6f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(subtitle, color = muted, style = body(12, 16))
    }
}

@Composable
fun HairLine(color: Color = LocalPalette.current.divider) =
    Box(Modifier.fillMaxWidth().height(1.dp).background(color))

@Composable
fun NavRow(
    @DrawableRes icon: Int, title: String, detail: String, onClick: () -> Unit,
    trailing: @Composable () -> Unit = { YoIcon(R.drawable.ic_chevron_right, null, LocalPalette.current.muted, 18.dp) }
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 62.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(LocalPalette.current.chip), Alignment.Center) {
            YoIcon(icon, null)
        }
        Spacer(Modifier.width(12.dp))
        TitleDetail(title, detail, Modifier.weight(1f))
        Box(Modifier.widthIn(min = 40.dp), Alignment.Center) { trailing() }
    }
}

@Composable
fun TitleDetail(
    title: String, detail: String, modifier: Modifier = Modifier,
    ink: Color = LocalPalette.current.ink, muted: Color = LocalPalette.current.muted
) {
    Column(modifier) {
        Text(title, color = ink, style = body(15, 19, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(2.dp))
        Text(detail, color = muted, style = body(12, 16), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
