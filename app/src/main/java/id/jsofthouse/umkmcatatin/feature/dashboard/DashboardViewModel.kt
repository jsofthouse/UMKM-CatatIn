package id.jsofthouse.umkmcatatin.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.data.repository.OrderRepository
import id.jsofthouse.umkmcatatin.data.repository.StoreRepository
import id.jsofthouse.umkmcatatin.domain.model.Order
import id.jsofthouse.umkmcatatin.util.todayLabel
import id.jsofthouse.umkmcatatin.util.toRupiah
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

private data class OrderSectionState(
    val revenue: Long,
    val orderCount: Int,
    val activeCount: Int,
    val allOrders: List<Order>,
    val selected: Order?
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val storeRepository: StoreRepository
) : ViewModel() {

    private val selectedOrderId = MutableStateFlow<Long?>(null)

    private val selectedOrder = selectedOrderId.flatMapLatest { id ->
        if (id == null) flowOf(null) else orderRepository.observeOrder(id)
    }

    private val orderSection = combine(
        orderRepository.observeTodayRevenue(),
        orderRepository.observeTodayOrderCount(),
        orderRepository.observeActiveOrderCount(),
        orderRepository.observeAllOrders(),
        selectedOrder
    ) { revenue, orderCount, activeCount, allOrders, selected ->
        OrderSectionState(revenue, orderCount, activeCount, allOrders, selected)
    }

    val uiState = combine(
        orderSection,
        storeRepository.observeStore()
    ) { order, store ->
        DashboardUiState(
            storeName = store.name,
            todayLabel = todayLabel(),
            omzetHariIniFormatted = order.revenue.toRupiah(),
            jumlahPesananHariIni = order.orderCount,
            pesananAktif = order.activeCount,
            recentOrders = order.allOrders.take(4),
            selectedOrder = order.selected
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
