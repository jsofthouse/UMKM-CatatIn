package id.jsofthouse.umkmcatatin.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import id.jsofthouse.umkmcatatin.data.local.AppDatabase
import id.jsofthouse.umkmcatatin.data.local.MIGRATION_1_2
import id.jsofthouse.umkmcatatin.data.local.MIGRATION_2_3
import id.jsofthouse.umkmcatatin.data.local.dao.CustomerDao
import id.jsofthouse.umkmcatatin.data.local.dao.IgnoreWordDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuCategoryDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuItemAliasDao
import id.jsofthouse.umkmcatatin.data.local.dao.MenuItemDao
import id.jsofthouse.umkmcatatin.data.local.dao.OrderDao
import id.jsofthouse.umkmcatatin.data.local.dao.StoreDao
import id.jsofthouse.umkmcatatin.data.local.seedDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        menuItemDaoProvider: Provider<MenuItemDao>,
        customerDaoProvider: Provider<CustomerDao>,
        orderDaoProvider: Provider<OrderDao>,
        storeDaoProvider: Provider<StoreDao>,
        ignoreWordDaoProvider: Provider<IgnoreWordDao>
    ): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        seedDatabase(
                            menuItemDaoProvider.get(),
                            customerDaoProvider.get(),
                            orderDaoProvider.get(),
                            storeDaoProvider.get(),
                            ignoreWordDaoProvider.get()
                        )
                    }
                }
            })
            .build()
    }

    @Provides
    fun provideMenuItemDao(database: AppDatabase): MenuItemDao = database.menuItemDao()

    @Provides
    fun provideMenuCategoryDao(database: AppDatabase): MenuCategoryDao = database.menuCategoryDao()

    @Provides
    fun provideMenuItemAliasDao(database: AppDatabase): MenuItemAliasDao = database.menuItemAliasDao()

    @Provides
    fun provideIgnoreWordDao(database: AppDatabase): IgnoreWordDao = database.ignoreWordDao()

    @Provides
    fun provideCustomerDao(database: AppDatabase): CustomerDao = database.customerDao()

    @Provides
    fun provideOrderDao(database: AppDatabase): OrderDao = database.orderDao()

    @Provides
    fun provideStoreDao(database: AppDatabase): StoreDao = database.storeDao()
}
