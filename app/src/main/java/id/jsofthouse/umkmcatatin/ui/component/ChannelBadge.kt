package id.jsofthouse.umkmcatatin.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.ui.theme.StatusColors
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

fun OrderChannel.label(): String = when (this) {
    OrderChannel.WA_CHAT -> "WhatsApp"
    OrderChannel.LANGSUNG -> "Langsung"
}

@Composable
fun OrderChannel.colors(): StatusColors {
    val ext = UmkmTheme.extendedColors
    return when (this) {
        OrderChannel.WA_CHAT -> ext.channelWa
        OrderChannel.LANGSUNG -> ext.channelLangsung
    }
}

@Composable
fun ChannelBadge(channel: OrderChannel, modifier: Modifier = Modifier, pill: Boolean = false) {
    val colors = channel.colors()
    Text(
        text = channel.label(),
        modifier = modifier
            .background(colors.bg, if (pill) CircleShape else RoundedCornerShape(6.dp))
            .padding(horizontal = if (pill) 8.dp else 7.dp, vertical = if (pill) 4.dp else 3.dp),
        color = colors.fg,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold
    )
}
