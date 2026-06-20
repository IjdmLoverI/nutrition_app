package com.nutrisnap.domain

/**
 * The single swap point for AI. Default impl = AnthropicProvider (in :data).
 * Conform a new type + change one Hilt binding to swap providers.
 */
interface AIProvider {
    suspend fun recognizeFood(imageBytes: ByteArray): FoodRecognition
    suspend fun suggestRecipes(ingredients: List<String>): List<Recipe>

    /** Estimate total nutrition for hand-entered products + gram weights. */
    suspend fun estimateMacros(items: List<MealItem>): Macros
}

/** How many recipes one "page" of suggestions returns. */
const val RECIPE_PAGE_SIZE = 5

/** Suggests recipes (with photo + cooking video). Impl in :data uses TheMealDB. */
interface RecipeSuggester {
    suspend fun suggest(
        ingredients: List<String>,
        offset: Int = 0,
        limit: Int = RECIPE_PAGE_SIZE,
    ): List<Recipe>
}

/** Local persistence of the diary + favorite recipes (Room impl in :data). */
interface DiaryRepository {
    suspend fun mealsOn(dayEpochMillis: Long): List<Meal>
    suspend fun add(meal: Meal)
    suspend fun delete(mealId: String)

    suspend fun favorites(): List<Recipe>
    suspend fun saveFavorite(recipe: Recipe)
    suspend fun removeFavorite(recipeId: String)
}

/** Health Connect = single source of truth for nutrition (phone ↔ Wear later). */
interface HealthStore {
    suspend fun isAvailable(): Boolean
    suspend fun hasPermissions(): Boolean
    suspend fun save(meal: Meal)
}

/**
 * Errors surfaced to the UI. The app maps each case to a localized string
 * (keeps localization in the app; Domain stays pure).
 */
sealed class AiError : Exception() {
    data object NoNetwork : AiError()
    data object Unauthorized : AiError()        // missing / bad API key
    data object RecognitionFailed : AiError()   // model couldn't identify food
    data object BadResponse : AiError()         // couldn't decode provider output
    data class Server(val status: Int) : AiError()
}
