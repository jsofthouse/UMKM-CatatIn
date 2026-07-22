package id.jsofthouse.umkmcatatin.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.ui.theme.StatusColors
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

fun OrderStatus.label(): String = when (this) {
    OrderStatus.BARU -> "Baru"
    OrderStatus.DIPROSES -> "Diproses"
    OrderStatus.DIANTAR -> "Diantar"
    OrderStatus.SELESAI -> "Selesai"
    OrderStatus.DIBATALKAN -> "Dibatalkan"
}

@Composable
fun OrderStatus.colors(): StatusColors {
    val ext = UmkmTheme.extendedColors
    return when (this) {
        OrderStatus.BARU -> ext.statusBaru
        OrderStatus.DIPROSES -> ext.statusDiproses
        OrderStatus.DIANTAR -> ext.statusDiantar
        OrderStatus.SELESAI -> ext.statusSelesai
        OrderStatus.DIBATALKAN -> ext.statusDibatalkan
    }
}

@Composable
fun StatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
    val colors = status.colors()
    Text(
        text = status.label(),
        modifier = modifier
            .background(colors.bg, CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        color = colors.fg,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold
    )
}
