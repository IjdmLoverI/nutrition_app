package com.nutrisnap.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutrisnap.R
import com.nutrisnap.data.health.HealthConnectStore
import com.nutrisnap.domain.ActivityLevel
import com.nutrisnap.domain.Sex
import com.nutrisnap.domain.UserProfile
import com.nutrisnap.ui.components.EnumDropdown
import com.nutrisnap.ui.components.activityLabel
import com.nutrisnap.ui.components.sexLabel

@Composable
fun OnboardingScreen(vm: OnboardingViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var sex by remember { mutableStateOf(Sex.MALE) }
    var age by remember { mutableStateOf(30f) }
    var height by remember { mutableFloatStateOf(175f) }
    var weight by remember { mutableFloatStateOf(70f) }
    var activity by remember { mutableStateOf(ActivityLevel.MODERATE) }

    // Health Connect permission request (no-op result; diary works without it).
    val healthLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { /* granted set — ignored; we re-check on demand */ }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.onboarding_welcome), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.onboarding_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text(stringResource(R.string.onboarding_about_you), style = MaterialTheme.typography.titleMedium)

        EnumDropdown(
            label = stringResource(R.string.sex),
            options = Sex.entries,
            selected = sex,
            optionLabel = { sexLabel(it) },
            onSelect = { sex = it },
        )

        SliderRow(stringResource(R.string.age), age, 13f..100f) { age = it }
        SliderRow("${stringResource(R.string.height)}: ${height.toInt()} cm", height, 120f..220f) { height = it }
        SliderRow("${stringResource(R.string.weight)}: ${weight.toInt()} kg", weight, 35f..200f) { weight = it }

        EnumDropdown(
            label = stringResource(R.string.activity),
            options = ActivityLevel.entries,
            selected = activity,
            optionLabel = { activityLabel(it) },
            onSelect = { activity = it },
        )

        Button(
            onClick = {
                vm.finish(UserProfile(sex, age.toInt(), height.toDouble(), weight.toDouble(), activity))
                if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
                    healthLauncher.launch(HealthConnectStore.PERMISSIONS)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.get_started)) }
    }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Text(if (label.contains(":")) label else "$label: ${value.toInt()}")
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
