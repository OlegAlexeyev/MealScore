package de.htw.mealscore.ui

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncResult
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.domain.repository.FoodRepository
import de.htw.mealscore.domain.repository.MealRepository
import de.htw.mealscore.domain.repository.SettingsRepository
import de.htw.mealscore.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeFoodRepository(
    initialFoods: List<FoodItem> = emptyList(),
) : FoodRepository {
    private val foods = MutableStateFlow(initialFoods)
    val savedFoods = mutableListOf<FoodItem>()
    val archivedFoodIds = mutableListOf<Long>()

    override fun observeActiveFoods(): Flow<List<FoodItem>> = foods

    override fun searchFoods(query: String): Flow<List<FoodItem>> =
        foods.map { list -> list.filter { it.name.contains(query, ignoreCase = true) } }

    override fun filterFoodsByCategory(category: FoodCategory): Flow<List<FoodItem>> =
        foods.map { list -> list.filter { it.category == category } }

    override suspend fun getFoodById(id: Long): FoodItem? = foods.value.firstOrNull { it.id == id }

    override suspend fun getFoodByServerId(serverId: Long): FoodItem? =
        foods.value.firstOrNull { it.serverId == serverId }

    override suspend fun saveFood(food: FoodItem): Long {
        val saved = food.copy(id = food.id.takeIf { it > 0 } ?: (foods.value.size + 1L))
        savedFoods += saved
        foods.value = foods.value.filterNot { it.id == saved.id } + saved
        return saved.id
    }

    override suspend fun archiveFood(id: Long) {
        archivedFoodIds += id
        foods.value = foods.value.filterNot { it.id == id }
    }

    override suspend fun getPendingUploadFoods(): List<FoodItem> = foods.value.filter { it.isPublic }
}

class FakeMealRepository(
    initialMeals: List<Meal> = emptyList(),
) : MealRepository {
    private val meals = MutableStateFlow(initialMeals)
    val savedMeals = mutableListOf<Meal>()
    val archivedMealIds = mutableListOf<Long>()

    override fun observeMeals(): Flow<List<Meal>> = meals

    override fun searchMeals(query: String): Flow<List<Meal>> =
        meals.map { list -> list.filter { it.name.contains(query, ignoreCase = true) } }

    override fun filterMeals(category: MealCategory): Flow<List<Meal>> =
        meals.map { list -> list.filter { it.category == category } }

    override suspend fun getMealById(id: Long): Meal? = meals.value.firstOrNull { it.id == id }

    override suspend fun getMealByServerId(serverId: Long): Meal? =
        meals.value.firstOrNull { it.serverId == serverId }

    override suspend fun saveMeal(meal: Meal): Long {
        val saved = meal.copy(id = meal.id.takeIf { it > 0 } ?: (meals.value.size + 1L))
        savedMeals += saved
        meals.value = meals.value.filterNot { it.id == saved.id } + saved
        return saved.id
    }

    override suspend fun archiveMeal(id: Long) {
        archivedMealIds += id
        meals.value = meals.value.filterNot { it.id == id }
    }

    override suspend fun getPendingUploadMeals(): List<Meal> = meals.value.filter { it.isPublic }
}

class FakeSettingsRepository(
    initialGoal: UserGoal = UserGoal.BALANCED,
) : SettingsRepository {
    override val deviceId = MutableStateFlow("test-device")
    override val currentGoal = MutableStateFlow(initialGoal)
    override val lastSyncAt = MutableStateFlow(0L)
    override val serverBaseUrl = MutableStateFlow("http://10.0.2.2:8080")

    override suspend fun setCurrentGoal(goal: UserGoal) {
        currentGoal.value = goal
    }

    override suspend fun setLastSyncAt(timestamp: Long) {
        lastSyncAt.value = timestamp
    }

    override suspend fun setServerBaseUrl(baseUrl: String) {
        serverBaseUrl.value = baseUrl
    }
}

class FakeSyncRepository(
    private val result: SyncResult = SyncResult(success = true, message = "Sync erfolgreich"),
) : SyncRepository {
    var callCount = 0

    override suspend fun syncNow(): SyncResult {
        callCount++
        return result
    }
}
