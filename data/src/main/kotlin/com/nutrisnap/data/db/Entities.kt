package com.nutrisnap.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// Room persistence models. Mapping to/from Domain lives in repo/Mappers.kt so
// Domain stays Android-free.

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey val id: String,
    val name: String,
    val calories: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val fiber: Double?,
    val sugar: Double?,
    val date: Long,
    val source: String,
)

@Entity(tableName = "favorites")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val calories: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
)

/** Stores the recipe string lists as JSON in a single column. */
class Converters {
    @TypeConverter fun fromList(value: List<String>): String = Json.encodeToString(value)
    @TypeConverter fun toList(value: String): List<String> = Json.decodeFromString(value)
}
