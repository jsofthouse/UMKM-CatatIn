package id.jsofthouse.umkmcatatin.data.repository

import id.jsofthouse.umkmcatatin.data.local.dao.StoreDao
import id.jsofthouse.umkmcatatin.data.local.entity.StoreEntity
import id.jsofthouse.umkmcatatin.domain.model.Store
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class StoreRepository @Inject constructor(
    private val storeDao: StoreDao
) {
    fun observeStore(): Flow<Store> =
        storeDao.observeStore().map { it?.toDomain() ?: Store.DEFAULT }

    suspend fun updateStore(store: Store) {
        storeDao.upsert(
            StoreEntity(
                name = store.name,
                address = store.address,
                phone = store.phone,
                receiptFooter = store.receiptFooter
            )
        )
    }
}

private fun StoreEntity.toDomain() = Store(
    name = name,
    address = address,
    phone = phone,
    receiptFooter = receiptFooter
)
