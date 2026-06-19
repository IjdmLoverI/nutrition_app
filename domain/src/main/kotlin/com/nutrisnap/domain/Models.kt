package com.nutrisnap.domain

import kotlinx.serialization.Serializable
import java.util.UUID

/** Nutrition for one thing (a meal, a recipe serving, a daily total). */
@Serializable
data class Macros(
    val calories: Int,
    val protein: Double,   // grams
    val fat: Double,
    val carbs: Double,
    val fiber: Double? = null,
    val sugar: Double? = null,
) {
    /** Sum two macro values. Optional fiber/sugar add only when at least one is present. */
    operator fun plus(other: Macros) = Macros(
        calories = calories + other.calories,
        protein = protein + other.protein,
        fat = fat + other.fat,
        carbs = carbs + other.carbs,
        fiber = sumOptional(fiber, other.fiber),
        sugar = sumOptional(sugar, other.sugar),
    )

    companion object {
        val ZERO = Macros(0, 0.0, 0.0, 0.0)

        private fun sumOptional(a: Double?, b: Double?): Double? =
            if (a == null && b == null) null else (a ?: 0.0) + (b ?: 0.0)
    }
}

enum class MealSource { PHOTO, MANUAL, RECIPE }

/** A diary entry. `date` is epoch millis (Room-friendly, no time-zone surprises). */
data class Meal(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val macros: Macros,
    val date: Long = System.currentTimeMillis(),
    val source: MealSource,
)

/** Daily total — used by the diary summary. */
fun Iterable<Meal>.totalMacros(): Macros = fold(Macros.ZERO) { acc, m -> acc + m.macros }

@Serializable
data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val macros: Macros,   // per serving
)

/** What the vision provider returns for a photo, before the user edits it. */
data class FoodRecognition(
    val name: String,
    val macros: Macros,
    val confidence: Double? = null,
)
