package de.htw.mealscore.domain.model

data class EvaluationResult(
    val overallScore: Double,
    val proteinScore: Double,
    val calorieScore: Double,
    val macroScore: Double,
    val balanceScore: Double,
    val tips: List<String>,
    val totalKcal: Double,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double,
    val totalFiber: Double,
) {
    init {
        listOf(overallScore, proteinScore, calorieScore, macroScore, balanceScore).forEach { score ->
            require(score in 0.0..10.0) { "Score muss zwischen 0 und 10 liegen." }
        }
        require(tips.isNotEmpty()) { "Mindestens ein Tipp ist erforderlich." }
    }
}
