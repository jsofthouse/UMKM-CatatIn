package id.jsofthouse.umkmcatatin.feature.order.catat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.domain.model.MatchStatus
import id.jsofthouse.umkmcatatin.domain.model.MenuItem
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderDraft
import id.jsofthouse.umkmcatatin.domain.model.ParsedOrderItem
import id.jsofthouse.umkmcatatin.ui.component.QtyStepper
import id.jsofthouse.umkmcatatin.ui.component.TopToast
import id.jsofthouse.umkmcatatin.ui.theme.StatusColors
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme
import id.jsofthouse.umkmcatatin.util.toRupiah

@Composable
fun CatatOrderScreen(
    onOrderSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatatOrderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.orderSaved.collect { onOrderSaved() }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
        ) {
            item {
                Text(text = "Catat Pesanan", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Dari chat WhatsApp atau input manual",
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ModeToggle(
                    mode = uiState.mode,
                    onModeChange = viewModel::setMode,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            if (uiState.mode == CatatMode.WA) {
                item {
                    WaSection(
                        waText = uiState.waText,
                        onWaTextChange = viewModel::onWaTextChange,
                        onProcess = viewModel::processWa,
                        preview = uiState.parsedPreview,
                        hasUnresolved = uiState.parsedHasUnresolved,
                        catalogForPicker = uiState.catalogForPicker,
                        onNameChange = viewModel::onParsedNameChange,
                        onQtyInc = { index -> viewModel.adjustParsedQty(index, 1) },
                        onQtyDec = { index -> viewModel.adjustParsedQty(index, -1) },
                        onConfirmItem = viewModel::confirmParsedItem,
                        onResolveItem = viewModel::resolveParsedItem,
                        onDiscard = viewModel::discardParsed,
                        onSave = viewModel::saveParsedOrder,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                item {
                    Text(
                        text = "Nama pelanggan",
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = uiState.manualCustomer,
                        onValueChange = viewModel::onManualCustomerChange,
                        placeholder = { Text("mis. Bu Wati / Kos Melati") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Text(
                        text = "Pilih menu",
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(uiState.manualCatalog, key = { it.menuItem.id }) { entry ->
                    MenuCatalogRow(
                        name = entry.menuItem.name,
                        priceFormatted = entry.menuItem.price.toRupiah(),
                        qty = entry.qty,
                        onInc = { viewModel.incManual(entry.menuItem.id) },
                        onDec = { viewModel.decManual(entry.menuItem.id) },
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        TopToast(message = uiState.toast)

        if (uiState.mode == CatatMode.MANUAL && uiState.manualCartCount > 0) {
            ManualCartBar(
                count = uiState.manualCartCount,
                totalFormatted = uiState.manualCartTotal.toRupiah(),
                onSave = viewModel::saveManualOrder,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun ModeToggle(mode: CatatMode, onModeChange: (CatatMode) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        ModeToggleButton("Dari WhatsApp", mode == CatatMode.WA, { onModeChange(CatatMode.WA) }, Modifier.weight(1f))
        ModeToggleButton("Manual", mode == CatatMode.MANUAL, { onModeChange(CatatMode.MANUAL) }, Modifier.weight(1f))
    }
}

@Composable
private fun ModeToggleButton(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = label,
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        color = fg,
        style = MaterialTheme.typography.labelLarge,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}

@Composable
private fun WaSection(
    waText: String,
    onWaTextChange: (String) -> Unit,
    onProcess: () -> Unit,
    preview: ParsedOrderDraft?,
    hasUnresolved: Boolean,
    catalogForPicker: List<MenuItem>,
    onNameChange: (String) -> Unit,
    onQtyInc: (Int) -> Unit,
    onQtyDec: (Int) -> Unit,
    onConfirmItem: (Int) -> Unit,
    onResolveItem: (Int, MenuItem) -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Tempel isi chat pesanan",
            modifier = Modifier.padding(bottom = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = waText,
            onValueChange = onWaTextChange,
            placeholder = { Text("Contoh: 2x nasi goreng spesial, es teh manis 1, an: bu sari") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            minLines = 6
        )
        Button(
            onClick = onProcess,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Proses Otomatis", fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Menu dicocokkan otomatis dari katalog. Nama pelanggan & jumlah bisa diedit sebelum disimpan.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (preview != null) {
            ParsedPreviewCard(
                preview = preview,
                hasUnresolved = hasUnresolved,
                catalogForPicker = catalogForPicker,
                onNameChange = onNameChange,
                onQtyInc = onQtyInc,
                onQtyDec = onQtyDec,
                onConfirmItem = onConfirmItem,
                onResolveItem = onResolveItem,
                onDiscard = onDiscard,
                onSave = onSave,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun ParsedPreviewCard(
    preview: ParsedOrderDraft,
    hasUnresolved: Boolean,
    catalogForPicker: List<MenuItem>,
    onNameChange: (String) -> Unit,
    onQtyInc: (Int) -> Unit,
    onQtyDec: (Int) -> Unit,
    onConfirmItem: (Int) -> Unit,
    onResolveItem: (Int, MenuItem) -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = UmkmTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = "Nama pelanggan",
            modifier = Modifier.padding(bottom = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = preview.customerName,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            preview.items.forEachIndexed { index, item ->
                ParsedItemRow(
                    item = item,
                    catalogForPicker = catalogForPicker,
                    onQtyInc = { onQtyInc(index) },
                    onQtyDec = { onQtyDec(index) },
                    onConfirm = { onConfirmItem(index) },
                    onResolve = { chosen -> onResolveItem(index, chosen) }
                )
            }
        }

        if (preview.skippedLines > 0) {
            Text(
                text = "${preview.skippedLines} baris tidak dikenali dan dilewati",
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.bodySmall,
                color = ext.cancelNoteFg
            )
        }

        HorizontalDivider(modifier = Modifier.padding(top = 14.dp), color = ext.dashedBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val total = preview.items.sumOf { it.price * it.qty }
            Text(text = total.toRupiah(), style = MaterialTheme.typography.titleLarge)
        }

        if (hasUnresolved) {
            Text(
                text = "Tentukan dulu menu untuk semua item bertanda kuning sebelum menyimpan.",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = ext.cancelNoteFg
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("Batal", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSave,
                enabled = !hasUnresolved,
                modifier = Modifier.weight(2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Pesanan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ParsedItemRow(
    item: ParsedOrderItem,
    catalogForPicker: List<MenuItem>,
    onQtyInc: () -> Unit,
    onQtyDec: () -> Unit,
    onConfirm: () -> Unit,
    onResolve: (MenuItem) -> Unit
) {
    var pickerExpanded by remember { mutableStateOf(false) }
    val ext = UmkmTheme.extendedColors
    val badgeColors = when (item.matchStatus) {
        MatchStatus.AUTO -> ext.statusSelesai
        MatchStatus.CONFIRM, MatchStatus.UNKNOWN -> ext.statusDiproses
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    MatchStatusDot(colors = badgeColors, modifier = Modifier.padding(start = 6.dp))
                }
                Text(
                    text = if (item.matchStatus == MatchStatus.UNKNOWN) "Belum dikenali" else "${item.price.toRupiah()} / porsi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            QtyStepper(
                qty = item.qty,
                onIncrement = onQtyInc,
                onDecrement = onQtyDec,
                buttonSize = 26.dp
            )
        }

        if (item.matchStatus != MatchStatus.AUTO) {
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (item.matchStatus == MatchStatus.CONFIRM) {
                    TextButton(onClick = onConfirm) { Text("Konfirmasi") }
                }
                Box {
                    TextButton(onClick = { pickerExpanded = true }) {
                        Text(if (item.matchStatus == MatchStatus.CONFIRM) "Ganti" else "Pilih Menu")
                    }
                    DropdownMenu(expanded = pickerExpanded, onDismissRequest = { pickerExpanded = false }) {
                        catalogForPicker.forEach { menu ->
                            DropdownMenuItem(
                                text = { Text(menu.name) },
                                onClick = {
                                    pickerExpanded = false
                                    onResolve(menu)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchStatusDot(colors: StatusColors, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(colors.fg)
    )
}

@Composable
private fun MenuCatalogRow(
    name: String,
    priceFormatted: String,
    qty: Int,
    onInc: () -> Unit,
    onDec: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(
                text = priceFormatted,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        QtyStepper(qty = qty, onIncrement = onInc, onDecrement = onDec)
    }
}

@Composable
private fun ManualCartBar(
    count: Int,
    totalFormatted: String,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = UmkmTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ext.toastBg, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "$count item",
                style = MaterialTheme.typography.bodySmall,
                color = ext.toastOnBg.copy(alpha = 0.75f)
            )
            Text(text = totalFormatted, style = MaterialTheme.typography.titleMedium, color = ext.toastOnBg)
        }
        Button(onClick = onSave, shape = RoundedCornerShape(10.dp)) {
            Text("Simpan Pesanan", fontWeight = FontWeight.Bold)
        }
    }
}
