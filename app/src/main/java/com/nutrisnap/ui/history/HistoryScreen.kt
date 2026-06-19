package com.nutrisnap.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(vm: HistoryViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.load() }
    val days by vm.days.collectAsState()
    val goal by vm.goal.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_history)) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            item {
                Text(stringResource(R.string.last_7_days), style = MaterialTheme.typography.titleMedium)
                BarChart(days = days, goal = goal, modifier = Modifier.fillMaxWidth().height(200.dp).padding(vertical = 12.dp))
            }
            items(days.reversed()) { day ->
                val label = remember(day.date) {
                    Instant.ofEpochMilli(day.date).atZone(ZoneId.systemDefault()).toLocalDate()
                        .format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(label, Modifier.weight(1f))
                    Text("${day.calories} kcal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun BarChart(days: List<HistoryViewModel.DayTotal>, goal: Int?, modifier: Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val goalColor = MaterialTheme.colorScheme.onSurfaceVariant
    val maxValue = max(days.maxOfOrNull { it.calories } ?: 0, goal ?: 0).coerceAtLeast(1)

    Canvas(modifier) {
        if (days.isEmpty()) return@Canvas
        val gap = size.width * 0.02f
        val barWidth = (size.width - gap * (days.size - 1)) / days.size
        days.forEachIndexed { i, day ->
            val barHeight = size.height * (day.calories.toFloat() / maxValue)
            val x = i * (barWidth + gap)
            drawRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(x, size.height - barHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
            )
        }
        if (goal != null && goal > 0) {
            val y = size.height * (1f - goal.toFloat() / maxValue)
            drawLine(
                color = goalColor,
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(size.width, y),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            )
        }
    }
}
