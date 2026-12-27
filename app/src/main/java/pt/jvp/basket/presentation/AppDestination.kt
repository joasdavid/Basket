package pt.jvp.basket.presentation

sealed interface AppDestination {
    data object ShoppingList : AppDestination
    data object Stores : AppDestination
}
