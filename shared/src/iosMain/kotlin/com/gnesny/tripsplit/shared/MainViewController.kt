package com.gnesny.tripsplit.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.gnesny.tripsplit.shared.di.initKoin
import platform.UIKit.UIViewController

@Suppress("FunctionName", "unused") // Called from Swift.
fun MainViewController(): UIViewController = ComposeUIViewController(configure = { initKoin() }) { App() }
