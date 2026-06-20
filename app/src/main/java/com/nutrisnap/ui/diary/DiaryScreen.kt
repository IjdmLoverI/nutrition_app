package com.nutrisnap.ui.diary

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.R
import com.nutrisnap.domain.Meal
import com.nutrisnap.domain.totalMacros
import com.nutrisnap.ui.components.MacroSummary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(onAddMeal: () -> Unit, vm: DiaryViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.reload() }   // refresh when returning to the tab

    val meals by vm.meals.collectAsState()
    val goals by vm.goals.collectAsState()
    val day by vm.day.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.diary_title)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddMeal,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_meal)) },
            )
        },
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            item {
                MacroSummary(total = meals.totalMacros(), goals = goals)
                DayNav(day = day, isToday = vm.isToday(),
                    onPrev = { vm.shiftDay(-1) }, onNext = { vm.shiftDay(1) })
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
            }

            if (meals.isEmpty()) {
                item {
                    Text(stringResource(R.string.diary_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(meals, key = { it.id }) { meal ->
                    MealRow(meal = meal, onDelete = { vm.delete(meal) })
                }
            }
        }
    }
}

@Composable
private fun DayNav(day: Long, isToday: Boolean, onPrev: () -> Unit, onNext: () -> Unit) {
    val label = remember(day) {
        Instant.ofEpochMilli(day).atZone(ZoneId.systemDefault()).toLocalDate()
            .format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onPrev) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null) }
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        IconButton(onNext, enabled = !isToday) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) }
    }
}

@Composable
private fun MealRow(meal: Meal, onDelete: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(meal.name)
            Text("P ${meal.macros.protein.toInt()}  F ${meal.macros.fat.toInt()}  C ${meal.macros.carbs.toInt()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("${meal.macros.calories}", style = MaterialTheme.typography.bodyMedium)
        IconButton(onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.common_cancel)) }
    }
}
