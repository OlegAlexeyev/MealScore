package de.htw.mealscore.data.remote.dto

data class MealDto(
    val serverId: Long?,
    val ownerDeviceId: String?,
    val name: String,
    val category: String,
    val notes: String?,
    val portions: Int,
    val lastScore: Double?,
    val isPublic: Boolean,
    val isArchived: Boolean,
    val updatedAt: Long,
    val deletedAt: Long?,
    val ingredients: List<MealIngredientDto>,
)

data class MealIngredientDto(
    val amount: Double,
    val unit: String,
    val foodServerId: Long?,
    val foodSnapshot: FoodDto?,
)
