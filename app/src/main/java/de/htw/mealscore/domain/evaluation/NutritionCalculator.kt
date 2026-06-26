package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.NutritionValues

class NutritionCalculator {

    fun calculateTotal(ingredients: List<MealIngredient>): NutritionValues =
        ingredients.fold(NutritionValues()) { total, ingredient ->
            total + ingredient.toNutritionValues()
        }

    fun calculatePerPortion(
        ingredients: List<MealIngredient>,
        portions: Int,
    ): NutritionValues {
        require(portions > 0) { "Portionen müssen größer als 0 sein." }
        return calculateTotal(ingredients).dividedBy(portions)
    }

    private fun MealIngredient.toNutritionValues(): NutritionValues {
        val factor = amount / 100.0
        return NutritionValues(
            kcal = foodItem.kcalPer100g * factor,
            protein = foodItem.proteinPer100g * factor,
            carbs = foodItem.carbsPer100g * factor,
            fat = foodItem.fatPer100g * factor,
            fiber = foodItem.fiberPer100g * factor,
        )
    }
}
