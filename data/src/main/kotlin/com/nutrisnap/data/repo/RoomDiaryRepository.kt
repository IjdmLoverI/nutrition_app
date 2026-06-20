package com.nutrisnap.data.repo

import com.nutrisnap.data.db.MealEntity
import com.nutrisnap.data.db.NutritionDao
import com.nutrisnap.data.db.RecipeEntity
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.Macros
import com.nutrisnap.domain.Meal
import com.nutrisnap.domain.MealSource
import com.nutrisnap.domain.Recipe
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

class RoomDiaryRepository @Inject constructor(
    private val dao: NutritionDao,
) : DiaryRepository {

    override suspend fun mealsOn(dayEpochMillis: Long): List<Meal> {
        val zone = ZoneId.systemDefault()
        val day = Instant.ofEpochMilli(dayEpochMillis).atZone(zone).toLocalDate()
        val start = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return dao.mealsBetween(start, end).map { it.toDomain() }
    }

    override suspend fun add(meal: Meal) = dao.insertMeal(meal.toEntity())
    override suspend fun delete(mealId: String) = dao.deleteMeal(mealId)

    override suspend fun favorites(): List<Recipe> = dao.favorites().map { it.toDomain() }
    override suspend fun saveFavorite(recipe: Recipe) = dao.insertFavorite(recipe.toEntity())
    override suspend fun removeFavorite(recipeId: String) = dao.deleteFavorite(recipeId)
}

// --- mapping (the only place Room entities meet Domain types) ---

private fun MealEntity.toDomain() = Meal(
    id = id, name = name,
    macros = Macros(calories, protein, fat, carbs, fiber, sugar),
    date = date, source = runCatching { MealSource.valueOf(source) }.getOrDefault(MealSource.MANUAL),
)

private fun Meal.toEntity() = MealEntity(
    id = id, name = name,
    calories = macros.calories, protein = macros.protein, fat = macros.fat,
    carbs = macros.carbs, fiber = macros.fiber, sugar = macros.sugar,
    date = date, source = source.name,
)

private fun RecipeEntity.toDomain() = Recipe(
    id = id, title = title, ingredients = ingredients, steps = steps,
    macros = Macros(calories, protein, fat, carbs), imageUrl = imageUrl, videoUrl = videoUrl,
)

private fun Recipe.toEntity() = RecipeEntity(
    id = id, title = title, ingredients = ingredients, steps = steps,
    calories = macros.calories, protein = macros.protein, fat = macros.fat, carbs = macros.carbs,
    imageUrl = imageUrl, videoUrl = videoUrl,
)
