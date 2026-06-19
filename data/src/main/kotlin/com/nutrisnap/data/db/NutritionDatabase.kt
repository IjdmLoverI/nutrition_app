package com.nutrisnap.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [MealEntity::class, RecipeEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class NutritionDatabase : RoomDatabase() {
    abstract fun dao(): NutritionDao
}
