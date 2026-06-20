package com.nutrisnap.data.net

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Builds Gemini generateContent request bodies. Uses responseMimeType=application/json
 * plus an explicit-shape prompt (simpler and robust vs. Gemini's responseSchema format);
 * the returned JSON decodes into the same RecognitionDto / RecipesDto as the Anthropic path.
 */
internal object GeminiBodies {

    fun recognize(imageBase64: String): JsonObject = buildJsonObject {
        putJsonObject("systemInstruction") {
            putJsonArray("parts") {
                addJsonObject {
                    put("text",
                        "You are a nutrition estimator. Look at the food photo and estimate the " +
                        "dish name and nutrition for the portion shown. Return ONLY a JSON object " +
                        "with keys: name (string), calories (integer kcal), protein, fat, carbs " +
                        "(grams as numbers), and optionally fiber, sugar (grams). If you cannot " +
                        "identify any food, set name to an empty string.")
                }
            }
        }
        putJsonArray("contents") {
            addJsonObject {
                putJsonArray("parts") {
                    addJsonObject {
                        putJsonObject("inlineData") {
                            put("mimeType", "image/jpeg")
                            put("data", imageBase64)
                        }
                    }
                    addJsonObject { put("text", "Identify this meal and estimate its nutrition.") }
                }
            }
        }
        putJsonObject("generationConfig") { put("responseMimeType", "application/json") }
    }

    fun estimate(items: List<com.nutrisnap.domain.MealItem>): JsonObject = buildJsonObject {
        putJsonObject("systemInstruction") {
            putJsonArray("parts") {
                addJsonObject {
                    put("text",
                        "You are a nutrition estimator. Estimate the TOTAL nutrition for the " +
                        "listed foods at the given gram weights. Return ONLY a JSON object with " +
                        "keys: name (a short summary label, never empty), calories (integer kcal), " +
                        "protein, fat, carbs (grams as numbers), and optionally fiber, sugar (grams).")
                }
            }
        }
        putJsonArray("contents") {
            addJsonObject {
                putJsonArray("parts") {
                    addJsonObject {
                        put("text", "Estimate total nutrition for: " +
                            items.joinToString(", ") { "${it.grams} g ${it.name}" } + ".")
                    }
                }
            }
        }
        putJsonObject("generationConfig") { put("responseMimeType", "application/json") }
    }

    fun recipes(ingredients: List<String>): JsonObject = buildJsonObject {
        putJsonObject("systemInstruction") {
            putJsonArray("parts") {
                addJsonObject {
                    put("text",
                        "You are a healthy-recipe assistant. Given the user's ingredients, suggest " +
                        "3 healthy recipes. Return ONLY JSON of the form " +
                        "{\"recipes\":[{\"title\":string,\"ingredients\":[string],\"steps\":[string]," +
                        "\"calories\":integer,\"protein\":number,\"fat\":number,\"carbs\":number}]} " +
                        "with per-serving nutrition (kcal, grams).")
                }
            }
        }
        putJsonArray("contents") {
            addJsonObject {
                putJsonArray("parts") {
                    addJsonObject { put("text", "Ingredients I have: ${ingredients.joinToString(", ")}.") }
                }
            }
        }
        putJsonObject("generationConfig") { put("responseMimeType", "application/json") }
    }
}
