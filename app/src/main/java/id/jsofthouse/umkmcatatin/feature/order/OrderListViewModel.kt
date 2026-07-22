package id.jsofthouse.umkmcatatin.feature.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.data.repository.OrderRepository
import id.jsofthouse.umkmcatatin.domain.model.Order
import id.jsofthouse.umkmcatatin.ui.component.label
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
class OrderListViewModel @Inject constructor(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val statusFilter = MutableStateFlow<OrderStatus?>(null)
    private val selectedOrderId = MutableStateFlow<Long?>(null)

    private val selectedOrder = selectedOrderId.flatMapLatest { id ->
        if (id == null) flowOf(null) else orderRepository.observeOrder(id)
    }

    val uiState = combine(
        orderRepository.observeAllOrders(),
        statusFilter,
        selectedOrder
    ) { orders, filter, selected ->
        OrderListUiState(
            filters = buildFilters(orders, filter),
            filteredOrders = if (filter == null) orders else orders.filter { it.status == filter },
            selectedOrder = selected
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrderListUiState())

    fun selectFilter(status: OrderStatus?) {
        statusFilter.value = status
    }

    fun openOrder(orderId: Long) {
        selectedOrderId.value = orderId
    }

    fun closeOrder() {
        selectedOrderId.value = null
    }

    fun updateStatus(orderId: Long, status: OrderStatus) {
        viewModelScope.launch { orderRepository.updateStatus(orderId, status) }
    }

    private fun buildFilters(orders: List<Order>, selected: OrderStatus?): List<StatusFilterOption> {
        val all = StatusFilterOption(
            status = null,
            label = "Semua",
            count = orders.size,
            selected = selected == null
        )
        val perStatus = OrderStatus.entries.map { status ->
            StatusFilterOption(
                status = status,
                label = status.label(),
                count = orders.count { it.status == status },
                selected = selected == status
            )
        }
        return listOf(all) + perStatus
    }
}
