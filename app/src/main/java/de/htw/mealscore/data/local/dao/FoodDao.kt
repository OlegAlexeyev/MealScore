package de.htw.mealscore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>): List<Long>

    @Update
    suspend fun updateFood(food: FoodItemEntity)

    @Query(
        """
        UPDATE food_items
        SET isArchived = 1,
            deletedAt = :deletedAt,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """,
    )
    suspend fun archiveFood(
        id: Long,
        updatedAt: Long,
        deletedAt: Long? = updatedAt,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    )

    @Query("SELECT * FROM food_items WHERE id = :id")
    suspend fun getFoodById(id: Long): FoodItemEntity?

    @Query("SELECT * FROM food_items WHERE serverId = :serverId LIMIT 1")
    suspend fun getFoodByServerId(serverId: Long): FoodItemEntity?

    @Query("SELECT * FROM food_items ORDER BY name COLLATE NOCASE ASC")
    fun observeFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE isArchived = 0 ORDER BY name COLLATE NOCASE ASC")
    fun observeActiveFoods(): Flow<List<FoodItemEntity>>

    @Query(
        """
        SELECT * FROM food_items
        WHERE isArchived = 0
          AND name LIKE '%' || :query || '%'
        ORDER BY name COLLATE NOCASE ASC
        """,
    )
    fun searchFoods(query: String): Flow<List<FoodItemEntity>>

    @Query(
        """
        SELECT * FROM food_items
        WHERE isArchived = 0
          AND category = :category
        ORDER BY name COLLATE NOCASE ASC
        """,
    )
    fun filterFoodsByCategory(category: FoodCategory): Flow<List<FoodItemEntity>>

    @Query(
        """
        SELECT * FROM food_items
        WHERE isUserCreated = 1
          AND isArchived = 0
        ORDER BY updatedAt DESC
        """,
    )
    fun observeOwnFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE isArchived = 1 ORDER BY updatedAt DESC")
    fun observeArchivedFoods(): Flow<List<FoodItemEntity>>

    @Query(
        """
        SELECT * FROM food_items
        WHERE syncStatus = :syncStatus
          AND isPublic = 1
        ORDER BY updatedAt ASC
        """,
    )
    suspend fun getPendingUploadFoods(
        syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD,
    ): List<FoodItemEntity>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun countFoods(): Int
}
