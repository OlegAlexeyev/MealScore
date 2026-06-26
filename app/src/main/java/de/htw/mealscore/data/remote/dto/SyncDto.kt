package de.htw.mealscore.data.remote.dto

data class SyncDto(
    val foods: List<FoodDto>,
    val meals: List<MealDto>,
    val serverTime: Long,
)
