package id.jsofthouse.umkmcatatin.data.repository

import id.jsofthouse.umkmcatatin.data.local.dao.ChannelRevenueRow
import id.jsofthouse.umkmcatatin.data.local.dao.DailyRevenueRow
import id.jsofthouse.umkmcatatin.data.local.dao.OrderDao
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.local.entity.OrderEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.data.local.relation.OrderWithItems
import id.jsofthouse.umkmcatatin.domain.model.Order
import id.jsofthouse.umkmcatatin.domain.model.OrderItem
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class NewOrderItemInput(
    val menuItemId: Long,
    val name: String,
    val price: Long,
    val qty: Int
)

data class NewOrderRequest(
    val customerName: String,
    val channel: OrderChannel,
    val items: List<NewOrderItemInput>,
    val rawWaText: String? = null
)

@Singleton
class OrderRepository @Inject constructor(
    private val orderDao: OrderDao
) {
    fun observeAllOrders(): Flow<List<Order>> =
        orderDao.observeAllWithItems().map { list -> list.map { it.toDomain() } }

    fun observeOrder(orderId: Long): Flow<Order?> =
        orderDao.observeOrderWithItems(orderId).map { it?.toDomain() }

    suspend fun saveOrder(request: NewOrderRequest, customerId: Long): Long {
        val total = request.items.sumOf { it.price * it.qty }
        val orderId = orderDao.insertOrder(
            OrderEntity(
                customerId = customerId,
                channel = request.channel,
                status = OrderStatus.BARU,
                orderDate = System.currentTimeMillis(),
                rawWaText = request.rawWaText,
                totalAmount = total
            )
        )
        orderDao.insertItems(
            request.items.map { item ->
                OrderItemEntity(
                    orderId = orderId,
                    menuItemId = item.menuItemId,
                    menuNameSnapshot = item.name,
                    priceSnapshot = item.price,
                    qty = item.qty
                )
            }
        )
        return orderId
    }

    suspend fun updateStatus(orderId: Long, status: OrderStatus) {
        orderDao.updateStatus(orderId, status, System.currentTimeMillis())
    }

    fun observeTodayRevenue(): Flow<Long> {
        val (start, end) = todayRange()
        return orderDao.observeRevenueInRange(start, end)
    }

    fun observeTodayOrderCount(): Flow<Int> {
        val (start, end) = todayRange()
        return orderDao.observeOrderCountInRange(start, end)
    }

    fun observeActiveOrderCount(): Flow<Int> = orderDao.observeActiveOrderCount()

    fun observeTodayCompletedCount(): Flow<Int> {
        val (start, end) = todayRange()
        return orderDao.observeCompletedCountInRange(start, end)
    }

    fun observeDailyRevenueLast7Days(): Flow<List<DailyRevenueRow>> =
        orderDao.observeDailyRevenueSince(startOfDaysAgo(6))

    fun observeChannelBreakdownLast7Days(): Flow<List<ChannelRevenueRow>> =
        orderDao.observeChannelBreakdown(startOfDaysAgo(6), System.currentTimeMillis())

    private fun todayRange(): Pair<Long, Long> {
        val start = startOfDaysAgo(0)
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = start
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        return start to calendar.timeInMillis
    }

    private fun startOfDaysAgo(days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

private fun OrderWithItems.toDomain(): Order = Order(
    id = order.id,
    customerName = customer?.name ?: "Pelanggan",
    channel = order.channel,
    status = order.status,
    orderDate = order.orderDate,
    rawWaText = order.rawWaText,
    note = order.note,
    totalAmount = order.totalAmount,
    items = items.map { item ->
        OrderItem(
            menuItemId = item.menuItemId,
            name = item.menuNameSnapshot,
            price = item.priceSnapshot,
            qty = item.qty
        )
    }
)
