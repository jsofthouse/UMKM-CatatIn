package id.jsofthouse.umkmcatatin.feature.order

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.domain.model.Order
import id.jsofthouse.umkmcatatin.ui.component.ChannelBadge
import id.jsofthouse.umkmcatatin.ui.component.StatusBadge
import id.jsofthouse.umkmcatatin.ui.component.label
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme
import id.jsofthouse.umkmcatatin.util.toRupiah

private enum class DetailActionKind { FORWARD, CANCEL }
private data class DetailAction(val label: String, val kind: DetailActionKind, val targetStatus: OrderStatus)

private fun detailActionsFor(status: OrderStatus, channel: OrderChannel): List<DetailAction> = when (status) {
    OrderStatus.BARU -> listOf(
        DetailAction("Tandai Diproses", DetailActionKind.FORWARD, OrderStatus.DIPROSES),
        DetailAction("Batalkan", DetailActionKind.CANCEL, OrderStatus.DIBATALKAN)
    )
    OrderStatus.DIPROSES -> if (channel == OrderChannel.LANGSUNG) {
        listOf(
            DetailAction("Tandai Selesai", DetailActionKind.FORWARD, OrderStatus.SELESAI),
            DetailAction("Batalkan", DetailActionKind.CANCEL, OrderStatus.DIBATALKAN)
        )
    } else {
        listOf(
            DetailAction("Tandai Diantar", DetailActionKind.FORWARD, OrderStatus.DIANTAR),
            DetailAction("Batalkan", DetailActionKind.CANCEL, OrderStatus.DIBATALKAN)
        )
    }
    OrderStatus.DIANTAR -> listOf(DetailAction("Tandai Selesai", DetailActionKind.FORWARD, OrderStatus.SELESAI))
    OrderStatus.SELESAI, OrderStatus.DIBATALKAN -> emptyList()
}

private fun stepsFor(channel: OrderChannel): List<OrderStatus> =
    if (channel == OrderChannel.LANGSUNG) {
        listOf(OrderStatus.BARU, OrderStatus.DIPROSES, OrderStatus.SELESAI)
    } else {
        listOf(OrderStatus.BARU, OrderStatus.DIPROSES, OrderStatus.DIANTAR, OrderStatus.SELESAI)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailSheet(
    order: Order,
    onDismiss: () -> Unit,
    onUpdateStatus: (OrderStatus) -> Unit
) {
    var pendingCancel by remember(order.id) { mutableStateOf(false) }

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.85f).dp
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .heightIn(max = maxSheetHeight)
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(weight = 1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(text = order.customerName, style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChannelBadge(channel = order.channel, pill = true)
                    StatusBadge(status = order.status)
                }

                if (order.status == OrderStatus.DIBATALKAN) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .background(UmkmTheme.extendedColors.cancelNoteBg, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = order.note ?: "Pesanan dibatalkan",
                            color = UmkmTheme.extendedColors.cancelNoteFg,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                } else {
                    StatusStepper(
                        steps = stepsFor(order.channel),
                        currentStatus = order.status,
                        modifier = Modifier.padding(top = 18.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    order.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.qty}x ${item.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = (item.price * item.qty).toRupiah(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = UmkmTheme.extendedColors.dashedBorder)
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
                    Text(text = order.totalAmount.toRupiah(), style = MaterialTheme.typography.titleLarge)
                }

                if (order.rawWaText != null) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        Text(
                            text = "Teks asli WhatsApp",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = order.rawWaText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            val actions = detailActionsFor(order.status, order.channel)
            if (actions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    actions.forEach { action ->
                        when (action.kind) {
                            DetailActionKind.FORWARD -> Button(
                                onClick = { onUpdateStatus(action.targetStatus) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text(action.label, fontWeight = FontWeight.Bold) }

                            DetailActionKind.CANCEL -> OutlinedButton(
                                onClick = { pendingCancel = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) { Text(action.label, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (pendingCancel) {
        AlertDialog(
            onDismissRequest = { pendingCancel = false },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Pesanan ${order.customerName} akan ditandai Dibatalkan dan tidak dihitung ke omzet.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingCancel = false
                    onUpdateStatus(OrderStatus.DIBATALKAN)
                }) { Text("Batalkan", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancel = false }) { Text("Tidak") }
            }
        )
    }
}

@Composable
private fun StatusStepper(steps: List<OrderStatus>, currentStatus: OrderStatus, modifier: Modifier = Modifier) {
    val currentIndex = steps.indexOf(currentStatus)
    Row(modifier = modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, step ->
            val active = index <= currentIndex
            val color = if (active) MaterialTheme.colorScheme.primary else UmkmTheme.extendedColors.dashedBorder
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(color)
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(9.dp)
                        .background(color, shape = CircleShape)
                )
                Text(
                    text = step.label(),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
