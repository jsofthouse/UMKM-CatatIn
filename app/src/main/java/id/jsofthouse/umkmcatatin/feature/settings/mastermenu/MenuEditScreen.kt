package id.jsofthouse.umkmcatatin.feature.settings.mastermenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItemAlias
import id.jsofthouse.umkmcatatin.ui.component.label
import id.jsofthouse.umkmcatatin.ui.component.TopToast
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

@Composable
fun MenuEditScreen(
    modifier: Modifier = Modifier,
    viewModel: MenuEditViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showAddCategoryField by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Nama Menu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.price,
                    onValueChange = viewModel::onPriceChange,
                    label = { Text("Harga (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )

                Text(
                    text = "Kategori",
                    modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box {
                    OutlinedButton(onClick = { categoryMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = uiState.categories.firstOrNull { it.id == uiState.categoryId }?.name ?: "Tanpa Kategori",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Tanpa Kategori") },
                            onClick = { viewModel.onCategoryChange(null); categoryMenuExpanded = false }
                        )
                        uiState.categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = { viewModel.onCategoryChange(category.id); categoryMenuExpanded = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("+ Tambah kategori baru") },
                            onClick = { categoryMenuExpanded = false; showAddCategoryField = true }
                        )
                    }
                }
                if (showAddCategoryField) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            placeholder = { Text("Nama kategori baru") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            viewModel.addCategoryInline(newCategoryName)
                            newCategoryName = ""
                            showAddCategoryField = false
                        }) { Text("Tambah") }
                    }
                }

                Text(
                    text = "Status",
                    modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuItemStatus.entries.forEach { status ->
                        StatusChip(
                            label = status.label(),
                            selected = uiState.status == status,
                            onClick = { viewModel.onStatusChange(status) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.sortOrder,
                    onValueChange = viewModel::onSortOrderChange,
                    label = { Text("Urutan Tampil") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )

                Button(
                    onClick = viewModel::save,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Text("Simpan")
                }

                HorizontalDivider(modifier = Modifier.padding(top = 28.dp), color = UmkmTheme.extendedColors.dashedBorder)
                Text(
                    text = "Alias",
                    modifier = Modifier.padding(top = 20.dp),
                    style = MaterialTheme.typography.titleSmall
                )
                if (uiState.canManageAliases) {
                    Text(
                        text = "Kata lain yang dikenali parser WA sebagai menu ini.",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.newAliasText,
                            onValueChange = viewModel::onNewAliasTextChange,
                            placeholder = { Text("mis. nasgor") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::addAlias) { Text("Tambah") }
                    }
                } else {
                    Text(
                        text = "Simpan menu dulu untuk bisa menambah alias.",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.canManageAliases) {
                items(uiState.aliases, key = { it.id }) { alias ->
                    AliasRow(
                        alias = alias,
                        onDelete = { viewModel.deleteAlias(alias) },
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        TopToast(message = uiState.toast)
    }
}

@Composable
private fun StatusChip(label: String, selected: Boolean, onClick: () -> Unit) {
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
private fun AliasRow(alias: MenuItemAlias, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = alias.aliasText, style = MaterialTheme.typography.bodyMedium)
            if (alias.isAutoLearned) {
                Text(
                    text = "Auto",
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .background(UmkmTheme.extendedColors.neutralChipBg, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = UmkmTheme.extendedColors.neutralChipFg
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Close, contentDescription = "Hapus alias")
        }
    }
}
