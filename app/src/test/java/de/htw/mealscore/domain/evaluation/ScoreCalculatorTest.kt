package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.NutritionValues
import de.htw.mealscore.domain.model.UserGoal
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreCalculatorTest {

    private val calculator = ScoreCalculator()

    @Test
    fun balancedMealGetsHighBalancedScore() {
        val scores = calculator.calculateScores(
            nutrition = NutritionValues(
                kcal = 610.0,
                protein = 35.0,
                carbs = 78.0,
                fat = 18.0,
                fiber = 10.0,
            ),
            ingredients = variedIngredients(),
            goal = UserGoal.BALANCED,
        )

        assertTrue(scores.overallScore >= 8.0)
    }

    @Test
    fun highProteinMealGetsHighProteinScore() {
        val scores = calculator.calculateScores(
            nutrition = NutritionValues(
                kcal = 520.0,
                protein = 45.0,
                carbs = 35.0,
                fat = 12.0,
                fiber = 5.0,
            ),
            ingredients = variedIngredients(),
            goal = UserGoal.HIGH_PROTEIN,
        )

        assertTrue(scores.proteinScore >= 9.5)
    }

    @Test
    fun highCalorieMealGetsLowerWeightLossScoreThanMuscleGainScore() {
        val nutrition = NutritionValues(
            kcal = 850.0,
            protein = 45.0,
            carbs = 85.0,
            fat = 28.0,
            fiber = 7.0,
        )

        val weightLoss = calculator.calculateScores(nutrition, variedIngredients(), UserGoal.WEIGHT_LOSS)
        val muscleGain = calculator.calculateScores(nutrition, variedIngredients(), UserGoal.MUSCLE_GAIN)

        assertTrue(weightLoss.overallScore < muscleGain.overallScore)
    }

    @Test
    fun invalidNutritionDoesNotCrashAndReturnsBoundedScores() {
        val scores = calculator.calculateScores(
            nutrition = NutritionValues(kcal = 5000.0, protein = 0.0, carbs = 0.0, fat = 500.0, fiber = 0.0),
            ingredients = emptyList(),
            goal = UserGoal.BALANCED,
        )

        assertScoresAreBounded(scores)
    }

    @Test
    fun scoreIsAlwaysBetweenZeroAndTen() {
        val scores = calculator.calculateScores(
            nutrition = NutritionValues(kcal = 720.0, protein = 32.0, carbs = 80.0, fat = 20.0, fiber = 8.0),
            ingredients = variedIngredients(),
            goal = UserGoal.MUSCLE_GAIN,
        )

        assertScoresAreBounded(scores)
    }

    private fun assertScoresAreBounded(scores: EvaluationScores) {
        assertTrue(scores.proteinScore in 0.0..10.0)
        assertTrue(scores.calorieScore in 0.0..10.0)
        assertTrue(scores.macroScore in 0.0..10.0)
        assertTrue(scores.balanceScore in 0.0..10.0)
        assertTrue(scores.overallScore in 0.0..10.0)
    }

    private fun variedIngredients(): List<MealIngredient> =
        listOf(
            ingredient("Hähnchenbrust", FoodCategory.MEAT_FISH),
            ingredient("Reis", FoodCategory.GRAIN),
            ingredient("Brokkoli", FoodCategory.VEGETABLE),
            ingredient("Olivenöl", FoodCategory.FAT_OIL),
        )

    private fun ingredient(name: String, category: FoodCategory): MealIngredient =
        MealIngredient(
            foodItem = FoodItem(
                name = name,
                category = category,
                kcalPer100g = 1.0,
                proteinPer100g = 0.0,
                carbsPer100g = 0.0,
                fatPer100g = 0.0,
            ),
            amount = 100.0,
        )
}
