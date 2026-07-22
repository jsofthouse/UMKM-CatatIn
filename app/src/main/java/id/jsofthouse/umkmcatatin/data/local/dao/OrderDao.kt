package id.jsofthouse.umkmcatatin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.local.entity.OrderEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.data.local.relation.OrderWithItems
import kotlinx.coroutines.flow.Flow

data class DailyRevenueRow(val day: String, val total: Long)
data class ChannelRevenueRow(val channel: OrderChannel, val total: Long)

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM order_header ORDER BY orderDate DESC")
    fun observeAllWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM order_header WHERE id = :orderId")
    fun observeOrderWithItems(orderId: Long): Flow<OrderWithItems?>

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("UPDATE order_header SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateStatus(orderId: Long, status: OrderStatus, updatedAt: Long)

    @Query(
        "SELECT COALESCE(SUM(totalAmount), 0) FROM order_header " +
            "WHERE status = 'SELESAI' AND orderDate BETWEEN :start AND :end"
    )
    fun observeRevenueInRange(start: Long, end: Long): Flow<Long>

    @Query("SELECT COUNT(*) FROM order_header WHERE orderDate BETWEEN :start AND :end")
    fun observeOrderCountInRange(start: Long, end: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM order_header WHERE status IN ('BARU', 'DIPROSES', 'DIANTAR')")
    fun observeActiveOrderCount(): Flow<Int>

    @Query(
        "SELECT COUNT(*) FROM order_header " +
            "WHERE status = 'SELESAI' AND orderDate BETWEEN :start AND :end"
    )
    fun observeCompletedCountInRange(start: Long, end: Long): Flow<Int>

    @Query(
        "SELECT strftime('%Y-%m-%d', orderDate / 1000, 'unixepoch', 'localtime') AS day, " +
            "SUM(totalAmount) AS total FROM order_header " +
            "WHERE status = 'SELESAI' AND orderDate >= :since GROUP BY day"
    )
    fun observeDailyRevenueSince(since: Long): Flow<List<DailyRevenueRow>>

    @Query(
        "SELECT channel, COALESCE(SUM(totalAmount), 0) AS total FROM order_header " +
            "WHERE status != 'DIBATALKAN' AND orderDate BETWEEN :start AND :end GROUP BY channel"
    )
    fun observeChannelBreakdown(start: Long, end: Long): Flow<List<ChannelRevenueRow>>
}
