package com.nutrisnap.data.net

import android.util.Base64
import com.nutrisnap.data.di.GeminiApiKey
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.AiError
import com.nutrisnap.domain.FoodRecognition
import com.nutrisnap.domain.Recipe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.IOException
import javax.inject.Inject

/**
 * Free-tier AIProvider backed by Google Gemini. Same swap point as Anthropic —
 * bound in DataBindsModule. Reuses the Anthropic JSON parsers (same DTO shape).
 */
class GeminiProvider @Inject constructor(
    private val api: GeminiApi,
    @GeminiApiKey private val apiKey: String,
    private val json: Json,
) : AIProvider {

    override suspend fun recognizeFood(imageBytes: ByteArray): FoodRecognition {
        val base64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
        val text = generate(GeminiBodies.recognize(base64))
        return AnthropicProvider.parseRecognition(json, text)
    }

    override suspend fun suggestRecipes(ingredients: List<String>): List<Recipe> {
        val text = generate(GeminiBodies.recipes(ingredients))
        return AnthropicProvider.parseRecipes(json, text)
    }

    override suspend fun estimateMacros(items: List<com.nutrisnap.domain.MealItem>): com.nutrisnap.domain.Macros {
        val text = generate(GeminiBodies.estimate(items))
        return AnthropicProvider.parseRecognition(json, text).macros
    }

    private suspend fun generate(body: JsonObject): String {
        if (apiKey.isBlank()) throw AiError.Unauthorized
        val response = try {
            api.generate(MODEL, apiKey, body)
        } catch (e: Exception) {
            android.util.Log.e("GeminiProvider", "call failed: ${e.javaClass.name}: ${e.message}", e)
            if (e is IOException) throw AiError.NoNetwork else throw e
        }
        if (!response.isSuccessful) {
            throw when (response.code()) {
                400, 401, 403 -> AiError.Unauthorized
                else -> AiError.Server(response.code())
            }
        }
        val payload = response.body() ?: throw AiError.BadResponse
        return payload.candidates.firstOrNull()
            ?.content?.parts?.firstOrNull { it.text != null }?.text
            ?: throw AiError.BadResponse
    }

    companion object {
        const val MODEL = "gemini-2.5-flash"
    }
}
