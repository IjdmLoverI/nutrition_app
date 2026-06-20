package com.nutrisnap.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutrisnap.R
import com.nutrisnap.ui.capture.CaptureScreen
import com.nutrisnap.ui.diary.DiaryScreen
import com.nutrisnap.ui.diary.MealFormScreen
import com.nutrisnap.ui.history.HistoryScreen
import com.nutrisnap.ui.onboarding.OnboardingScreen
import com.nutrisnap.ui.recipes.RecipesScreen
import com.nutrisnap.ui.settings.SettingsScreen

@Composable
fun RootScreen(vm: RootViewModel = hiltViewModel()) {
    val onboarded by vm.hasOnboarded.collectAsState()
    when (onboarded) {
        null -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        false -> OnboardingScreen()
        true -> MainScaffold()
    }
}

private enum class Dest(val route: String, val labelRes: Int, val icon: ImageVector) {
    Diary("diary", R.string.tab_diary, Icons.Filled.Book),
    Capture("capture", R.string.tab_capture, Icons.Filled.PhotoCamera),
    History("history", R.string.tab_history, Icons.Filled.BarChart),
    Recipes("recipes", R.string.tab_recipes, Icons.Filled.Restaurant),
    Settings("settings", R.string.tab_settings, Icons.Filled.Settings),
}

@Composable
private fun MainScaffold() {
    val nav = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStack by nav.currentBackStackEntryAsState()
                val current = backStack?.destination?.route
                Dest.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = current == dest.route,
                        onClick = {
                            nav.navigate(dest.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = null) },
                        label = { Text(stringResource(dest.labelRes)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = Dest.Diary.route, modifier = Modifier.padding(padding)) {
            composable(Dest.Diary.route) { DiaryScreen(onAddMeal = { nav.navigate("mealform") }) }
            composable(Dest.Capture.route) { CaptureScreen() }
            composable(Dest.History.route) { HistoryScreen() }
            composable(Dest.Recipes.route) { RecipesScreen() }
            composable(Dest.Settings.route) { SettingsScreen() }
            composable("mealform") { MealFormScreen(onDone = { nav.popBackStack() }) }
        }
    }
}
