package de.htw.mealscore.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus

@Entity(
    tableName = "meals",
    indices = [
        Index(value = ["serverId"], unique = true),
        Index(value = ["name"]),
        Index(value = ["category"]),
        Index(value = ["syncStatus"]),
    ],
)
data class MealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val serverId: Long? = null,
    val ownerDeviceId: String? = null,
    val name: String,
    val category: MealCategory,
    val notes: String = "",
    val portions: Int = 1,
    val isUserCreated: Boolean = true,
    val isPublic: Boolean = false,
    val isArchived: Boolean = false,
    val lastScore: Double? = null,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)
