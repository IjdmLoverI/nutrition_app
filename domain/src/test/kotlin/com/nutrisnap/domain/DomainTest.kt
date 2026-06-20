package com.nutrisnap.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalsCalculatorTest {
    @Test fun mifflinMaleModerate() {
        // BMR = 10*80 + 6.25*180 - 5*30 + 5 = 1780; *1.55 = 2759
        val p = UserProfile(Sex.MALE, age = 30, heightCm = 180.0, weightKg = 80.0, activity = ActivityLevel.MODERATE)
        val g = GoalsCalculator.goals(p)
        assertEquals(2759, g.calories)
        assertEquals((2759.0 * 0.30 / 4).let { Math.round(it).toDouble() }, g.protein, 0.5)
    }

    @Test fun femaleLowerThanMale() {
        val f = UserProfile(Sex.FEMALE, 30, 165.0, 60.0, ActivityLevel.SEDENTARY)
        val m = UserProfile(Sex.MALE, 30, 165.0, 60.0, ActivityLevel.SEDENTARY)
        assertTrue(GoalsCalculator.goals(f).calories < GoalsCalculator.goals(m).calories)
    }
}

class MacrosTest {
    @Test fun totalSumsDiary() {
        val meals = listOf(
            Meal(name = "Eggs", macros = Macros(200, 14.0, 15.0, 1.0, fiber = 0.0), source = MealSource.PHOTO),
            Meal(name = "Oats", macros = Macros(300, 10.0, 5.0, 50.0, fiber = 8.0), source = MealSource.MANUAL),
        )
        val total = meals.totalMacros()
        assertEquals(500, total.calories)
        assertEquals(51.0, total.carbs, 0.001)
        assertEquals(8.0, total.fiber)   // 0 + 8, both present
    }

    @Test fun fiberNullWhenBothNull() {
        val total = Macros(100, 1.0, 1.0, 1.0) + Macros(100, 1.0, 1.0, 1.0)
        assertNull(total.fiber)
    }
}

class MealItemsTest {
    @Test fun keepsValidDropsBlankAndNonPositiveGrams() {
        val rows = listOf(
            "Chicken" to "150",   // valid
            "" to "100",          // blank name → dropped
            "Rice" to "0",        // zero grams → dropped
            "Oil" to "-5",        // negative (no minus survives digit filter, but guard anyway)
            "Apple" to "abc",     // non-numeric → dropped
            "  Bread  " to " 40 ", // trimmed → valid
        )
        val items = mealItemsFrom(rows)
        assertEquals(listOf(MealItem("Chicken", 150), MealItem("Bread", 40)), items)
    }
}
