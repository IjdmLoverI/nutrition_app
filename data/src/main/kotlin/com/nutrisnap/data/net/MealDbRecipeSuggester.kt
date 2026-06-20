package com.nutrisnap.data.net

import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.Macros
import com.nutrisnap.domain.Recipe
import com.nutrisnap.domain.RecipeSuggester
import com.nutrisnap.domain.youtubeSearchUrl
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

/**
 * Recipes with a real result photo + cooking video from TheMealDB.
 * Macros are left ZERO (the UI hides them). If TheMealDB has nothing for the
 * ingredient, falls back to AI-generated recipes + a YouTube search link.
 */
class MealDbRecipeSuggester @Inject constructor(
    private val api: TheMealDbApi,
    private val ai: AIProvider,
) : RecipeSuggester {

    override suspend fun suggest(ingredients: List<String>, offset: Int, limit: Int): List<Recipe> {
        val main = ingredients.firstOrNull()?.trim().orEmpty()
        val meals = if (main.isBlank()) emptyList()
        // ponytail: refetches the full ID list per page; cache in the VM if latency matters.
        else runCatching { api.filterByIngredient(main).body()?.meals }.getOrNull().orEmpty()
        if (meals.isEmpty()) return fallback(ingredients, offset)

        // ponytail: ≤limit sequential lookups per page; parallelize if latency ever matters.
        val recipes = meals.drop(offset).take(limit).mapNotNull { meal ->
            val id = meal.str("idMeal") ?: return@mapNotNull null
            runCatching { api.lookup(id).body()?.meals?.firstOrNull() }.getOrNull()?.toRecipe()
        }
        // First page with nothing usable → AI fallback; later pages just end.
        return recipes.ifEmpty { if (offset == 0) fallback(ingredients, offset) else emptyList() }
    }

    // The AI fallback returns a single batch and can't paginate → empty past page 0.
    private suspend fun fallback(ingredients: List<String>, offset: Int): List<Recipe> =
        if (offset > 0) emptyList()
        else ai.suggestRecipes(ingredients).map { it.copy(videoUrl = youtubeSearchUrl(it.title)) }
}

private fun JsonObject.str(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

private fun JsonObject.toRecipe(): Recipe {
    val ingredients = (1..20).mapNotNull { i ->
        val ing = str("strIngredient$i") ?: return@mapNotNull null
        listOf(str("strMeasure$i").orEmpty(), ing).joinToString(" ").trim()
    }
    val instructions = str("strInstructions").orEmpty()
    val steps = instructions.split("\r\n", "\n").map { it.trim() }.filter { it.isNotEmpty() }
        .ifEmpty { listOf(instructions).filter { it.isNotEmpty() } }
    return Recipe(
        title = str("strMeal") ?: "Recipe",
        ingredients = ingredients,
        steps = steps,
        macros = Macros.ZERO,
        imageUrl = str("strMealThumb"),
        videoUrl = str("strYoutube"),
    )
}
