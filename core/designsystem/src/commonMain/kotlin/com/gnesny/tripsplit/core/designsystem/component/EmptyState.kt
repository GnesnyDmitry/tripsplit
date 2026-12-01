package com.gnesny.tripsplit.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gnesny.tripsplit.core.designsystem.illustration.SuitcaseIllustration
import com.gnesny.tripsplit.core.designsystem.motion.StaggeredAppear
import com.gnesny.tripsplit.core.designsystem.theme.TripSplitTheme

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    illustration: @Composable () -> Unit,
) {
    StaggeredAppear(index = 0, modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            illustration()
            Spacer(Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview
@Composable
private fun EmptyStatePreview() {
    TripSplitTheme(darkTheme = true) {
        EmptyState(
            title = "No trips yet",
            message = "Create a trip, invite your friends and start logging shared expenses.",
            illustration = { SuitcaseIllustration() },
        )
    }
}
