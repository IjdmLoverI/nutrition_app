package com.nutrisnap.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nutrisnap.R
import com.nutrisnap.domain.Goals
import com.nutrisnap.domain.Macros

/** Calorie ring + three macro bars. Reused by Diary and recipe detail. */
@Composable
fun MacroSummary(total: Macros, goals: Goals?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CalorieRing(total.calories, goals?.calories)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MacroBar("P", total.protein, goals?.protein, Modifier.weight(1f))
            MacroBar("F", total.fat, goals?.fat, Modifier.weight(1f))
            MacroBar("C", total.carbs, goals?.carbs, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CalorieRing(consumed: Int, goal: Int?) {
    val fraction = if (goal != null && goal > 0) (consumed.toFloat() / goal).coerceAtMost(1f) else 0f
    val ring = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(140.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            drawArc(track, 0f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(ring, -90f, 360f * fraction, false, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$consumed", style = MaterialTheme.typography.headlineSmall)
            if (goal != null) {
                Text("/ $goal", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(stringResource(R.string.diary_calories),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MacroBar(title: String, grams: Double, goal: Double?, modifier: Modifier = Modifier) {
    val fraction = if (goal != null && goal > 0) (grams / goal).toFloat().coerceAtMost(1f) else 0f
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.labelMedium)
        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
        Text("${grams.toInt()}g", style = MaterialTheme.typography.labelSmall)
    }
}
