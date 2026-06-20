package com.nutrisnap.data.net

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// TheMealDB free public API (keyless test key "1" in the base URL).
// Meals are read as raw JsonObjects so we don't declare the 40+ strIngredient/
// strMeasure fields — see MealDbRecipeSuggester.toRecipe.
interface TheMealDbApi {
    @GET("filter.php")
    suspend fun filterByIngredient(@Query("i") ingredient: String): Response<MealListDto>

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: String): Response<MealListDto>
}

@kotlinx.serialization.Serializable
data class MealListDto(val meals: List<JsonObject>? = null)
