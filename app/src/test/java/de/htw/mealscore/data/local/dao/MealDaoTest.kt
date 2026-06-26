package de.htw.mealscore.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.data.local.entity.MealEntity
import de.htw.mealscore.data.local.entity.MealIngredientEntity
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MealDaoTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var foodDao: FoodDao
    private lateinit var mealDao: MealDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        foodDao = database.foodDao()
        mealDao = database.mealDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadMeal() = runBlocking {
        val id = mealDao.insertMeal(meal(name = "Hähnchen-Reis-Pfanne"))

        val stored = mealDao.getMealById(id)

        assertNotNull(stored)
        assertEquals("Hähnchen-Reis-Pfanne", stored?.name)
    }

    @Test
    fun insertMealWithIngredientsAndLoadMealWithIngredients() = runBlocking {
        val foodId = foodDao.insertFood(food(name = "Reis"))
        val mealId = mealDao.insertMeal(meal(name = "Reisgericht"))
        mealDao.insertIngredient(
            MealIngredientEntity(
                mealId = mealId,
                foodItemId = foodId,
                amount = 150.0,
            ),
        )

        val stored = mealDao.getMealWithIngredients(mealId)

        assertNotNull(stored)
        assertEquals("Reisgericht", stored?.meal?.name)
        assertEquals(1, stored?.ingredients?.size)
        assertEquals("Reis", stored?.ingredients?.first()?.foodItem?.name)
        assertEquals(150.0, stored?.ingredients?.first()?.ingredient?.amount ?: 0.0, 0.001)
    }

    @Test
    fun updateMeal() = runBlocking {
        val id = mealDao.insertMeal(meal(name = "Alt"))
        val stored = requireNotNull(mealDao.getMealById(id))

        mealDao.updateMeal(stored.copy(name = "Neu", updatedAt = 2L))

        assertEquals("Neu", mealDao.getMealById(id)?.name)
    }

    @Test
    fun archiveMeal() = runBlocking {
        val id = mealDao.insertMeal(meal(name = "Archivieren"))

        mealDao.archiveMeal(id = id, updatedAt = 8L)

        val stored = requireNotNull(mealDao.getMealById(id))
        assertTrue(stored.isArchived)
        assertEquals(8L, stored.deletedAt)
    }

    @Test
    fun getPendingUploadMeals() = runBlocking {
        mealDao.insertMeal(meal(name = "Privat", isPublic = false, syncStatus = SyncStatus.PENDING_UPLOAD))
        mealDao.insertMeal(meal(name = "Bereit", isPublic = true, syncStatus = SyncStatus.PENDING_UPLOAD))
        mealDao.insertMeal(meal(name = "Synchronisiert", isPublic = true, syncStatus = SyncStatus.SYNCED))

        val result = mealDao.getPendingUploadMeals()

        assertEquals(1, result.size)
        assertEquals("Bereit", result.first().name)
    }

    @Test
    fun findMealByServerId() = runBlocking {
        mealDao.insertMeal(meal(name = "Remote Gericht", serverId = 55L))

        val stored = mealDao.getMealByServerId(55L)

        assertEquals("Remote Gericht", stored?.name)
    }

    @Test
    fun deleteIngredientsForMeal() = runBlocking {
        val foodId = foodDao.insertFood(food(name = "Brokkoli"))
        val mealId = mealDao.insertMeal(meal(name = "Gemüse"))
        mealDao.insertIngredients(
            listOf(
                MealIngredientEntity(mealId = mealId, foodItemId = foodId, amount = 100.0),
                MealIngredientEntity(mealId = mealId, foodItemId = foodId, amount = 50.0),
            ),
        )

        mealDao.deleteIngredientsForMeal(mealId)

        val stored = requireNotNull(mealDao.getMealWithIngredients(mealId))
        assertEquals(0, stored.ingredients.size)
    }

    @Test
    fun searchAndFilterMeals() = runBlocking {
        mealDao.insertMeal(meal(name = "Hafer-Bowl", category = MealCategory.BREAKFAST))
        mealDao.insertMeal(meal(name = "Hähnchen-Reis-Pfanne", category = MealCategory.LUNCH))

        val searchResult = mealDao.searchMeals("reis").first()
        val filterResult = mealDao.filterMeals(MealCategory.BREAKFAST).first()

        assertEquals(listOf("Hähnchen-Reis-Pfanne"), searchResult.map { it.name })
        assertEquals(listOf("Hafer-Bowl"), filterResult.map { it.name })
    }

    private fun meal(
        name: String,
        category: MealCategory = MealCategory.LUNCH,
        serverId: Long? = null,
        isPublic: Boolean = false,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    ): MealEntity =
        MealEntity(
            serverId = serverId,
            name = name,
            category = category,
            notes = "Testnotiz",
            portions = 1,
            isUserCreated = true,
            isPublic = isPublic,
            syncStatus = syncStatus,
            updatedAt = 1L,
        )

    private fun food(name: String): FoodItemEntity =
        FoodItemEntity(
            name = name,
            category = FoodCategory.GRAIN,
            kcalPer100g = 100.0,
            proteinPer100g = 2.0,
            carbsPer100g = 20.0,
            fatPer100g = 1.0,
            fiberPer100g = 1.0,
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
            updatedAt = 1L,
        )
}
