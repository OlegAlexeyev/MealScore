package de.htw.mealscore.domain.model

data class MealIngredient(
    val id: Long = 0,
    val mealId: Long = 0,
    val foodItem: FoodItem,
    val amount: Double,
    val unit: UnitType = UnitType.GRAM,
) {
    init {
        require(amount >= 0) { "Zutatenmenge darf nicht negativ sein." }
        require(unit == UnitType.GRAM) { "Einheit muss Gramm sein." }
    }
}
