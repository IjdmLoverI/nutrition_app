package com.nutrisnap.data.net

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** Builds the Messages API request bodies. Mirrors the iOS AnthropicProvider. */
internal object AnthropicBodies {
    // ponytail: Opus is the most capable; switch to claude-sonnet-4-6 / -haiku-4-5
    // here if cost matters more than accuracy.
    private const val MODEL = "claude-opus-4-8"

    fun recognize(imageBase64: String): JsonObject = buildJsonObject {
        put("model", MODEL)
        put("max_tokens", 1024)
        put("system",
            "You are a nutrition estimator. Look at the food photo and estimate the dish " +
            "name and its nutrition for the portion shown. Grams for macros, kcal for " +
            "calories. If you can't identify food, set name to an empty string.")
        putJsonArray("messages") {
            addJsonObject {
                put("role", "user")
                putJsonArray("content") {
                    addJsonObject {
                        put("type", "image")
                        putJsonObject("source") {
                            put("type", "base64")
                            put("media_type", "image/jpeg")
                            put("data", imageBase64)
                        }
                    }
                    addJsonObject {
                        put("type", "text")
                        put("text", "Identify this meal and estimate its nutrition.")
                    }
                }
            }
        }
        putJsonObject("output_config") {
            putJsonObject("format") {
                put("type", "json_schema")
                put("schema", recognitionSchema)
            }
        }
    }

    fun estimate(items: List<com.nutrisnap.domain.MealItem>): JsonObject = buildJsonObject {
        put("model", MODEL)
        put("max_tokens", 1024)
        put("system",
            "You are a nutrition estimator. Estimate the TOTAL nutrition for the listed " +
            "foods at the given gram weights. Grams for macros, kcal for calories. " +
            "Set name to a short summary label for the meal (never empty).")
        putJsonArray("messages") {
            addJsonObject {
                put("role", "user")
                put("content", "Estimate total nutrition for: " +
                    items.joinToString(", ") { "${it.grams} g ${it.name}" } + ".")
            }
        }
        putJsonObject("output_config") {
            putJsonObject("format") {
                put("type", "json_schema")
                put("schema", recognitionSchema)
            }
        }
    }

    fun recipes(ingredients: List<String>): JsonObject = buildJsonObject {
        put("model", MODEL)
        put("max_tokens", 2048)
        put("system",
            "You are a healthy-recipe assistant. Given ingredients the user has, suggest 3 " +
            "healthy recipes. Give per-serving nutrition (kcal, grams).")
        putJsonArray("messages") {
            addJsonObject {
                put("role", "user")
                put("content", "Ingredients I have: ${ingredients.joinToString(", ")}.")
            }
        }
        putJsonObject("output_config") {
            putJsonObject("format") {
                put("type", "json_schema")
                put("schema", recipesSchema)
            }
        }
    }

    private val recognitionSchema = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("name") { put("type", "string") }
            putJsonObject("calories") { put("type", "integer") }
            putJsonObject("protein") { put("type", "number") }
            putJsonObject("fat") { put("type", "number") }
            putJsonObject("carbs") { put("type", "number") }
            putJsonObject("fiber") { put("type", "number") }
            putJsonObject("sugar") { put("type", "number") }
        }
        putJsonArray("required") { add("name"); add("calories"); add("protein"); add("fat"); add("carbs") }
        put("additionalProperties", false)
    }

    private val recipesSchema = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") {
            putJsonObject("recipes") {
                put("type", "array")
                putJsonObject("items") {
                    put("type", "object")
                    putJsonObject("properties") {
                        putJsonObject("title") { put("type", "string") }
                        putJsonObject("ingredients") {
                            put("type", "array"); putJsonObject("items") { put("type", "string") }
                        }
                        putJsonObject("steps") {
                            put("type", "array"); putJsonObject("items") { put("type", "string") }
                        }
                        putJsonObject("calories") { put("type", "integer") }
                        putJsonObject("protein") { put("type", "number") }
                        putJsonObject("fat") { put("type", "number") }
                        putJsonObject("carbs") { put("type", "number") }
                    }
                    putJsonArray("required") {
                        add("title"); add("ingredients"); add("steps")
                        add("calories"); add("protein"); add("fat"); add("carbs")
                    }
                    put("additionalProperties", false)
                }
            }
        }
        putJsonArray("required") { add("recipes") }
        put("additionalProperties", false)
    }
}
