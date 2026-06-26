package de.htw.mealscore.domain.model

enum class MealCategory(val displayName: String) {
    BREAKFAST("Frühstück"),
    LUNCH("Mittag"),
    DINNER("Abend"),
    SNACK("Snack"),
    OTHER("Sonstiges"),
}
