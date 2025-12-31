package com.example.venueview.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.venueview.data.model.Event
import com.example.venueview.data.model.Category
import com.example.venueview.ui.util.groupEventsByCategory

@Composable
fun GenreBarChart(
    events: List<Event>,
    categories: Map<String, Category>,
    modifier: Modifier = Modifier
) {
    // Group events by categoryId and count them
    val grouped: List<Pair<String, Int>> = groupEventsByCategory(events).toList()
    val maxCount = grouped.maxOfOrNull { it.second } ?: 1

    if (grouped.isEmpty()) {
        Text(
            text = "No events to display",
            style = MaterialTheme.typography.bodyMedium,
            modifier = modifier.padding(16.dp)
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(horizontal = 12.dp)
        ) {
            val barWidth = size.width / grouped.size
            grouped.forEachIndexed { index, (_, count) ->
                val barHeight = (count.toFloat() / maxCount) * size.height
                val color = barColor(index)

                drawRect(
                    color = color,
                    topLeft = Offset(
                        x = index * barWidth + barWidth * 0.15f,
                        y = size.height - barHeight
                    ),
                    size = Size(barWidth * 0.7f, barHeight)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Labels row aligned under bars
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            grouped.forEach { (categoryId, count) ->
                val label = categories[categoryId]?.shortName
                    ?: categories[categoryId]?.name
                    ?: "?"
                Text(
                    text = "$label\n$count",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Deterministic color generator for bars.
 * Cycles through hues for variety.
 */
private fun barColor(index: Int): Color {
    return Color.hsv(
        hue = (index * 60f) % 360f,
        saturation = 0.7f,
        value = 0.9f
    )
}
