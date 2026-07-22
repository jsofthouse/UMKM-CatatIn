package id.jsofthouse.umkmcatatin.feature.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.ui.component.OrderCard
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

@Composable
fun OrderListScreen(
    modifier: Modifier = Modifier,
    viewModel: OrderListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        item {
            Text(text = "Pesanan", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Kelola status pesanan masuk",
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.filters.forEach { filter ->
                    FilterChip(
                        label = "${filter.label} (${filter.count})",
                        selected = filter.selected,
                        onClick = { viewModel.selectFilter(filter.status) }
                    )
                }
            }
        }

        if (uiState.filteredOrders.isEmpty()) {
            item {
                Text(
                    text = "Belum ada pesanan dengan status ini",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            items(uiState.filteredOrders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    onClick = { viewModel.openOrder(order.id) },
                    modifier = Modifier.padding(top = 10.dp),
                    showChannelAsBadge = true
                )
            }
        }
    }

    uiState.selectedOrder?.let { order ->
        OrderDetailSheet(
            order = order,
            onDismiss = viewModel::closeOrder,
            onUpdateStatus = { status -> viewModel.updateStatus(order.id, status) }
        )
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val ext = UmkmTheme.extendedColors
    val bg = if (selected) MaterialTheme.colorScheme.primary else ext.neutralChipBg
    val fg = if (selected) androidx.compose.ui.graphics.Color.White else ext.neutralChipFg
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
