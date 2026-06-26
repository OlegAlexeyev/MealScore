package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.NutritionValues
import de.htw.mealscore.domain.model.UserGoal
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {

    private val engine = RecommendationEngine()

    @Test
    fun recommendsMoreProteinForLowProteinMeal() {
        val tips = engine.generateTips(
            nutrition = NutritionValues(kcal = 500.0, protein = 5.0, carbs = 70.0, fat = 15.0, fiber = 8.0),
            scores = scores(proteinScore = 2.0),
            goal = UserGoal.BALANCED,
        )

        assertTrue(tips.any { it.contains("mehr Protein", ignoreCase = true) })
    }

    @Test
    fun warnsAboutHighCaloriesForWeightLoss() {
        val tips = engine.generateTips(
            nutrition = NutritionValues(kcal = 800.0, protein = 30.0, carbs = 80.0, fat = 25.0, fiber = 7.0),
            scores = scores(calorieScore = 4.0),
            goal = UserGoal.WEIGHT_LOSS,
        )

        assertTrue(tips.any { it.contains("Kalorienmenge", ignoreCase = true) })
    }

    @Test
    fun recommendsMoreFiberWhenFiberIsLow() {
        val tips = engine.generateTips(
            nutrition = NutritionValues(kcal = 450.0, protein = 25.0, carbs = 50.0, fat = 12.0, fiber = 2.0),
            scores = scores(balanceScore = 4.0),
            goal = UserGoal.BALANCED,
        )

        assertTrue(tips.any { it.contains("Ballaststoffe", ignoreCase = true) })
    }

    @Test
    fun givesPositiveTipForBalancedMeal() {
        val tips = engine.generateTips(
            nutrition = NutritionValues(kcal = 600.0, protein = 32.0, carbs = 70.0, fat = 18.0, fiber = 9.0),
            scores = scores(overallScore = 8.5),
            goal = UserGoal.BALANCED,
        )

        assertTrue(tips.any { it.contains("passt", ignoreCase = true) })
    }

    @Test
    fun createsAtLeastOneTipForEveryEvaluation() {
        val tips = engine.generateTips(
            nutrition = NutritionValues(),
            scores = scores(),
            goal = UserGoal.BALANCED,
        )

        assertTrue(tips.isNotEmpty())
    }

    private fun scores(
        proteinScore: Double = 8.0,
        calorieScore: Double = 8.0,
        macroScore: Double = 8.0,
        balanceScore: Double = 8.0,
        overallScore: Double = 8.0,
    ): EvaluationScores =
        EvaluationScores(
            proteinScore = proteinScore,
            calorieScore = calorieScore,
            macroScore = macroScore,
            balanceScore = balanceScore,
            overallScore = overallScore,
        )
}
