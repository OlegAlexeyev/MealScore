package de.htw.mealscore.domain.repository

import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    fun observeMeals(): Flow<List<Meal>>
    fun searchMeals(query: String): Flow<List<Meal>>
    fun filterMeals(category: MealCategory): Flow<List<Meal>>
    suspend fun getMealById(id: Long): Meal?
    suspend fun getMealByServerId(serverId: Long): Meal?
    suspend fun saveMeal(meal: Meal): Long
    suspend fun archiveMeal(id: Long)
    suspend fun getPendingUploadMeals(): List<Meal>
}
