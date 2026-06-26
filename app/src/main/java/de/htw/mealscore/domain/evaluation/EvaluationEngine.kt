package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.EvaluationResult
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.UserGoal

class EvaluationEngine(
    private val nutritionCalculator: NutritionCalculator = NutritionCalculator(),
    private val scoreCalculator: ScoreCalculator = ScoreCalculator(),
    private val recommendationEngine: RecommendationEngine = RecommendationEngine(),
) {

    fun evaluateMeal(
        meal: Meal,
        goal: UserGoal,
    ): EvaluationResult {
        val nutrition = nutritionCalculator.calculatePerPortion(
            ingredients = meal.ingredients,
            portions = meal.portions,
        )
        val scores = scoreCalculator.calculateScores(
            nutrition = nutrition,
            ingredients = meal.ingredients,
            goal = goal,
        )
        val tips = recommendationEngine.generateTips(
            nutrition = nutrition,
            scores = scores,
            goal = goal,
        )

        return EvaluationResult(
            overallScore = scores.overallScore,
            proteinScore = scores.proteinScore,
            calorieScore = scores.calorieScore,
            macroScore = scores.macroScore,
            balanceScore = scores.balanceScore,
            tips = tips,
            totalKcal = nutrition.kcal,
            totalProtein = nutrition.protein,
            totalCarbs = nutrition.carbs,
            totalFat = nutrition.fat,
            totalFiber = nutrition.fiber,
        )
    }
}
