package com.gnesny.tripsplit.shared

import androidx.compose.runtime.Composable
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme
import com.gnesny.tripsplit.shared.navigation.TripSplitNavHost

@Composable
fun App() {
    TripSplitTheme {
        TripSplitNavHost()
    }
}
