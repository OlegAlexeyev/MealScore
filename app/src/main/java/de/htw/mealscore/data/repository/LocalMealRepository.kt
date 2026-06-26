package de.htw.mealscore.data.repository

import androidx.room.withTransaction
import de.htw.mealscore.data.local.dao.MealDao
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.mapper.toDomain
import de.htw.mealscore.data.mapper.toEntity
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalMealRepository(
    private val database: MealScoreDatabase,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) : MealRepository {

    private val mealDao: MealDao = database.mealDao()

    override fun observeMeals(): Flow<List<Meal>> =
        mealDao.observeMealsWithIngredients().map { meals -> meals.map { it.toDomain() } }

    override fun searchMeals(query: String): Flow<List<Meal>> =
        mealDao.searchMealsWithIngredients(query).map { meals -> meals.map { it.toDomain() } }

    override fun filterMeals(category: MealCategory): Flow<List<Meal>> =
        mealDao.filterMealsWithIngredients(category).map { meals -> meals.map { it.toDomain() } }

    override suspend fun getMealById(id: Long): Meal? =
        mealDao.getMealWithIngredients(id)?.toDomain() ?: mealDao.getMealById(id)?.toDomain()

    override suspend fun getMealByServerId(serverId: Long): Meal? =
        mealDao.getMealWithIngredientsByServerId(serverId)?.toDomain() ?: mealDao.getMealByServerId(serverId)?.toDomain()

    override suspend fun saveMeal(meal: Meal): Long =
        database.withTransaction {
            val updatedAt = nowProvider()
            val mealId = if (meal.id == 0L) {
                mealDao.insertMeal(meal.toEntity(updatedAtFallback = updatedAt))
            } else {
                mealDao.updateMeal(meal.toEntity(updatedAtFallback = updatedAt))
                meal.id
            }

            mealDao.deleteIngredientsForMeal(mealId)
            mealDao.insertIngredients(meal.ingredients.map { it.toEntity(mealId) })
            mealId
        }

    override suspend fun archiveMeal(id: Long) {
        mealDao.archiveMeal(id = id, updatedAt = nowProvider())
    }

    override suspend fun getPendingUploadMeals(): List<Meal> =
        mealDao.getPendingUploadMeals().map { meal ->
            mealDao.getMealWithIngredients(meal.id)?.toDomain() ?: meal.toDomain()
        }
}
