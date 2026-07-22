package id.jsofthouse.umkmcatatin.data.local

import id.jsofthouse.umkmcatatin.data.local.dao.CustomerDao
import id.jsofthouse.umkmcatatin.data.local.dao.IgnoreWordDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuItemDao
import id.jsofthouse.umkmcatatin.data.local.dao.OrderDao
import id.jsofthouse.umkmcatatin.data.local.dao.StoreDao
import id.jsofthouse.umkmcatatin.data.local.entity.CustomerEntity
import id.jsofthouse.umkmcatatin.data.local.entity.IgnoreWordEntity
import id.jsofthouse.umkmcatatin.data.local.entity.MenuItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderChannel
import id.jsofthouse.umkmcatatin.data.local.entity.OrderEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderItemEntity
import id.jsofthouse.umkmcatatin.data.local.entity.OrderStatus
import id.jsofthouse.umkmcatatin.data.local.entity.StoreEntity
import java.util.Calendar

/**
 * Seeds a fresh install with the same demo catalog/orders as the design mockup
 * ("Warung Ibu Sari"), so first run looks and behaves like the design out of the box.
 */
internal suspend fun seedDatabase(
    menuItemDao: MenuItemDao,
    customerDao: CustomerDao,
    orderDao: OrderDao,
    storeDao: StoreDao,
    ignoreWordDao: IgnoreWordDao
) {
    val menuIds = seedMenu(menuItemDao)
    seedOrders(customerDao, orderDao, menuIds)
    seedStore(storeDao)
    seedIgnoreWords(ignoreWordDao)
}

private suspend fun seedIgnoreWords(ignoreWordDao: IgnoreWordDao) {
    DEFAULT_IGNORE_WORDS.forEach { word ->
        ignoreWordDao.insert(IgnoreWordEntity(word = word, isDefault = true))
    }
}

private suspend fun seedStore(storeDao: StoreDao) {
    storeDao.upsert(
        StoreEntity(
            name = "Warung Ibu Sari",
            address = "",
            phone = "",
            receiptFooter = "Terima kasih telah berbelanja."
        )
    )
}

private data class SeedMenuItem(val key: String, val name: String, val price: Long)

private val SEED_MENU = listOf(
    SeedMenuItem("m1", "Nasi Goreng Spesial", 18_000),
    SeedMenuItem("m2", "Ayam Geprek Sambal Bawang", 16_000),
    SeedMenuItem("m3", "Mie Ayam Bakso", 14_000),
    SeedMenuItem("m4", "Nasi Uduk Komplit", 12_000),
    SeedMenuItem("m5", "Soto Ayam", 13_000),
    SeedMenuItem("m6", "Es Teh Manis", 5_000),
    SeedMenuItem("m7", "Es Jeruk Peras", 6_000),
    SeedMenuItem("m8", "Teh Anget", 3_000),
    SeedMenuItem("m9", "Kerupuk", 2_000),
    SeedMenuItem("m10", "Gorengan (5 pcs)", 8_000)
)

private suspend fun seedMenu(menuItemDao: MenuItemDao): Map<String, MenuItemEntity> {
    val entities = SEED_MENU.map { MenuItemEntity(name = it.name, price = it.price, categoryId = null) }
    val generatedIds = menuItemDao.insertAll(entities)
    return SEED_MENU.indices.associate { i ->
        SEED_MENU[i].key to entities[i].copy(id = generatedIds[i])
    }
}

private data class SeedItem(val menuKey: String, val qty: Int)

private data class SeedOrder(
    val customer: String,
    val channel: OrderChannel,
    val status: OrderStatus,
    val items: List<SeedItem>,
    val hour: Int,
    val minute: Int,
    val waTextRaw: String? = null,
    val note: String? = null
)

private val SEED_ORDERS = listOf(
    SeedOrder(
        customer = "Ibu Yuli", channel = OrderChannel.WA_CHAT, status = OrderStatus.DIPROSES,
        items = listOf(SeedItem("m10", 2), SeedItem("m8", 2)),
        hour = 11, minute = 35, waTextRaw = "Pesan ya:\n2x gorengan\n2 teh anget"
    ),
    SeedOrder(
        customer = "Dek Nita", channel = OrderChannel.LANGSUNG, status = OrderStatus.BARU,
        items = listOf(SeedItem("m3", 1), SeedItem("m6", 1)),
        hour = 11, minute = 20
    ),
    SeedOrder(
        customer = "Pak Hendra", channel = OrderChannel.WA_CHAT, status = OrderStatus.DIBATALKAN,
        items = listOf(SeedItem("m5", 1)),
        hour = 11, minute = 0, waTextRaw = "Soto ayam 1", note = "Dibatalkan: salah kirim ke grup"
    ),
    SeedOrder(
        customer = "Kos Melati Blok C2", channel = OrderChannel.WA_CHAT, status = OrderStatus.DIANTAR,
        items = listOf(SeedItem("m4", 3), SeedItem("m8", 3)),
        hour = 10, minute = 5,
        waTextRaw = "Titip ya kak:\n3x nasi uduk komplit\n3 teh anget\nan: kos melati blok c2"
    ),
    SeedOrder(
        customer = "Pak Budi", channel = OrderChannel.LANGSUNG, status = OrderStatus.DIPROSES,
        items = listOf(SeedItem("m5", 1), SeedItem("m9", 1)),
        hour = 9, minute = 40
    ),
    SeedOrder(
        customer = "Bu Sari", channel = OrderChannel.WA_CHAT, status = OrderStatus.BARU,
        items = listOf(SeedItem("m1", 2), SeedItem("m6", 1)),
        hour = 9, minute = 12,
        waTextRaw = "Halo kak, mau order:\n2x nasi goreng spesial\n1 es teh manis\nan: bu sari"
    ),
    SeedOrder(
        customer = "Mas Andi", channel = OrderChannel.LANGSUNG, status = OrderStatus.SELESAI,
        items = listOf(SeedItem("m3", 2)),
        hour = 8, minute = 50
    ),
    SeedOrder(
        customer = "Rina", channel = OrderChannel.WA_CHAT, status = OrderStatus.SELESAI,
        items = listOf(SeedItem("m2", 1), SeedItem("m7", 1)),
        hour = 8, minute = 30,
        waTextRaw = "pesan: ayam geprek sambal bawang 1, es jeruk peras 1"
    ),
    SeedOrder(
        customer = "Bu Wati", channel = OrderChannel.WA_CHAT, status = OrderStatus.SELESAI,
        items = listOf(SeedItem("m1", 1), SeedItem("m10", 1)),
        hour = 7, minute = 55,
        waTextRaw = "nasi goreng spesial 1\ngorengan 1"
    )
)

private suspend fun seedOrders(
    customerDao: CustomerDao,
    orderDao: OrderDao,
    menuByKey: Map<String, MenuItemEntity>
) {
    val customerIds = mutableMapOf<String, Long>()
    for (seed in SEED_ORDERS) {
        val customerId = customerIds.getOrPut(seed.customer) {
            customerDao.insert(CustomerEntity(name = seed.customer))
        }
        val items = seed.items.map { item ->
            val menu = menuByKey.getValue(item.menuKey)
            Triple(menu, item.qty, menu.price * item.qty)
        }
        val total = items.sumOf { it.third }
        val orderId = orderDao.insertOrder(
            OrderEntity(
                customerId = customerId,
                channel = seed.channel,
                status = seed.status,
                orderDate = todayAt(seed.hour, seed.minute),
                rawWaText = seed.waTextRaw,
                note = seed.note,
                totalAmount = total
            )
        )
        orderDao.insertItems(
            items.map { (menu, qty, _) ->
                OrderItemEntity(
                    orderId = orderId,
                    menuItemId = menu.id,
                    menuNameSnapshot = menu.name,
                    priceSnapshot = menu.price,
                    qty = qty
                )
            }
        )
    }
}

private fun todayAt(hour: Int, minute: Int): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, hour)
    calendar.set(Calendar.MINUTE, minute)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
