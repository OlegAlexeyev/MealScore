package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.UserGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluationEngineTest {

    private val engine = EvaluationEngine()

    @Test
    fun evaluatesMealForBalancedGoal() {
        val result = engine.evaluateMeal(sampleMeal(), UserGoal.BALANCED)

        assertTrue(result.overallScore in 0.0..10.0)
        assertTrue(result.proteinScore in 0.0..10.0)
        assertTrue(result.calorieScore in 0.0..10.0)
        assertTrue(result.macroScore in 0.0..10.0)
        assertTrue(result.balanceScore in 0.0..10.0)
        assertTrue(result.tips.isNotEmpty())
    }

    @Test
    fun evaluatesSameMealDifferentlyForDifferentGoals() {
        val meal = sampleMeal()

        val balanced = engine.evaluateMeal(meal, UserGoal.BALANCED)
        val highProtein = engine.evaluateMeal(meal, UserGoal.HIGH_PROTEIN)

        assertNotEquals(balanced.overallScore, highProtein.overallScore)
    }

    @Test
    fun returnsTotalNutritionAndScores() {
        val result = engine.evaluateMeal(sampleMeal(), UserGoal.BALANCED)

        assertEquals(716.9, result.totalKcal, 0.001)
        assertEquals(48.15, result.totalProtein, 0.001)
        assertEquals(65.1, result.totalCarbs, 0.001)
        assertEquals(16.3, result.totalFat, 0.001)
        assertEquals(7.35, result.totalFiber, 0.001)
    }

    @Test
    fun handlesMealWithoutIngredients() {
        val result = engine.evaluateMeal(
            Meal(name = "Leeres Gericht", category = MealCategory.OTHER, ingredients = emptyList()),
            UserGoal.BALANCED,
        )

        assertEquals(0.0, result.totalKcal, 0.001)
        assertTrue(result.overallScore in 0.0..10.0)
        assertTrue(result.tips.isNotEmpty())
    }

    private fun sampleMeal(): Meal =
        Meal(
            name = "Hähnchen-Reis-Pfanne",
            category = MealCategory.LUNCH,
            ingredients = listOf(
                MealIngredient(foodItem = chicken(), amount = 150.0),
                MealIngredient(foodItem = rice(), amount = 150.0),
                MealIngredient(foodItem = broccoli(), amount = 150.0),
                MealIngredient(foodItem = oliveOil(), amount = 10.0),
            ),
        )

    private fun chicken(): FoodItem =
        FoodItem(
            name = "Hähnchenbrust",
            category = FoodCategory.MEAT_FISH,
            kcalPer100g = 110.0,
            proteinPer100g = 23.0,
            carbsPer100g = 0.0,
            fatPer100g = 2.0,
        )

    private fun rice(): FoodItem =
        FoodItem(
            name = "Reis",
            category = FoodCategory.GRAIN,
            kcalPer100g = 275.0,
            proteinPer100g = 6.3,
            carbsPer100g = 36.4,
            fatPer100g = 1.8,
            fiberPer100g = 2.3,
        )

    private fun broccoli(): FoodItem =
        FoodItem(
            name = "Brokkoli",
            category = FoodCategory.VEGETABLE,
            kcalPer100g = 34.0,
            proteinPer100g = 2.8,
            carbsPer100g = 7.0,
            fatPer100g = 0.4,
            fiberPer100g = 2.6,
        )

    private fun oliveOil(): FoodItem =
        FoodItem(
            name = "Olivenöl",
            category = FoodCategory.FAT_OIL,
            kcalPer100g = 884.0,
            proteinPer100g = 0.0,
            carbsPer100g = 0.0,
            fatPer100g = 100.0,
        )
}
