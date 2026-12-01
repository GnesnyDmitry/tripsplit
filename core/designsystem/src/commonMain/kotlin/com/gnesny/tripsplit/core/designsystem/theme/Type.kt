package com.gnesny.tripsplit.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.gnesny.tripsplit.core.designsystem.resources.Res
import com.gnesny.tripsplit.core.designsystem.resources.jakarta_bold
import com.gnesny.tripsplit.core.designsystem.resources.jakarta_extrabold
import com.gnesny.tripsplit.core.designsystem.resources.jakarta_medium
import com.gnesny.tripsplit.core.designsystem.resources.jakarta_regular
import com.gnesny.tripsplit.core.designsystem.resources.jakarta_semibold
import org.jetbrains.compose.resources.Font

@Composable
private fun jakartaSans() = FontFamily(
    Font(Res.font.jakarta_regular, FontWeight.Normal),
    Font(Res.font.jakarta_medium, FontWeight.Medium),
    Font(Res.font.jakarta_semibold, FontWeight.SemiBold),
    Font(Res.font.jakarta_bold, FontWeight.Bold),
    Font(Res.font.jakarta_extrabold, FontWeight.ExtraBold),
)

/** Tabular figures keep amounts from jittering while they animate and align in columns. */
fun TextStyle.withTabularFigures(): TextStyle = copy(fontFeatureSettings = "tnum")

@Composable
internal fun tripSplitTypography(): Typography {
    val family = jakartaSans()
    val base = Typography()
    fun TextStyle.with(weight: FontWeight, letterSpacing: Float? = null) = copy(
        fontFamily = family,
        fontWeight = weight,
        letterSpacing = letterSpacing?.sp ?: this.letterSpacing,
    )
    return Typography(
        displayLarge = base.displayLarge.with(FontWeight.ExtraBold, letterSpacing = -1f),
        displayMedium = base.displayMedium.with(FontWeight.ExtraBold, letterSpacing = -1f),
        displaySmall = base.displaySmall.with(FontWeight.ExtraBold, letterSpacing = -0.75f),
        headlineLarge = base.headlineLarge.with(FontWeight.ExtraBold, letterSpacing = -0.5f),
        headlineMedium = base.headlineMedium.with(FontWeight.ExtraBold, letterSpacing = -0.5f),
        headlineSmall = base.headlineSmall.with(FontWeight.Bold, letterSpacing = -0.25f),
        titleLarge = base.titleLarge.with(FontWeight.Bold),
        titleMedium = base.titleMedium.with(FontWeight.SemiBold),
        titleSmall = base.titleSmall.with(FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.with(FontWeight.Normal),
        bodyMedium = base.bodyMedium.with(FontWeight.Normal),
        bodySmall = base.bodySmall.with(FontWeight.Normal),
        labelLarge = base.labelLarge.with(FontWeight.SemiBold),
        // Used upper-cased as an overline above sections, hence the open tracking.
        labelMedium = base.labelMedium.with(FontWeight.Bold, letterSpacing = 1.2f),
        labelSmall = base.labelSmall.with(FontWeight.Medium),
    )
}
