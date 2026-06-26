package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.NutritionValues
import de.htw.mealscore.domain.model.UserGoal
import kotlin.math.abs
import kotlin.math.max

class ScoreCalculator {

    fun calculateScores(
        nutrition: NutritionValues,
        ingredients: List<MealIngredient>,
        goal: UserGoal,
    ): EvaluationScores {
        val proteinScore = proteinScore(nutrition, goal)
        val calorieScore = calorieScore(nutrition, goal)
        val macroScore = macroScore(nutrition, goal)
        val balanceScore = balanceScore(nutrition, ingredients)

        val weights = ScoreWeights.forGoal(goal)
        val overall = roundScore(
            proteinScore * weights.protein +
                calorieScore * weights.calorie +
                macroScore * weights.macro +
                balanceScore * weights.balance,
        )

        return EvaluationScores(
            proteinScore = proteinScore,
            calorieScore = calorieScore,
            macroScore = macroScore,
            balanceScore = balanceScore,
            overallScore = overall,
        )
    }

    private fun proteinScore(nutrition: NutritionValues, goal: UserGoal): Double {
        val target = when (goal) {
            UserGoal.BALANCED -> 25.0
            UserGoal.WEIGHT_LOSS -> 30.0
            UserGoal.MUSCLE_GAIN -> 40.0
            UserGoal.HIGH_PROTEIN -> 40.0
        }
        return scoreAtLeast(nutrition.protein, target)
    }

    private fun calorieScore(nutrition: NutritionValues, goal: UserGoal): Double {
        val target = when (goal) {
            UserGoal.BALANCED -> 600.0
            UserGoal.WEIGHT_LOSS -> 450.0
            UserGoal.MUSCLE_GAIN -> 750.0
            UserGoal.HIGH_PROTEIN -> 550.0
        }
        val tolerance = when (goal) {
            UserGoal.WEIGHT_LOSS -> 100.0
            else -> 150.0
        }
        val maxDeviation = when (goal) {
            UserGoal.WEIGHT_LOSS -> 400.0
            else -> 550.0
        }
        return scoreAround(nutrition.kcal, target, tolerance, maxDeviation)
    }

    private fun macroScore(nutrition: NutritionValues, goal: UserGoal): Double {
        val macroCalories =
            nutrition.protein * KCAL_PER_GRAM_PROTEIN +
                nutrition.carbs * KCAL_PER_GRAM_CARBS +
                nutrition.fat * KCAL_PER_GRAM_FAT

        if (macroCalories <= 0.0) return 0.0

        val actualProtein = nutrition.protein * KCAL_PER_GRAM_PROTEIN / macroCalories
        val actualCarbs = nutrition.carbs * KCAL_PER_GRAM_CARBS / macroCalories
        val actualFat = nutrition.fat * KCAL_PER_GRAM_FAT / macroCalories
        val target = MacroTargets.forGoal(goal)

        val totalDeviation =
            abs(actualProtein - target.protein) +
                abs(actualCarbs - target.carbs) +
                abs(actualFat - target.fat)

        return roundScore((10.0 - totalDeviation * 12.0).coerceIn(0.0, 10.0))
    }

    private fun balanceScore(
        nutrition: NutritionValues,
        ingredients: List<MealIngredient>,
    ): Double {
        if (ingredients.isEmpty()) return 0.0

        val fiberScore = scoreAtLeast(nutrition.fiber, target = 8.0)
        val categoryScore = categoryVarietyScore(ingredients)
        return roundScore((fiberScore + categoryScore) / 2.0)
    }

    private fun categoryVarietyScore(ingredients: List<MealIngredient>): Double {
        val relevantCategories = ingredients
            .map { it.foodItem.category }
            .filterNot { it == FoodCategory.SPICE }
            .toSet()
            .size

        return roundScore((relevantCategories / 4.0 * 10.0).coerceIn(0.0, 10.0))
    }

    private fun scoreAtLeast(value: Double, target: Double): Double {
        if (target <= 0.0) return 10.0
        return roundScore((value / target * 10.0).coerceIn(0.0, 10.0))
    }

    private fun scoreAround(
        value: Double,
        target: Double,
        tolerance: Double,
        maxDeviation: Double,
    ): Double {
        val deviationOutsideTolerance = max(0.0, abs(value - target) - tolerance)
        return roundScore((10.0 - deviationOutsideTolerance / maxDeviation * 10.0).coerceIn(0.0, 10.0))
    }

    private data class ScoreWeights(
        val protein: Double,
        val calorie: Double,
        val macro: Double,
        val balance: Double,
    ) {
        companion object {
            fun forGoal(goal: UserGoal): ScoreWeights =
                when (goal) {
                    UserGoal.BALANCED -> ScoreWeights(0.25, 0.25, 0.25, 0.25)
                    UserGoal.WEIGHT_LOSS -> ScoreWeights(0.30, 0.35, 0.15, 0.20)
                    UserGoal.MUSCLE_GAIN -> ScoreWeights(0.40, 0.20, 0.20, 0.20)
                    UserGoal.HIGH_PROTEIN -> ScoreWeights(0.55, 0.15, 0.15, 0.15)
                }
        }
    }

    private data class MacroTargets(
        val protein: Double,
        val carbs: Double,
        val fat: Double,
    ) {
        companion object {
            fun forGoal(goal: UserGoal): MacroTargets =
                when (goal) {
                    UserGoal.BALANCED -> MacroTargets(0.25, 0.50, 0.25)
                    UserGoal.WEIGHT_LOSS -> MacroTargets(0.30, 0.40, 0.30)
                    UserGoal.MUSCLE_GAIN -> MacroTargets(0.30, 0.45, 0.25)
                    UserGoal.HIGH_PROTEIN -> MacroTargets(0.40, 0.35, 0.25)
                }
        }
    }

    companion object {
        private const val KCAL_PER_GRAM_PROTEIN = 4.0
        private const val KCAL_PER_GRAM_CARBS = 4.0
        private const val KCAL_PER_GRAM_FAT = 9.0

        fun roundScore(value: Double): Double =
            kotlin.math.round(value * 10.0) / 10.0
    }
}
