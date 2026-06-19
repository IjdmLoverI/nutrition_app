package com.nutrisnap.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.BuildConfig
import com.nutrisnap.R
import com.nutrisnap.data.health.HealthConnectStore
import com.nutrisnap.domain.ActivityLevel
import com.nutrisnap.domain.Sex
import com.nutrisnap.domain.UserProfile
import com.nutrisnap.ui.components.EnumDropdown
import com.nutrisnap.ui.components.activityLabel
import com.nutrisnap.ui.components.sexLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    LaunchedEffect(Unit) { vm.refreshHealth() }
    val context = LocalContext.current

    val goals by vm.goals.collectAsState()
    val profile by vm.profile.collectAsState()
    val healthConnected by vm.healthConnected.collectAsState()
    val healthAvailable by vm.healthAvailable.collectAsState()
    var editing by remember { mutableStateOf(false) }

    val healthLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { vm.refreshHealth() }

    val editProfile = profile
    if (editing && editProfile != null) {
        EditProfile(
            profile = editProfile,
            onSave = { vm.saveProfile(it); editing = false },
            onBack = { editing = false },
        )
        return
    }

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_settings)) }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            goals?.let { g ->
                Text(stringResource(R.string.daily_goals), style = MaterialTheme.typography.titleMedium)
                LabelRow(stringResource(R.string.diary_calories), "${g.calories} kcal")
                LabelRow(stringResource(R.string.protein), "${g.protein.toInt()} g")
                LabelRow(stringResource(R.string.fat), "${g.fat.toInt()} g")
                LabelRow(stringResource(R.string.carbs), "${g.carbs.toInt()} g")
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
            }

            if (profile != null) {
                Button(onClick = { editing = true }) { Text(stringResource(R.string.edit_profile_goals)) }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.ai_provider), style = MaterialTheme.typography.titleMedium)
            LabelRow(stringResource(R.string.provider), "Anthropic Claude")
            LabelRow(stringResource(R.string.api_key),
                stringResource(if (BuildConfig.ANTHROPIC_API_KEY.isBlank()) R.string.missing else R.string.configured))

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text("Health Connect", style = MaterialTheme.typography.titleMedium)
            if (!healthAvailable) {
                Text(stringResource(R.string.health_connect_unavailable),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (healthConnected) {
                LabelRow(stringResource(R.string.configured), "✓")
            } else {
                Button(onClick = {
                    if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
                        healthLauncher.launch(HealthConnectStore.PERMISSIONS)
                    }
                }) { Text(stringResource(R.string.health_rationale)) }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.about), style = MaterialTheme.typography.titleMedium)
            LabelRow(stringResource(R.string.version), BuildConfig.VERSION_NAME)
            Text(stringResource(R.string.about_blurb),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LabelRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Edit profile → recompute goals (goals are never stored independently). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfile(profile: UserProfile, onSave: (UserProfile) -> Unit, onBack: () -> Unit) {
    var sex by remember { mutableStateOf(profile.sex) }
    var age by remember { mutableFloatStateOf(profile.age.toFloat()) }
    var height by remember { mutableFloatStateOf(profile.heightCm.toFloat()) }
    var weight by remember { mutableFloatStateOf(profile.weightKg.toFloat()) }
    var activity by remember { mutableStateOf(profile.activity) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(stringResource(R.string.edit_profile)) },
            navigationIcon = {
                androidx.compose.material3.IconButton(onBack) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, null)
                }
            },
        )
    }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EnumDropdown(stringResource(R.string.sex), Sex.entries, sex, { sexLabel(it) }) { sex = it }
            Column {
                Text("${stringResource(R.string.age)}: ${age.toInt()}")
                Slider(age, { age = it }, valueRange = 13f..100f)
            }
            Column {
                Text("${stringResource(R.string.height)}: ${height.toInt()} cm")
                Slider(height, { height = it }, valueRange = 120f..220f)
            }
            Column {
                Text("${stringResource(R.string.weight)}: ${weight.toInt()} kg")
                Slider(weight, { weight = it }, valueRange = 35f..200f)
            }
            EnumDropdown(stringResource(R.string.activity), ActivityLevel.entries, activity, { activityLabel(it) }) { activity = it }
            Button(
                onClick = { onSave(UserProfile(sex, age.toInt(), height.toDouble(), weight.toDouble(), activity)) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.common_save)) }
        }
    }
}
