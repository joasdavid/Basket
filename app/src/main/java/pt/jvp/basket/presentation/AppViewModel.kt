package pt.jvp.basket.presentation

import androidx.lifecycle.ViewModel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {
    private val mutableDestination = MutableStateFlow<AppDestination>(AppDestination.ShoppingList)

    val destination: StateFlow<AppDestination> = mutableDestination.asStateFlow()

    fun onIntent(intent: AppIntent) {
        when (intent) {
            AppIntent.OpenStores -> mutableDestination.value = AppDestination.Stores
            AppIntent.Back -> mutableDestination.value = AppDestination.ShoppingList
        }
    }
}
