package io.jeiel85.dockmode.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

object TickerFlow {
    /** Emits right after every full second, so the clock changes together with the system clock. */
    fun seconds(): Flow<Long> = flow {
        while (true) {
            val now = System.currentTimeMillis()
            emit(now)
            delay(1_000L - System.currentTimeMillis() % 1_000L)
        }
    }
}
