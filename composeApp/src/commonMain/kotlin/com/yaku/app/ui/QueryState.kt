package com.yaku.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Stable
class QueryState<T> internal constructor(
    initial: T,
    private val scope: CoroutineScope,
    private val load: () -> T,
) {
    var value by mutableStateOf(initial)
        private set

    var isLoaded by mutableStateOf(false)
        private set

    private var running: Job? = null

    fun refresh() {
        running?.cancel()
        running = scope.launch {
            value = withContext(Dispatchers.IO) { load() }
            isLoaded = true
        }
    }
}

@Composable
fun <T> rememberQuery(initial: T, load: () -> T): QueryState<T> {
    val scope = rememberCoroutineScope()
    val currentLoad by rememberUpdatedState(load)
    val state = remember { QueryState(initial, scope) { currentLoad() } }
    LaunchedEffect(state) { state.refresh() }
    return state
}
