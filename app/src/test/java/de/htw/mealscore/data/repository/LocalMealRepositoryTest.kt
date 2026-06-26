package de.htw.mealscore.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.data.mapper.toDomain
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LocalMealRepositoryTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var repository: LocalMealRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalMealRepository(database, nowProvider = { 123L })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saveMealWithIngredients() = runBlocking {
        val food = insertFood("Reis")
        val mealId = repository.saveMeal(
            Meal(
                name = "Reisgericht",
                category = MealCategory.LUNCH,
                ingredients = listOf(MealIngredient(foodItem = food, amount = 150.0)),
            ),
        )

        val stored = requireNotNull(repository.getMealById(mealId))

        assertEquals("Reisgericht", stored.name)
        assertEquals(1, stored.ingredients.size)
        assertEquals("Reis", stored.ingredients.first().foodItem.name)
    }

    @Test
    fun observeMealsLoadsIngredients() = runBlocking {
        val food = insertFood("Brokkoli")
        repository.saveMeal(
            Meal(
                name = "Brokkoli Bowl",
                category = MealCategory.LUNCH,
                ingredients = listOf(MealIngredient(foodItem = food, amount = 120.0)),
            ),
        )

        val meals = repository.observeMeals().first()

        assertEquals(1, meals.size)
        assertEquals("Brokkoli", meals.first().ingredients.first().foodItem.name)
    }

    @Test
    fun archiveOwnMeal() = runBlocking {
        val mealId = repository.saveMeal(Meal(name = "Archivieren", category = MealCategory.LUNCH))

        repository.archiveMeal(mealId)

        assertTrue(repository.observeMeals().first().isEmpty())
    }

    @Test
    fun saveEvaluationScoreWithMeal() = runBlocking {
        val mealId = repository.saveMeal(
            Meal(
                name = "Bewertet",
                category = MealCategory.DINNER,
                lastScore = 8.4,
            ),
        )

        val stored = requireNotNull(repository.getMealById(mealId))

        assertEquals(8.4, stored.lastScore ?: 0.0, 0.001)
    }

    @Test
    fun publicMealGetsPendingUploadStatus() = runBlocking {
        repository.saveMeal(
            Meal(
                name = "Public Meal",
                category = MealCategory.LUNCH,
                isPublic = true,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            ),
        )

        val pending = repository.getPendingUploadMeals()

        assertEquals(1, pending.size)
        assertEquals("Public Meal", pending.first().name)
    }

    private suspend fun insertFood(name: String) =
        database.foodDao()
            .insertFood(
                FoodItemEntity(
                    name = name,
                    category = FoodCategory.GRAIN,
                    kcalPer100g = 130.0,
                    proteinPer100g = 2.7,
                    carbsPer100g = 28.0,
                    fatPer100g = 0.3,
                    fiberPer100g = 0.4,
                    updatedAt = 1L,
                ),
            )
            .let { id -> requireNotNull(database.foodDao().getFoodById(id)).toDomain() }
}
