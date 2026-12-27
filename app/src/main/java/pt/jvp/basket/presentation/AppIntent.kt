package pt.jvp.basket.presentation

sealed interface AppIntent {
    data object OpenStores : AppIntent
    data object Back : AppIntent
}
