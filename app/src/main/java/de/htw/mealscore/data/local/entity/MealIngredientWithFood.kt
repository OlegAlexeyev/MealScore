package de.htw.mealscore.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MealIngredientWithFood(
    @Embedded
    val ingredient: MealIngredientEntity,
    @Relation(
        parentColumn = "foodItemId",
        entityColumn = "id",
    )
    val foodItem: FoodItemEntity,
)
