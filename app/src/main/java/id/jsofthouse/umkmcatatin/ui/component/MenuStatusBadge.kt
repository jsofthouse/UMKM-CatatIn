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
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.ui.theme.StatusColors
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

fun MenuItemStatus.label(): String = when (this) {
    MenuItemStatus.ACTIVE -> "Aktif"
    MenuItemStatus.HIDDEN -> "Hidden"
    MenuItemStatus.OUT_OF_STOCK -> "Habis"
    MenuItemStatus.ARCHIVED -> "Arsip"
}

@Composable
fun MenuItemStatus.colors(): StatusColors {
    val ext = UmkmTheme.extendedColors
    return when (this) {
        MenuItemStatus.ACTIVE -> ext.statusSelesai
        MenuItemStatus.HIDDEN -> StatusColors(ext.neutralChipBg, ext.neutralChipFg)
        MenuItemStatus.OUT_OF_STOCK -> ext.statusDiproses
        MenuItemStatus.ARCHIVED -> ext.statusDibatalkan
    }
}

@Composable
fun MenuStatusBadge(status: MenuItemStatus, modifier: Modifier = Modifier) {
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
