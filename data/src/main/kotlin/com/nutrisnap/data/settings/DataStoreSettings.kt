package com.nutrisnap.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutrisnap.domain.Goals
import com.nutrisnap.domain.SettingsRepository
import com.nutrisnap.domain.UserProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Profile + goals stored as JSON in DataStore (the UserDefaults analog). */
class DataStoreSettings @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
) : SettingsRepository {

    override val profile: Flow<UserProfile?> = context.dataStore.data.map { prefs ->
        prefs[PROFILE]?.let { runCatching { json.decodeFromString<UserProfile>(it) }.getOrNull() }
    }

    override val goals: Flow<Goals?> = context.dataStore.data.map { prefs ->
        prefs[GOALS]?.let { runCatching { json.decodeFromString<Goals>(it) }.getOrNull() }
    }

    override suspend fun setProfileAndGoals(profile: UserProfile, goals: Goals) {
        context.dataStore.edit {
            it[PROFILE] = json.encodeToString(profile)
            it[GOALS] = json.encodeToString(goals)
        }
    }

    private companion object {
        val PROFILE = stringPreferencesKey("profile")
        val GOALS = stringPreferencesKey("goals")
    }
}
