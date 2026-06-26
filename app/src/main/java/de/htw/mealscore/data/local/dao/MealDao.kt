package de.htw.mealscore.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import de.htw.mealscore.data.local.entity.MealEntity
import de.htw.mealscore.data.local.entity.MealIngredientEntity
import de.htw.mealscore.data.local.entity.MealWithIngredients
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity): Long

    @Update
    suspend fun updateMeal(meal: MealEntity)

    @Query(
        """
        UPDATE meals
        SET isArchived = 1,
            deletedAt = :deletedAt,
            updatedAt = :updatedAt,
            syncStatus = :syncStatus
        WHERE id = :id
        """,
    )
    suspend fun archiveMeal(
        id: Long,
        updatedAt: Long,
        deletedAt: Long? = updatedAt,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: MealIngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<MealIngredientEntity>): List<Long>

    @Update
    suspend fun updateIngredient(ingredient: MealIngredientEntity)

    @Query("DELETE FROM meal_ingredients WHERE mealId = :mealId")
    suspend fun deleteIngredientsForMeal(mealId: Long)

    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun getMealById(id: Long): MealEntity?

    @Query("SELECT * FROM meals WHERE serverId = :serverId LIMIT 1")
    suspend fun getMealByServerId(serverId: Long): MealEntity?

    @Transaction
    @Query("SELECT * FROM meals WHERE serverId = :serverId LIMIT 1")
    suspend fun getMealWithIngredientsByServerId(serverId: Long): MealWithIngredients?

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :mealId")
    suspend fun getMealWithIngredients(mealId: Long): MealWithIngredients?

    @Query("SELECT * FROM meals WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun observeMeals(): Flow<List<MealEntity>>

    @Transaction
    @Query("SELECT * FROM meals WHERE isArchived = 0 ORDER BY updatedAt DESC")
    fun observeMealsWithIngredients(): Flow<List<MealWithIngredients>>

    @Query(
        """
        SELECT * FROM meals
        WHERE isArchived = 0
          AND name LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """,
    )
    fun searchMeals(query: String): Flow<List<MealEntity>>

    @Transaction
    @Query(
        """
        SELECT * FROM meals
        WHERE isArchived = 0
          AND name LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """,
    )
    fun searchMealsWithIngredients(query: String): Flow<List<MealWithIngredients>>

    @Query(
        """
        SELECT * FROM meals
        WHERE isArchived = 0
          AND category = :category
        ORDER BY updatedAt DESC
        """,
    )
    fun filterMeals(category: MealCategory): Flow<List<MealEntity>>

    @Transaction
    @Query(
        """
        SELECT * FROM meals
        WHERE isArchived = 0
          AND category = :category
        ORDER BY updatedAt DESC
        """,
    )
    fun filterMealsWithIngredients(category: MealCategory): Flow<List<MealWithIngredients>>

    @Query(
        """
        SELECT * FROM meals
        WHERE syncStatus = :syncStatus
          AND isPublic = 1
        ORDER BY updatedAt ASC
        """,
    )
    suspend fun getPendingUploadMeals(
        syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD,
    ): List<MealEntity>
}
