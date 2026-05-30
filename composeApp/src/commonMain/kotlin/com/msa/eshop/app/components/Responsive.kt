package com.msa.eshop.app.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object UiSpacing {
    val page = 16.dp
    val section = 14.dp
    val item = 10.dp
    val compactPage = 12.dp
}

object UiShapeSize {
    val card = 28.dp
    val field = 20.dp
    val button = 18.dp
}

enum class WindowSizeClass { Compact, Medium, Expanded }

@Composable
fun WindowSizeClassProvider(content: @Composable (WindowSizeClass) -> Unit) {
    BoxWithConstraints {
        val size = when {
            maxWidth < 600.dp -> WindowSizeClass.Compact
            maxWidth < 920.dp -> WindowSizeClass.Medium
            else -> WindowSizeClass.Expanded
        }
        content(size)
    }
}

@Composable
fun AdaptivePage(
    modifier: Modifier = Modifier,
    verticalSpacing: Dp = UiSpacing.section,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.(WindowSizeClass) -> Unit
) {
    BoxWithConstraints(modifier) {
        val size = when {
            maxWidth < 600.dp -> WindowSizeClass.Compact
            maxWidth < 920.dp -> WindowSizeClass.Medium
            else -> WindowSizeClass.Expanded
        }
        val pagePadding = if (size == WindowSizeClass.Compact) UiSpacing.compactPage else UiSpacing.page
        Column(
            Modifier.fillMaxWidth().padding(pagePadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
        ) { content(size) }
    }
}

@Composable
fun AdaptiveTwoPane(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = UiSpacing.section,
    firstWeight: Float = 1f,
    secondWeight: Float = 1f
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 820.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                first()
                second()
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                androidx.compose.foundation.layout.Box(Modifier.weight(firstWeight)) { first() }
                androidx.compose.foundation.layout.Box(Modifier.weight(secondWeight)) { second() }
            }
        }
    }
}

@Composable
fun WeightedMetricCard(
    title: String,
    value: String,
    helper: String? = null,
    modifier: Modifier = Modifier,
    footer: (@Composable RowScope.() -> Unit)? = null
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            helper?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (footer != null) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = footer)
        }
    }
}

fun screenPaddingFor(size: WindowSizeClass): PaddingValues = PaddingValues(
    horizontal = if (size == WindowSizeClass.Compact) 12.dp else 20.dp,
    vertical = if (size == WindowSizeClass.Compact) 12.dp else 18.dp
)
