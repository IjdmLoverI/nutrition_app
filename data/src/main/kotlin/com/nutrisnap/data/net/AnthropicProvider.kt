package com.nutrisnap.data.net

import android.util.Base64
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.AiError
import com.nutrisnap.domain.FoodRecognition
import com.nutrisnap.domain.Macros
import com.nutrisnap.domain.Recipe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.IOException
import javax.inject.Inject

/** Default AIProvider. Swap by binding a different impl in DataBindsModule. */
class AnthropicProvider @Inject constructor(
    private val api: AnthropicApi,
    private val json: Json,
) : AIProvider {

    override suspend fun recognizeFood(imageBytes: ByteArray): FoodRecognition {
        val base64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        val envelope = execute(AnthropicBodies.recognize(base64))
        return parseRecognition(json, firstText(envelope))
    }

    override suspend fun suggestRecipes(ingredients: List<String>): List<Recipe> {
        val envelope = execute(AnthropicBodies.recipes(ingredients))
        return parseRecipes(json, firstText(envelope))
    }

    override suspend fun estimateMacros(items: List<com.nutrisnap.domain.MealItem>): Macros {
        val envelope = execute(AnthropicBodies.estimate(items))
        return parseRecognition(json, firstText(envelope)).macros
    }

    private suspend fun execute(body: JsonObject): MessageEnvelope {
        val response = try {
            api.messages(body)
        } catch (e: IOException) {
            throw AiError.NoNetwork
        }
        if (!response.isSuccessful) {
            throw when (response.code()) {
                401, 403 -> AiError.Unauthorized
                else -> AiError.Server(response.code())
            }
        }
        return response.body() ?: throw AiError.BadResponse
    }

    private fun firstText(env: MessageEnvelope): String =
        env.content.firstOrNull { it.type == "text" }?.text ?: throw AiError.BadResponse

    // Parsing is Android-free and lives in the companion so unit tests can hit it.
    companion object {
        fun parseRecognition(json: Json, text: String): FoodRecognition {
            val dto = try {
                json.decodeFromString<RecognitionDto>(text)
            } catch (e: Exception) {
                throw AiError.BadResponse
            }
            if (dto.name.isBlank()) throw AiError.RecognitionFailed
            return FoodRecognition(
                name = dto.name,
                macros = Macros(dto.calories, dto.protein, dto.fat, dto.carbs, dto.fiber, dto.sugar),
            )
        }

        fun parseRecipes(json: Json, text: String): List<Recipe> {
            val dto = try {
                json.decodeFromString<RecipesDto>(text)
            } catch (e: Exception) {
                throw AiError.BadResponse
            }
            return dto.recipes.map {
                Recipe(
                    title = it.title, ingredients = it.ingredients, steps = it.steps,
                    macros = Macros(it.calories, it.protein, it.fat, it.carbs),
                )
            }
        }
    }
}
