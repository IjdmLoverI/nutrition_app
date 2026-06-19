package com.nutrisnap.data.net

import kotlinx.serialization.Serializable

/** The Messages API envelope; with output_config.format the first text block is pure JSON. */
@Serializable
data class MessageEnvelope(val content: List<Block>) {
    @Serializable data class Block(val type: String, val text: String? = null)
}

@Serializable
data class RecognitionDto(
    val name: String,
    val calories: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val fiber: Double? = null,
    val sugar: Double? = null,
)

@Serializable
data class RecipesDto(val recipes: List<Item>) {
    @Serializable data class Item(
        val title: String,
        val ingredients: List<String>,
        val steps: List<String>,
        val calories: Int,
        val protein: Double,
        val fat: Double,
        val carbs: Double,
    )
}
