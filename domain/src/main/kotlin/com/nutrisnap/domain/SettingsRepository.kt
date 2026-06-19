package com.nutrisnap.domain

import kotlinx.coroutines.flow.Flow

/** Profile + goals (the iOS `UserSettings` analog). DataStore impl in :data. */
interface SettingsRepository {
    val profile: Flow<UserProfile?>
    val goals: Flow<Goals?>
    suspend fun setProfileAndGoals(profile: UserProfile, goals: Goals)
}
