package com.gnesny.tripsplit.core.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Unidirectional data flow: the UI sends [Intent]s, observes a single immutable [State]
 * and consumes one-off [Effect]s (navigation, snackbars) exactly once.
 */
abstract class MviViewModel<State : Any, Intent : Any, Effect : Any>(initialState: State) : ViewModel() {

    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<State> = mutableState.asStateFlow()

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effects: Flow<Effect> = effectChannel.receiveAsFlow()

    protected val currentState: State get() = mutableState.value

    abstract fun onIntent(intent: Intent)

    protected fun setState(reduce: State.() -> State) {
        mutableState.update(reduce)
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }
}
