package pt.jvp.basket.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import pt.jvp.basket.data.InMemoryShoppingItemRepository
import pt.jvp.basket.data.InMemoryStoreRepository
import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.repository.ShoppingItemRepository
import pt.jvp.basket.domain.repository.StoreRepository
import pt.jvp.basket.presentation.AppViewModel
import pt.jvp.basket.presentation.list.ShoppingListViewModel
import pt.jvp.basket.presentation.stores.StoresViewModel

val appModule = module {
    singleOf(::InMemoryShoppingItemRepository) bind ShoppingItemRepository::class
    singleOf(::InMemoryStoreRepository) bind StoreRepository::class
    single { ShoppingList(get(), get()) }
    viewModelOf(::AppViewModel)
    viewModelOf(::ShoppingListViewModel)
    viewModelOf(::StoresViewModel)
}
