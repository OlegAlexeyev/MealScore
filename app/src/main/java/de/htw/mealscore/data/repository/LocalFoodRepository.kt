package de.htw.mealscore.data.repository

import de.htw.mealscore.data.local.dao.FoodDao
import de.htw.mealscore.data.mapper.toDomain
import de.htw.mealscore.data.mapper.toEntity
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalFoodRepository(
    private val foodDao: FoodDao,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) : FoodRepository {

    override fun observeActiveFoods(): Flow<List<FoodItem>> =
        foodDao.observeActiveFoods().map { foods -> foods.map { it.toDomain() } }

    override fun searchFoods(query: String): Flow<List<FoodItem>> =
        foodDao.searchFoods(query).map { foods -> foods.map { it.toDomain() } }

    override fun filterFoodsByCategory(category: FoodCategory): Flow<List<FoodItem>> =
        foodDao.filterFoodsByCategory(category).map { foods -> foods.map { it.toDomain() } }

    override suspend fun getFoodById(id: Long): FoodItem? =
        foodDao.getFoodById(id)?.toDomain()

    override suspend fun getFoodByServerId(serverId: Long): FoodItem? =
        foodDao.getFoodByServerId(serverId)?.toDomain()

    override suspend fun saveFood(food: FoodItem): Long {
        val entity = food.toEntity(updatedAtFallback = nowProvider())
        return if (food.id == 0L) {
            foodDao.insertFood(entity)
        } else {
            foodDao.updateFood(entity)
            food.id
        }
    }

    override suspend fun archiveFood(id: Long) {
        foodDao.archiveFood(id = id, updatedAt = nowProvider())
    }

    override suspend fun getPendingUploadFoods(): List<FoodItem> =
        foodDao.getPendingUploadFoods().map { it.toDomain() }
}
