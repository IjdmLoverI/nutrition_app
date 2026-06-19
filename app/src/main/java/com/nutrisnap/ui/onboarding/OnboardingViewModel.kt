package com.nutrisnap.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.GoalsCalculator
import com.nutrisnap.domain.SettingsRepository
import com.nutrisnap.domain.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {
    fun finish(profile: UserProfile) {
        viewModelScope.launch {
            settings.setProfileAndGoals(profile, GoalsCalculator.goals(profile))
        }
    }
}
