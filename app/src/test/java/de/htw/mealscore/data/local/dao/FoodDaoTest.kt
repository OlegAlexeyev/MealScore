package de.htw.mealscore.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FoodDaoTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var foodDao: FoodDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        foodDao = database.foodDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadFood() = runBlocking {
        val id = foodDao.insertFood(food(name = "Apfel"))

        val stored = foodDao.getFoodById(id)

        assertNotNull(stored)
        assertEquals("Apfel", stored?.name)
        assertEquals(FoodCategory.FRUIT, stored?.category)
    }

    @Test
    fun searchFoodByName() = runBlocking {
        foodDao.insertFoods(
            listOf(
                food(name = "Apfel"),
                food(name = "Banane"),
                food(name = "Brokkoli", category = FoodCategory.VEGETABLE),
            ),
        )

        val result = foodDao.searchFoods("bro").first()

        assertEquals(1, result.size)
        assertEquals("Brokkoli", result.first().name)
    }

    @Test
    fun filterFoodByCategory() = runBlocking {
        foodDao.insertFoods(
            listOf(
                food(name = "Apfel"),
                food(name = "Banane"),
                food(name = "Brokkoli", category = FoodCategory.VEGETABLE),
            ),
        )

        val result = foodDao.filterFoodsByCategory(FoodCategory.FRUIT).first()

        assertEquals(listOf("Apfel", "Banane"), result.map { it.name })
    }

    @Test
    fun updateFood() = runBlocking {
        val id = foodDao.insertFood(food(name = "Apfel", kcal = 52.0))
        val stored = requireNotNull(foodDao.getFoodById(id))

        foodDao.updateFood(stored.copy(kcalPer100g = 55.0, updatedAt = 2L))

        assertEquals(55.0, foodDao.getFoodById(id)?.kcalPer100g ?: 0.0, 0.001)
    }

    @Test
    fun archiveFood() = runBlocking {
        val id = foodDao.insertFood(food(name = "Apfel"))

        foodDao.archiveFood(id = id, updatedAt = 5L)

        val stored = requireNotNull(foodDao.getFoodById(id))
        assertTrue(stored.isArchived)
        assertEquals(5L, stored.deletedAt)
    }

    @Test
    fun getPendingUploadFoods() = runBlocking {
        foodDao.insertFoods(
            listOf(
                food(name = "Privat", isPublic = false, syncStatus = SyncStatus.PENDING_UPLOAD),
                food(name = "Bereit", isPublic = true, syncStatus = SyncStatus.PENDING_UPLOAD),
                food(name = "Synchronisiert", isPublic = true, syncStatus = SyncStatus.SYNCED),
            ),
        )

        val result = foodDao.getPendingUploadFoods()

        assertEquals(1, result.size)
        assertEquals("Bereit", result.first().name)
    }

    @Test
    fun findFoodByServerId() = runBlocking {
        foodDao.insertFood(food(name = "Remote Apfel", serverId = 42L))

        val stored = foodDao.getFoodByServerId(42L)

        assertEquals("Remote Apfel", stored?.name)
    }

    @Test
    fun doesNotReturnArchivedFoodsInActiveList() = runBlocking {
        val archivedId = foodDao.insertFood(food(name = "Archiviert"))
        foodDao.insertFood(food(name = "Aktiv"))
        foodDao.archiveFood(id = archivedId, updatedAt = 5L)

        val activeFoods = foodDao.observeActiveFoods().first()

        assertEquals(1, activeFoods.size)
        assertEquals("Aktiv", activeFoods.first().name)
        assertNull(activeFoods.find { it.name == "Archiviert" })
    }

    private fun food(
        name: String,
        category: FoodCategory = FoodCategory.FRUIT,
        kcal: Double = 52.0,
        serverId: Long? = null,
        isPublic: Boolean = false,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    ): FoodItemEntity =
        FoodItemEntity(
            serverId = serverId,
            name = name,
            category = category,
            kcalPer100g = kcal,
            proteinPer100g = 1.0,
            carbsPer100g = 10.0,
            fatPer100g = 1.0,
            fiberPer100g = 2.0,
            tags = listOf("Test"),
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
            isPublic = isPublic,
            syncStatus = syncStatus,
            updatedAt = 1L,
        )
}
