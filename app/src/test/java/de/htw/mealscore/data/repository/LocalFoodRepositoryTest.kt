package de.htw.mealscore.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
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
class LocalFoodRepositoryTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var repository: LocalFoodRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalFoodRepository(database.foodDao(), nowProvider = { 123L })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addFoodStoresLocalFood() = runBlocking {
        repository.saveFood(food(name = "Tomate", isPublic = false))

        val foods = repository.observeActiveFoods().first()

        assertEquals(1, foods.size)
        assertEquals("Tomate", foods.first().name)
        assertEquals(123L, foods.first().updatedAt)
    }

    @Test
    fun searchFoodsReturnsFilteredResults() = runBlocking {
        repository.saveFood(food(name = "Tomate", category = FoodCategory.VEGETABLE))
        repository.saveFood(food(name = "Apfel", category = FoodCategory.FRUIT))

        val result = repository.searchFoods("tom").first()

        assertEquals(listOf("Tomate"), result.map { it.name })
    }

    @Test
    fun archiveOwnFood() = runBlocking {
        val id = repository.saveFood(food(name = "Tomate"))

        repository.archiveFood(id)

        assertTrue(repository.observeActiveFoods().first().isEmpty())
    }

    @Test
    fun publicFoodGetsPendingUploadStatus() = runBlocking {
        repository.saveFood(
            food(
                name = "Geteilte Tomate",
                isPublic = true,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            ),
        )

        val pending = repository.getPendingUploadFoods()

        assertEquals(1, pending.size)
        assertEquals("Geteilte Tomate", pending.first().name)
    }

    private fun food(
        name: String,
        category: FoodCategory = FoodCategory.VEGETABLE,
        isPublic: Boolean = false,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    ): FoodItem =
        FoodItem(
            name = name,
            category = category,
            kcalPer100g = 18.0,
            proteinPer100g = 0.9,
            carbsPer100g = 3.9,
            fatPer100g = 0.2,
            fiberPer100g = 1.2,
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
            isPublic = isPublic,
            syncStatus = syncStatus,
        )
}
