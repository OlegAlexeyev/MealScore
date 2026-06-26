package de.htw.mealscore.data.remote

import de.htw.mealscore.data.remote.dto.FoodDto
import de.htw.mealscore.data.remote.dto.MealDto
import de.htw.mealscore.data.remote.dto.MealIngredientDto
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UnitType

fun FoodItem.toDto(ownerDeviceIdFallback: String? = ownerDeviceId): FoodDto =
    FoodDto(
        serverId = serverId,
        ownerDeviceId = ownerDeviceId ?: ownerDeviceIdFallback,
        name = name,
        category = category.name,
        kcalPer100g = kcalPer100g,
        proteinPer100g = proteinPer100g,
        carbsPer100g = carbsPer100g,
        fatPer100g = fatPer100g,
        fiberPer100g = fiberPer100g,
        tags = tags,
        isPublic = isPublic,
        isArchived = isArchived,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

fun FoodDto.toDomain(
    localId: Long = 0L,
    sourceType: FoodSourceType = FoodSourceType.REMOTE_SHARED,
    isUserCreated: Boolean = false,
    syncStatus: SyncStatus = SyncStatus.SYNCED,
): FoodItem =
    FoodItem(
        id = localId,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = enumValueOrDefault(category, FoodCategory.OTHER),
        kcalPer100g = kcalPer100g,
        proteinPer100g = proteinPer100g,
        carbsPer100g = carbsPer100g,
        fatPer100g = fatPer100g,
        fiberPer100g = fiberPer100g,
        tags = tags,
        sourceType = sourceType,
        isUserCreated = isUserCreated,
        isPublic = isPublic,
        isArchived = isArchived,
        syncStatus = syncStatus,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

fun Meal.toDto(ownerDeviceIdFallback: String? = ownerDeviceId): MealDto =
    MealDto(
        serverId = serverId,
        ownerDeviceId = ownerDeviceId ?: ownerDeviceIdFallback,
        name = name,
        category = category.name,
        notes = notes,
        portions = portions,
        lastScore = lastScore,
        isPublic = isPublic,
        isArchived = isArchived,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        ingredients = ingredients.map { it.toDto(ownerDeviceIdFallback) },
    )

fun MealDto.toDomain(
    localId: Long = 0L,
    syncStatus: SyncStatus = SyncStatus.SYNCED,
): Meal =
    Meal(
        id = localId,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = enumValueOrDefault(category, MealCategory.OTHER),
        notes = notes.orEmpty(),
        portions = portions,
        ingredients = ingredients.mapNotNull { it.toDomainOrNull() },
        isUserCreated = false,
        isPublic = isPublic,
        isArchived = isArchived,
        lastScore = lastScore,
        syncStatus = syncStatus,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

private fun MealIngredient.toDto(ownerDeviceIdFallback: String?): MealIngredientDto =
    MealIngredientDto(
        amount = amount,
        unit = unit.name,
        foodServerId = foodItem.serverId,
        foodSnapshot = foodItem.toDto(ownerDeviceIdFallback),
    )

private fun MealIngredientDto.toDomainOrNull(): MealIngredient? {
    val snapshot = foodSnapshot ?: return null
    return MealIngredient(
        foodItem = snapshot.toDomain(),
        amount = amount,
        unit = enumValueOrDefault(unit, UnitType.GRAM),
    )
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, defaultValue: T): T =
    runCatching { enumValueOf<T>(value) }.getOrDefault(defaultValue)
