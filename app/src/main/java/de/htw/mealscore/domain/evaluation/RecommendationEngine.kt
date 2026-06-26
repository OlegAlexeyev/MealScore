package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.NutritionValues
import de.htw.mealscore.domain.model.UserGoal

class RecommendationEngine {

    fun generateTips(
        nutrition: NutritionValues,
        scores: EvaluationScores,
        goal: UserGoal,
    ): List<String> {
        val tips = mutableListOf<String>()

        if (scores.proteinScore < 7.0) {
            tips += "Etwas mehr Protein würde dieses Gericht besser zum Zielprofil passen lassen."
        } else {
            tips += "Der Proteingehalt ist für das gewählte Zielprofil solide."
        }

        if (goal == UserGoal.WEIGHT_LOSS && nutrition.kcal > 650.0) {
            tips += "Für Abnehmen ist die Kalorienmenge eher hoch; kleinere Portionen oder mehr Gemüse können helfen."
        } else if (scores.calorieScore >= 8.0) {
            tips += "Die Kalorienmenge liegt in einem passenden Bereich."
        }

        if (nutrition.fiber < 6.0) {
            tips += "Mehr Ballaststoffe, zum Beispiel durch Gemüse oder Vollkorn, würden die Ausgewogenheit verbessern."
        }

        if (scores.macroScore < 7.0) {
            tips += "Die Makroverteilung ist noch unausgewogen; Protein, Kohlenhydrate und Fett sollten besser verteilt sein."
        }

        if (scores.overallScore >= 8.0) {
            tips += "Insgesamt passt das Gericht gut zum gewählten Zielprofil."
        }

        return tips.distinct().ifEmpty {
            listOf("Das Gericht wurde bewertet; kleine Anpassungen können je nach Zielprofil sinnvoll sein.")
        }
    }
}
