package de.htw.mealscore.data.remote

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RemoteApiClientTest {

    private lateinit var server: MockWebServer
    private lateinit var api: RemoteApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = RetrofitClient.createApi(server.url("/").toString())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun getHealthParsesServerResponse() = runTest {
        server.enqueue(
            jsonResponse(
                """
                {
                  "status": "UP",
                  "service": "mealscore-server",
                  "timestamp": "2026-06-26T12:00:00Z"
                }
                """,
            ),
        )

        val response = api.getHealth()

        assertEquals("UP", response.status)
        assertEquals("mealscore-server", response.service)
        assertEquals("/api/health", server.takeRequest().path)
    }

    @Test
    fun getFoodsParsesJson() = runTest {
        server.enqueue(
            jsonResponse(
                """
                [
                  {
                    "serverId": 7,
                    "ownerDeviceId": "server-device",
                    "name": "Reis",
                    "category": "GRAIN",
                    "kcalPer100g": 130.0,
                    "proteinPer100g": 2.7,
                    "carbsPer100g": 28.0,
                    "fatPer100g": 0.3,
                    "fiberPer100g": 0.4,
                    "tags": ["basis"],
                    "isPublic": true,
                    "isArchived": false,
                    "updatedAt": 1234,
                    "deletedAt": null
                  }
                ]
                """,
            ),
        )

        val foods = api.getFoods(updatedSince = 1000)
        val food = foods.first().toDomain()

        assertEquals(1, foods.size)
        assertEquals("/api/foods?updatedSince=1000", server.takeRequest().path)
        assertEquals(7L, food.serverId)
        assertEquals("Reis", food.name)
        assertEquals(FoodCategory.GRAIN, food.category)
        assertEquals(FoodSourceType.REMOTE_SHARED, food.sourceType)
    }

    @Test
    fun postFoodSendsCorrectJson() = runTest {
        server.enqueue(
            jsonResponse(
                """
                {
                  "serverId": 11,
                  "ownerDeviceId": "device-1",
                  "name": "Quark",
                  "category": "DAIRY",
                  "kcalPer100g": 68.0,
                  "proteinPer100g": 12.0,
                  "carbsPer100g": 4.0,
                  "fatPer100g": 0.2,
                  "fiberPer100g": 0.0,
                  "tags": ["protein"],
                  "isPublic": true,
                  "isArchived": false,
                  "updatedAt": 2000,
                  "deletedAt": null
                }
                """,
            ),
        )
        val localFood = FoodItem(
            name = "Quark",
            category = FoodCategory.DAIRY,
            kcalPer100g = 68.0,
            proteinPer100g = 12.0,
            carbsPer100g = 4.0,
            fatPer100g = 0.2,
            tags = listOf("protein"),
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
            isPublic = true,
        )

        val response = api.postFood(localFood.toDto(ownerDeviceIdFallback = "device-1"))
        val request = server.takeRequest()
        val requestBody = request.body.readUtf8()

        assertEquals("/api/foods", request.path)
        assertEquals("POST", request.method)
        assertTrue(requestBody.contains("\"ownerDeviceId\":\"device-1\""))
        assertTrue(requestBody.contains("\"category\":\"DAIRY\""))
        assertEquals(11L, response.serverId)
    }

    @Test
    fun getSyncParsesFoodsAndMeals() = runTest {
        server.enqueue(
            jsonResponse(
                """
                {
                  "foods": [],
                  "meals": [
                    {
                      "serverId": 5,
                      "ownerDeviceId": "server-device",
                      "name": "Bowl",
                      "category": "LUNCH",
                      "notes": "Test",
                      "portions": 1,
                      "lastScore": 8.4,
                      "isPublic": true,
                      "isArchived": false,
                      "updatedAt": 3000,
                      "deletedAt": null,
                      "ingredients": []
                    }
                  ],
                  "serverTime": 4000
                }
                """,
            ),
        )

        val sync = api.getSync(updatedSince = 2500)

        assertEquals("/api/sync?updatedSince=2500", server.takeRequest().path)
        assertEquals(0, sync.foods.size)
        assertEquals("Bowl", sync.meals.first().name)
        assertEquals(4000L, sync.serverTime)
    }

    private fun jsonResponse(body: String): MockResponse =
        MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(body.trimIndent())
}
