package com.nutrisnap.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import com.nutrisnap.domain.HealthStore
import com.nutrisnap.domain.Meal
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * Writes meals to Health Connect (the HealthKit analog). Health Connect is the
 * single source of truth, so a future Wear module can read the same data.
 *
 * ponytail: Health Connect's API is still in alpha and churns between versions.
 * If `NutritionRecord(...)` or `Metadata` fails to compile on first build, the
 * fix is almost always a metadata/param rename — see the Health Connect release
 * notes for the version pinned in libs.versions.toml.
 */
class HealthConnectStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : HealthStore {

    private val available: Boolean
        get() = HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE

    private val client by lazy { HealthConnectClient.getOrCreate(context) }

    override suspend fun isAvailable(): Boolean = available

    override suspend fun hasPermissions(): Boolean {
        if (!available) return false
        return client.permissionController.getGrantedPermissions().containsAll(PERMISSIONS)
    }

    override suspend fun save(meal: Meal) {
        if (!available || !hasPermissions()) return   // best-effort; diary is local source of truth
        val time = Instant.ofEpochMilli(meal.date)
        val offset = ZoneId.systemDefault().rules.getOffset(time)
        val m = meal.macros
        val record = NutritionRecord(
            startTime = time, startZoneOffset = offset,
            endTime = time, endZoneOffset = offset,
            energy = Energy.kilocalories(m.calories.toDouble()),
            protein = Mass.grams(m.protein),
            totalFat = Mass.grams(m.fat),
            totalCarbohydrate = Mass.grams(m.carbs),
            dietaryFiber = m.fiber?.let { Mass.grams(it) },
            sugar = m.sugar?.let { Mass.grams(it) },
            name = meal.name,
        )
        client.insertRecords(listOf(record))
    }

    companion object {
        val PERMISSIONS = setOf(
            HealthPermission.getWritePermission(NutritionRecord::class),
            HealthPermission.getReadPermission(NutritionRecord::class),
        )
    }
}
