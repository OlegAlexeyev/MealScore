package de.htw.mealscore.data.mapper

import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.data.local.entity.MealEntity
import de.htw.mealscore.data.local.entity.MealIngredientEntity
import de.htw.mealscore.data.local.entity.MealIngredientWithFood
import de.htw.mealscore.data.local.entity.MealWithIngredients
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealIngredient

fun FoodItemEntity.toDomain(): FoodItem =
    FoodItem(
        id = id,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = category,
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

fun FoodItem.toEntity(updatedAtFallback: Long = updatedAt): FoodItemEntity =
    FoodItemEntity(
        id = id,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = category,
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
        updatedAt = if (updatedAt > 0) updatedAt else updatedAtFallback,
        deletedAt = deletedAt,
    )

fun MealEntity.toDomain(ingredients: List<MealIngredient> = emptyList()): Meal =
    Meal(
        id = id,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = category,
        notes = notes,
        portions = portions,
        ingredients = ingredients,
        isUserCreated = isUserCreated,
        isPublic = isPublic,
        isArchived = isArchived,
        lastScore = lastScore,
        syncStatus = syncStatus,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

fun Meal.toEntity(updatedAtFallback: Long = updatedAt): MealEntity =
    MealEntity(
        id = id,
        serverId = serverId,
        ownerDeviceId = ownerDeviceId,
        name = name,
        category = category,
        notes = notes,
        portions = portions,
        isUserCreated = isUserCreated,
        isPublic = isPublic,
        isArchived = isArchived,
        lastScore = lastScore,
        syncStatus = syncStatus,
        updatedAt = if (updatedAt > 0) updatedAt else updatedAtFallback,
        deletedAt = deletedAt,
    )

fun MealIngredientWithFood.toDomain(): MealIngredient =
    MealIngredient(
        id = ingredient.id,
        mealId = ingredient.mealId,
        foodItem = foodItem.toDomain(),
        amount = ingredient.amount,
        unit = ingredient.unit,
    )

fun MealWithIngredients.toDomain(): Meal =
    meal.toDomain(ingredients = ingredients.map { it.toDomain() })

fun MealIngredient.toEntity(mealId: Long): MealIngredientEntity {
    require(foodItem.id > 0) { "Zutat muss vor dem Speichern eine gültige Lebensmittel-ID haben." }
    return MealIngredientEntity(
        id = id,
        mealId = mealId,
        foodItemId = foodItem.id,
        amount = amount,
        unit = unit,
    )
}
