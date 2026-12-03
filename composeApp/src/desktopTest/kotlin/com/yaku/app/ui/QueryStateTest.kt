package com.yaku.app.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QueryStateTest {
    private suspend fun QueryState<*>.awaitLoaded() = withTimeout(5_000) {
        while (!isLoaded) delay(5)
    }

    @Test
    fun refreshLoadsTheValueOffTheCallingThread() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val callerThread = Thread.currentThread()
        var loadThread: Thread? = null
        val state = QueryState(emptyList<Int>(), scope) {
            loadThread = Thread.currentThread()
            listOf(1, 2, 3)
        }
        assertFalse(state.isLoaded)

        state.refresh()
        state.awaitLoaded()

        assertEquals(listOf(1, 2, 3), state.value)
        assertTrue(loadThread != null && loadThread != callerThread)
        scope.cancel()
    }

    @Test
    fun lastRefreshWins() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        var version = 0
        val state = QueryState(0, scope) { ++version }

        state.refresh()
        state.awaitLoaded()
        state.refresh()
        withTimeout(5_000) { while (state.value != 2) delay(5) }

        assertEquals(2, state.value)
        scope.cancel()
    }
}
