package com.gnesny.tripsplit.core.mvi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.flow.Flow

/** Collects one-off effects while the composable is in composition. */
@Composable
fun <Effect : Any> ObserveEffects(effects: Flow<Effect>, onEffect: suspend (Effect) -> Unit) {
    val currentOnEffect by rememberUpdatedState(onEffect)
    LaunchedEffect(effects) {
        effects.collect { currentOnEffect(it) }
    }
}
