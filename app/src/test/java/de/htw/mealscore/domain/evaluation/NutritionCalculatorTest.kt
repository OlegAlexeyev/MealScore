package de.htw.mealscore.domain.evaluation

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.MealIngredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NutritionCalculatorTest {

    private val calculator = NutritionCalculator()

    @Test
    fun calculatesNutritionForSingleIngredient() {
        val chicken = food(
            name = "Hähnchenbrust",
            category = FoodCategory.MEAT_FISH,
            kcal = 110.0,
            protein = 23.0,
            carbs = 0.0,
            fat = 2.0,
        )

        val result = calculator.calculateTotal(
            listOf(MealIngredient(foodItem = chicken, amount = 150.0)),
        )

        assertEquals(165.0, result.kcal, 0.001)
        assertEquals(34.5, result.protein, 0.001)
        assertEquals(0.0, result.carbs, 0.001)
        assertEquals(3.0, result.fat, 0.001)
    }

    @Test
    fun calculatesNutritionForMultipleIngredients() {
        val rice = food("Reis", FoodCategory.GRAIN, 130.0, 2.7, 28.0, 0.3, 0.4)
        val broccoli = food("Brokkoli", FoodCategory.VEGETABLE, 34.0, 2.8, 7.0, 0.4, 2.6)

        val result = calculator.calculateTotal(
            listOf(
                MealIngredient(foodItem = rice, amount = 200.0),
                MealIngredient(foodItem = broccoli, amount = 150.0),
            ),
        )

        assertEquals(311.0, result.kcal, 0.001)
        assertEquals(9.6, result.protein, 0.001)
        assertEquals(66.5, result.carbs, 0.001)
        assertEquals(1.2, result.fat, 0.001)
        assertEquals(4.7, result.fiber, 0.001)
    }

    @Test
    fun dividesNutritionByPortions() {
        val oats = food("Haferflocken", FoodCategory.GRAIN, 389.0, 13.5, 58.7, 7.0, 10.0)

        val result = calculator.calculatePerPortion(
            ingredients = listOf(MealIngredient(foodItem = oats, amount = 100.0)),
            portions = 2,
        )

        assertEquals(194.5, result.kcal, 0.001)
        assertEquals(6.75, result.protein, 0.001)
        assertEquals(29.35, result.carbs, 0.001)
        assertEquals(3.5, result.fat, 0.001)
        assertEquals(5.0, result.fiber, 0.001)
    }

    @Test
    fun handlesEmptyIngredientList() {
        val result = calculator.calculateTotal(emptyList())

        assertEquals(0.0, result.kcal, 0.001)
        assertEquals(0.0, result.protein, 0.001)
        assertEquals(0.0, result.carbs, 0.001)
        assertEquals(0.0, result.fat, 0.001)
        assertEquals(0.0, result.fiber, 0.001)
    }

    @Test
    fun handlesIngredientAmountZero() {
        val apple = food("Apfel", FoodCategory.FRUIT, 52.0, 0.3, 14.0, 0.2, 2.4)

        val result = calculator.calculateTotal(
            listOf(MealIngredient(foodItem = apple, amount = 0.0)),
        )

        assertEquals(0.0, result.kcal, 0.001)
        assertEquals(0.0, result.protein, 0.001)
    }

    @Test
    fun rejectsNegativeAmount() {
        val apple = food("Apfel", FoodCategory.FRUIT, 52.0, 0.3, 14.0, 0.2, 2.4)

        assertThrows(IllegalArgumentException::class.java) {
            MealIngredient(foodItem = apple, amount = -1.0)
        }
    }

    private fun food(
        name: String,
        category: FoodCategory,
        kcal: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        fiber: Double = 0.0,
    ): FoodItem =
        FoodItem(
            name = name,
            category = category,
            kcalPer100g = kcal,
            proteinPer100g = protein,
            carbsPer100g = carbs,
            fatPer100g = fat,
            fiberPer100g = fiber,
        )
}
