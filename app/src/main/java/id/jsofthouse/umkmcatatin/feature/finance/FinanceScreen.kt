package id.jsofthouse.umkmcatatin.feature.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.ui.component.label
import id.jsofthouse.umkmcatatin.ui.theme.UmkmTheme

@Composable
fun FinanceScreen(
    modifier: Modifier = Modifier,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = UmkmTheme.extendedColors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        item {
            Text(text = "Keuangan", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Ringkasan pemasukan usaha",
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .background(
                        Brush.linearGradient(listOf(ext.gradientStart, ext.gradientEnd)),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    text = "OMZET HARI INI",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Text(
                    text = uiState.omzetHariIniFormatted,
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    label = "Transaksi Selesai",
                    value = uiState.transaksiSelesaiCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Rata-rata/Transaksi",
                    value = uiState.rataRataFormatted,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Tren 7 Hari",
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.titleMedium
            )
            WeekChart(bars = uiState.weekBars, modifier = Modifier.padding(top = 14.dp))

            Text(
                text = "Berdasarkan Channel",
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.titleMedium
            )
            ChannelBreakdownCard(entries = uiState.channelBreakdown, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, modifier = Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleLarge)
    }
}

private val MaxBarHeight = 64.dp

@Composable
private fun WeekChart(bars: List<WeekBarUi>, modifier: Modifier = Modifier) {
    val ext = UmkmTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(MaxBarHeight * bar.heightPct / 100)
                        .background(
                            if (bar.isToday) MaterialTheme.colorScheme.primary else ext.chartBarInactive,
                            RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                        )
                )
                Text(
                    text = bar.label,
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bar.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChannelBreakdownCard(entries: List<ChannelBreakdownEntry>, modifier: Modifier = Modifier) {
    val ext = UmkmTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        entries.forEach { entry ->
            val color = when (entry.channel) {
                OrderChannel.WA_CHAT -> ext.channelWaChart
                OrderChannel.LANGSUNG -> ext.channelLangsungChart
            }
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.channel.label(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${entry.amountFormatted} · ${entry.pct}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .height(8.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(100.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(entry.pct / 100f)
                            .fillMaxHeight()
                            .background(color, RoundedCornerShape(100.dp))
                    )
                }
            }
        }
    }
}
