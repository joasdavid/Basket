package pt.jvp.basket.di

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import pt.jvp.basket.data.RoomShoppingItemRepository
import pt.jvp.basket.data.RoomStoreRepository
import pt.jvp.basket.data.local.BasketDatabase
import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.repository.ShoppingItemRepository
import pt.jvp.basket.domain.repository.StoreRepository
import pt.jvp.basket.presentation.AppViewModel
import pt.jvp.basket.presentation.list.ShoppingListViewModel
import pt.jvp.basket.presentation.stores.StoresViewModel

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            BasketDatabase::class.java,
            BasketDatabase.NAME,
        ).build()
    }
    single { get<BasketDatabase>().shoppingItemDao() }
    single { get<BasketDatabase>().storeDao() }
    single<ShoppingItemRepository> { RoomShoppingItemRepository(get()) }
    single<StoreRepository> { RoomStoreRepository(get()) }
    single { ShoppingList(get(), get()) }
    viewModelOf(::AppViewModel)
    viewModelOf(::ShoppingListViewModel)
    viewModelOf(::StoresViewModel)
}
