package com.nutrisnap.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.GoalsCalculator
import com.nutrisnap.domain.HealthStore
import com.nutrisnap.domain.SettingsRepository
import com.nutrisnap.domain.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val health: HealthStore,
) : ViewModel() {

    val profile = settings.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val goals = settings.goals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _healthConnected = MutableStateFlow(false)
    val healthConnected = _healthConnected.asStateFlow()

    private val _healthAvailable = MutableStateFlow(true)
    val healthAvailable = _healthAvailable.asStateFlow()

    fun refreshHealth() {
        viewModelScope.launch {
            _healthAvailable.value = health.isAvailable()
            _healthConnected.value = health.isAvailable() && health.hasPermissions()
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            settings.setProfileAndGoals(profile, GoalsCalculator.goals(profile))
        }
    }
}
