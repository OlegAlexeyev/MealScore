package de.htw.mealscore.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.SyncStatus

@Entity(
    tableName = "food_items",
    indices = [
        Index(value = ["serverId"], unique = true),
        Index(value = ["name"]),
        Index(value = ["category"]),
        Index(value = ["syncStatus"]),
    ],
)
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val serverId: Long? = null,
    val ownerDeviceId: String? = null,
    val name: String,
    val category: FoodCategory,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val tags: List<String> = emptyList(),
    val sourceType: FoodSourceType = FoodSourceType.PREDEFINED,
    val isUserCreated: Boolean = false,
    val isPublic: Boolean = false,
    val isArchived: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)
