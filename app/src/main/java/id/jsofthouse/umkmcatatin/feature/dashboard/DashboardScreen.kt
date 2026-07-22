package id.jsofthouse.umkmcatatin.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.feature.order.OrderDetailSheet
import id.jsofthouse.umkmcatatin.ui.component.OrderCard
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

@Composable
fun DashboardScreen(
    onNavigateToPesanan: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        item {
            Text(text = "Halo, ${uiState.storeName}", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = uiState.todayLabel,
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OmzetCard(
                amountFormatted = uiState.omzetHariIniFormatted,
                modifier = Modifier.padding(top = 20.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Pesanan Hari Ini",
                    value = uiState.jumlahPesananHariIni.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Pesanan Aktif",
                    value = uiState.pesananAktif.toString(),
                    valueColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(text = "Pesanan Terbaru", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onNavigateToPesanan) {
                    Text("Lihat semua", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (uiState.recentOrders.isEmpty()) {
            item {
                Text(
                    text = "Belum ada pesanan hari ini",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            items(uiState.recentOrders, key = { it.id }) { order ->
                OrderCard(
                    order = order,
                    onClick = { viewModel.openOrder(order.id) },
                    modifier = Modifier.padding(top = 10.dp)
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
private fun OmzetCard(amountFormatted: String, modifier: Modifier = Modifier) {
    val ext = UmkmTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(ext.gradientStart, ext.gradientEnd)),
                RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Text(
            text = "OMZET HARI INI",
            style = MaterialTheme.typography.labelMedium,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
        )
        Text(
            text = amountFormatted,
            modifier = Modifier.padding(top = 6.dp),
            style = MaterialTheme.typography.displaySmall,
            color = androidx.compose.ui.graphics.Color.White
        )
        Text(
            text = "dari pesanan berstatus Selesai",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.titleLarge,
            color = valueColor
        )
    }
}
