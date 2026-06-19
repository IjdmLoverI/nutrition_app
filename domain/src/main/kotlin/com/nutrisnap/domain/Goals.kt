package com.nutrisnap.domain

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class Sex { MALE, FEMALE }

@Serializable
enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHT(1.375),
    MODERATE(1.55),
    ACTIVE(1.725),
    VERY_ACTIVE(1.9),
}

@Serializable
data class UserProfile(
    val sex: Sex,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val activity: ActivityLevel,
)

@Serializable
data class Goals(
    val calories: Int,
    val protein: Double,   // grams
    val fat: Double,
    val carbs: Double,
)

/** Pure goal math — Mifflin-St Jeor BMR → TDEE → macro split. No platform deps. */
object GoalsCalculator {
    fun goals(
        p: UserProfile,
        proteinPct: Double = 0.30,
        fatPct: Double = 0.30,
        carbsPct: Double = 0.40,
    ): Goals {
        val sexOffset = if (p.sex == Sex.MALE) 5.0 else -161.0
        val bmr = 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age + sexOffset
        val tdee = bmr * p.activity.multiplier
        return Goals(
            calories = tdee.roundToInt(),
            protein = (tdee * proteinPct / 4).roundToInt().toDouble(),   // 4 kcal/g
            fat = (tdee * fatPct / 9).roundToInt().toDouble(),           // 9 kcal/g
            carbs = (tdee * carbsPct / 4).roundToInt().toDouble(),       // 4 kcal/g
        )
    }
}
