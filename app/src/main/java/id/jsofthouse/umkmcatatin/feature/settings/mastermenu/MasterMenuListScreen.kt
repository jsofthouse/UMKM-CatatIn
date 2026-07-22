package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.ui.component.MenuStatusBadge
import id.jsofthouse.umkmcatatin.ui.component.TopToast
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme
import id.jsofthouse.umkmcatatin.util.toRupiah

@Composable
fun MasterMenuListScreen(
    onAddMenu: () -> Unit,
    onEditMenu: (Long) -> Unit,
    onManageCategories: () -> Unit,
    onManageIgnoreWords: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MasterMenuListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            item {
                Text(text = "Master Menu", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Kelola katalog menu, kategori, dan alias",
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchChange,
                    placeholder = { Text("Cari menu...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    STATUS_FILTERS.forEach { (filter, label) ->
                        MenuFilterChip(
                            label = label,
                            selected = uiState.statusFilter == filter,
                            onClick = { viewModel.onFilterChange(filter) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(onClick = onManageCategories) { Text("Kelola Kategori") }
                    TextButton(onClick = onManageIgnoreWords) { Text("Ignore Words") }
                }
            }

            if (uiState.groups.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada menu untuk filter ini",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                uiState.groups.forEach { group ->
                    item(key = "header_${group.categoryLabel}") {
                        Text(
                            text = group.categoryLabel,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(group.items, key = { it.id }) { menuItem ->
                        MenuListRow(
                            menuItem = menuItem,
                            onClick = { onEditMenu(menuItem.id) },
                            onArchive = { viewModel.archiveMenuItem(menuItem.id) },
                            onRestore = { viewModel.restoreMenuItem(menuItem.id) },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(64.dp)) }
            }
        }

        TopToast(message = uiState.toast)

        FloatingActionButton(
            onClick = onAddMenu,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah Menu")
        }
    }
}

private val STATUS_FILTERS = listOf(
    MenuStatusFilter.SEMUA to "Semua",
    MenuStatusFilter.AKTIF to "Aktif",
    MenuStatusFilter.HIDDEN to "Hidden",
    MenuStatusFilter.HABIS to "Habis",
    MenuStatusFilter.ARSIP to "Arsip"
)

@Composable
private fun MenuFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val ext = UmkmTheme.extendedColors
    val bg = if (selected) MaterialTheme.colorScheme.primary else ext.neutralChipBg
    val fg = if (selected) Color.White else ext.neutralChipFg
    Text(
        text = label,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        color = fg,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun MenuListRow(
    menuItem: MenuItem,
    onClick: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = menuItem.name,
                    modifier = Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                MenuStatusBadge(status = menuItem.status, modifier = Modifier.padding(start = 8.dp))
            }
            Text(
                text = menuItem.price.toRupiah(),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (menuItem.status == MenuItemStatus.ARCHIVED) {
            TextButton(onClick = onRestore) { Text("Aktifkan") }
        } else {
            TextButton(onClick = onArchive) { Text("Arsipkan") }
        }
    }
}
