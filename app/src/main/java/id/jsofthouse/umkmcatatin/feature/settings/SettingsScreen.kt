package id.jsofthouse.umkmcatatin.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.navigation.SettingsRoute

@Composable
fun SettingsScreen(
    onNavigate: (SettingsRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        item {
            Text(text = "Pengaturan", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Kelola profil toko dan aplikasi",
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SettingsGroup(modifier = Modifier.padding(top = 20.dp)) {
                SettingsRow(
                    icon = Icons.Filled.Storefront,
                    label = SettingsRoute.StoreProfile.label,
                    onClick = { onNavigate(SettingsRoute.StoreProfile) }
                )
                SettingsRow(
                    icon = Icons.Filled.RestaurantMenu,
                    label = SettingsRoute.MasterMenu.label,
                    onClick = { onNavigate(SettingsRoute.MasterMenu) }
                )
                SettingsRow(
                    icon = Icons.Filled.Print,
                    label = SettingsRoute.PrinterThermal.label,
                    badge = "Segera Hadir",
                    onClick = { onNavigate(SettingsRoute.PrinterThermal) }
                )
                SettingsRow(
                    icon = Icons.Filled.Palette,
                    label = SettingsRoute.Tampilan.label,
                    badge = "Segera Hadir",
                    onClick = { onNavigate(SettingsRoute.Tampilan) }
                )
                SettingsRow(
                    icon = Icons.Filled.Backup,
                    label = SettingsRoute.BackupRestore.label,
                    badge = "Segera Hadir",
                    onClick = { onNavigate(SettingsRoute.BackupRestore) },
                    showDivider = false
                )
            }

            SettingsGroup(modifier = Modifier.padding(top = 16.dp)) {
                SettingsRow(
                    icon = Icons.Filled.Info,
                    label = SettingsRoute.About.label,
                    onClick = { onNavigate(SettingsRoute.About) },
                    showDivider = false
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    badge: String? = null,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 48.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
