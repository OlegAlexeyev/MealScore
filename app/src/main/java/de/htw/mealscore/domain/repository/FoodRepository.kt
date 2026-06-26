package de.htw.mealscore.domain.repository

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun observeActiveFoods(): Flow<List<FoodItem>>
    fun searchFoods(query: String): Flow<List<FoodItem>>
    fun filterFoodsByCategory(category: FoodCategory): Flow<List<FoodItem>>
    suspend fun getFoodById(id: Long): FoodItem?
    suspend fun getFoodByServerId(serverId: Long): FoodItem?
    suspend fun saveFood(food: FoodItem): Long
    suspend fun archiveFood(id: Long)
    suspend fun getPendingUploadFoods(): List<FoodItem>
}
