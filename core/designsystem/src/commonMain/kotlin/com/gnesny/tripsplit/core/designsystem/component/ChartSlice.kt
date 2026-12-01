package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** One segment of a [DonutChart]; [value] is relative to the sum of all slices. */
@Immutable
data class ChartSlice(val value: Float, val color: Color)
