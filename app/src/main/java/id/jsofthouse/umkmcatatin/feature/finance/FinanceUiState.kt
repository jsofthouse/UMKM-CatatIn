package id.jsofthouse.umkmcatatin.feature.finance

import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel

data class WeekBarUi(val label: String, val heightPct: Int, val isToday: Boolean)

data class ChannelBreakdownEntry(val channel: OrderChannel, val amountFormatted: String, val pct: Int)

data class FinanceUiState(
    val omzetHariIniFormatted: String = "Rp0",
    val transaksiSelesaiCount: Int = 0,
    val rataRataFormatted: String = "Rp0",
    val weekBars: List<WeekBarUi> = emptyList(),
    val channelBreakdown: List<ChannelBreakdownEntry> = emptyList()
)
