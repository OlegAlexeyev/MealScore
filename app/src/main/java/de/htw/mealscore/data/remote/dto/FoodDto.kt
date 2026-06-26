package de.htw.mealscore.data.remote.dto

data class FoodDto(
    val serverId: Long?,
    val ownerDeviceId: String?,
    val name: String,
    val category: String,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val tags: List<String>,
    val isPublic: Boolean,
    val isArchived: Boolean,
    val updatedAt: Long,
    val deletedAt: Long?,
)
