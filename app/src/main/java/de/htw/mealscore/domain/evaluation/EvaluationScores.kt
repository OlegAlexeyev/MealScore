package de.htw.mealscore.domain.evaluation

data class EvaluationScores(
    val proteinScore: Double,
    val calorieScore: Double,
    val macroScore: Double,
    val balanceScore: Double,
    val overallScore: Double,
)
