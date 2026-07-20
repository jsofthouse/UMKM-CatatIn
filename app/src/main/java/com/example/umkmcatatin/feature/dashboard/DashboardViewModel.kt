package com.example.umkmcatatin.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umkmcatatin.data.local.entity.OrderStatus
import com.example.umkmcatatin.data.repository.OrderRepository
import com.example.umkmcatatin.util.todayLabel
import com.example.umkmcatatin.util.toRupiah
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val selectedOrderId = MutableStateFlow<Long?>(null)

    private val selectedOrder = selectedOrderId.flatMapLatest { id ->
        if (id == null) flowOf(null) else orderRepository.observeOrder(id)
    }

    val uiState = combine(
        orderRepository.observeTodayRevenue(),
        orderRepository.observeTodayOrderCount(),
        orderRepository.observeActiveOrderCount(),
        orderRepository.observeAllOrders(),
        selectedOrder
    ) { revenue, orderCount, activeCount, allOrders, selected ->
        DashboardUiState(
            todayLabel = todayLabel(),
            omzetHariIniFormatted = revenue.toRupiah(),
            jumlahPesananHariIni = orderCount,
            pesananAktif = activeCount,
            recentOrders = allOrders.take(4),
            selectedOrder = selected
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun openOrder(orderId: Long) {
        selectedOrderId.value = orderId
    }

    fun closeOrder() {
        selectedOrderId.value = null
    }

    fun updateStatus(orderId: Long, status: OrderStatus) {
        viewModelScope.launch { orderRepository.updateStatus(orderId, status) }
    }
}
