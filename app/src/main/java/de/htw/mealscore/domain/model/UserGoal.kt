package de.htw.mealscore.domain.model

enum class UserGoal(val displayName: String) {
    BALANCED("Ausgewogen"),
    WEIGHT_LOSS("Abnehmen"),
    MUSCLE_GAIN("Muskelaufbau"),
    HIGH_PROTEIN("Proteinreich"),
}
