package de.htw.mealscore.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.remote.RetrofitClient
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.ui.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RemoteSyncRepositoryTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var foodRepository: LocalFoodRepository
    private lateinit var mealRepository: LocalMealRepository
    private lateinit var settingsRepository: FakeSettingsRepository
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        foodRepository = LocalFoodRepository(database.foodDao(), nowProvider = { 100L })
        mealRepository = LocalMealRepository(database, nowProvider = { 100L })
        settingsRepository = FakeSettingsRepository()
        server = MockWebServer()
        server.start()
        settingsRepository.serverBaseUrl.value = server.url("/").toString()
    }

    @After
    fun tearDown() {
        server.shutdown()
        database.close()
    }

    @Test
    fun pendingPublicFoodIsUploadedAndMarkedSynced() = runTest {
        foodRepository.saveFood(
            localFood(
                name = "Quark",
                isPublic = true,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            ),
        )
        server.enqueue(jsonResponse(foodJson(serverId = 10, name = "Quark", updatedAt = 2000)))
        server.enqueue(jsonResponse(syncJson(serverTime = 3000)))

        val result = repository().syncNow()
        val stored = foodRepository.observeActiveFoods().first().single()

        assertTrue(result.success)
        assertEquals(1, result.uploadedFoods)
        assertEquals(10L, stored.serverId)
        assertEquals(SyncStatus.SYNCED, stored.syncStatus)
        assertEquals("/api/foods", server.takeRequest().path)
        assertEquals("/api/sync?updatedSince=0", server.takeRequest().path)
        assertEquals(3000L, settingsRepository.lastSyncAt.value)
    }

    @Test
    fun serverFoodIsDownloaded() = runTest {
        server.enqueue(
            jsonResponse(
                syncJson(
                    serverTime = 4000,
                    foods = listOf(foodJson(serverId = 22, name = "Server Reis", updatedAt = 3500)),
                ),
            ),
        )

        val result = repository().syncNow()
        val foods = foodRepository.observeActiveFoods().first()

        assertTrue(result.success)
        assertEquals(1, result.downloadedFoods)
        assertEquals("Server Reis", foods.single().name)
        assertEquals(22L, foods.single().serverId)
        assertEquals(FoodSourceType.REMOTE_SHARED, foods.single().sourceType)
    }

    @Test
    fun downloadedFoodWithSameServerIdDoesNotCreateDuplicate() = runTest {
        foodRepository.saveFood(
            localFood(name = "Alter Name", serverId = 33, syncStatus = SyncStatus.SYNCED),
        )
        server.enqueue(
            jsonResponse(
                syncJson(
                    serverTime = 5000,
                    foods = listOf(foodJson(serverId = 33, name = "Neuer Name", updatedAt = 4500)),
                ),
            ),
        )

        val result = repository().syncNow()
        val foods = foodRepository.observeActiveFoods().first()

        assertTrue(result.success)
        assertEquals(1, foods.size)
        assertEquals("Neuer Name", foods.single().name)
        assertEquals(33L, foods.single().serverId)
    }

    @Test
    fun offlineErrorDoesNotDeleteLocalData() = runTest {
        foodRepository.saveFood(
            localFood(
                name = "Bleibt lokal",
                isPublic = true,
                syncStatus = SyncStatus.PENDING_UPLOAD,
            ),
        )
        server.shutdown()

        val result = repository().syncNow()
        val foods = foodRepository.observeActiveFoods().first()

        assertFalse(result.success)
        assertEquals(1, foods.size)
        assertEquals("Bleibt lokal", foods.single().name)
        assertEquals(SyncStatus.PENDING_UPLOAD, foods.single().syncStatus)
        assertEquals(0L, settingsRepository.lastSyncAt.value)
    }

    private fun repository(): RemoteSyncRepository =
        RemoteSyncRepository(
            foodRepository = foodRepository,
            mealRepository = mealRepository,
            settingsRepository = settingsRepository,
            apiFactory = RetrofitClient::createApi,
        )

    private fun localFood(
        name: String,
        serverId: Long? = null,
        isPublic: Boolean = false,
        syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    ): FoodItem =
        FoodItem(
            serverId = serverId,
            ownerDeviceId = "test-device",
            name = name,
            category = FoodCategory.DAIRY,
            kcalPer100g = 68.0,
            proteinPer100g = 12.0,
            carbsPer100g = 4.0,
            fatPer100g = 0.2,
            tags = listOf("test"),
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
            isPublic = isPublic,
            syncStatus = syncStatus,
        )

    private fun jsonResponse(body: String): MockResponse =
        MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(body.trimIndent())

    private fun syncJson(
        serverTime: Long,
        foods: List<String> = emptyList(),
        meals: List<String> = emptyList(),
    ): String =
        """
        {
          "foods": [${foods.joinToString(",")}],
          "meals": [${meals.joinToString(",")}],
          "serverTime": $serverTime
        }
        """

    private fun foodJson(serverId: Long, name: String, updatedAt: Long): String =
        """
        {
          "serverId": $serverId,
          "ownerDeviceId": "server-device",
          "name": "$name",
          "category": "DAIRY",
          "kcalPer100g": 68.0,
          "proteinPer100g": 12.0,
          "carbsPer100g": 4.0,
          "fatPer100g": 0.2,
          "fiberPer100g": 0.0,
          "tags": ["test"],
          "isPublic": true,
          "isArchived": false,
          "updatedAt": $updatedAt,
          "deletedAt": null
        }
        """
}
