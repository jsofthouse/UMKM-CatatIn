package id.jsofthouse.umkmcatatin.feature.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.dao.ChannelRevenueRow
import id.jsofthouse.umkmcatatin.data.local.dao.DailyRevenueRow
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.repository.OrderRepository
import id.jsofthouse.umkmcatatin.util.shortDayLabel
import id.jsofthouse.umkmcatatin.util.toRupiah
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private val ID_LOCALE: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()
private val DAY_KEY_FORMAT = SimpleDateFormat("yyyy-MM-dd", ID_LOCALE)

@HiltViewModel
class FinanceViewModel @Inject constructor(
    orderRepository: OrderRepository
) : ViewModel() {

    val uiState = combine(
        orderRepository.observeTodayRevenue(),
        orderRepository.observeTodayCompletedCount(),
        orderRepository.observeDailyRevenueLast7Days(),
        orderRepository.observeChannelBreakdownLast7Days()
    ) { todayRevenue, completedCount, dailyRows, channelRows ->
        FinanceUiState(
            omzetHariIniFormatted = todayRevenue.toRupiah(),
            transaksiSelesaiCount = completedCount,
            rataRataFormatted = (if (completedCount > 0) todayRevenue / completedCount else 0L).toRupiah(),
            weekBars = buildWeekBars(dailyRows),
            channelBreakdown = buildChannelBreakdown(channelRows)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FinanceUiState())

    private fun buildWeekBars(rows: List<DailyRevenueRow>): List<WeekBarUi> {
        val byDay = rows.associate { it.day to it.total }
        val today = Calendar.getInstance()
        val days = (6 downTo 0).map { offset ->
            val cal = today.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            val key = DAY_KEY_FORMAT.format(cal.time)
            val amount = byDay[key] ?: 0L
            val isToday = offset == 0
            val label = if (isToday) "Ini" else shortDayLabel(cal.timeInMillis)
            Triple(label, amount, isToday)
        }
        val maxAmount = days.maxOf { it.second }.coerceAtLeast(1)
        return days.map { (label, amount, isToday) ->
            val pct = (amount.toDouble() * 100 / maxAmount).roundToInt().coerceAtLeast(6)
            WeekBarUi(label = label, heightPct = pct, isToday = isToday)
        }
    }

    private fun buildChannelBreakdown(rows: List<ChannelRevenueRow>): List<ChannelBreakdownEntry> {
        val byChannel = rows.associate { it.channel to it.total }
        val total = byChannel.values.sum().coerceAtLeast(1)
        return listOf(OrderChannel.WA_CHAT, OrderChannel.LANGSUNG).map { channel ->
            val amount = byChannel[channel] ?: 0L
            ChannelBreakdownEntry(
                channel = channel,
                amountFormatted = amount.toRupiah(),
                pct = (amount.toDouble() * 100 / total).roundToInt()
            )
        }
    }
}
