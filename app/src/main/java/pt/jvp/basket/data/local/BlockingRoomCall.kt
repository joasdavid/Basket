package pt.jvp.basket.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

internal fun <T> blockingRoomCall(block: suspend () -> T): T {
    return runBlocking(Dispatchers.IO) { block() }
}
