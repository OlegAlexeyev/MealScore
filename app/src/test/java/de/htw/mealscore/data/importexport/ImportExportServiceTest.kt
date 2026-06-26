package de.htw.mealscore.data.importexport

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.repository.LocalFoodRepository
import de.htw.mealscore.data.repository.LocalMealRepository
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.MealIngredient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ImportExportServiceTest {

    private lateinit var database: MealScoreDatabase
    private lateinit var foodRepository: LocalFoodRepository
    private lateinit var mealRepository: LocalMealRepository
    private lateinit var service: ImportExportService

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        foodRepository = LocalFoodRepository(database.foodDao(), nowProvider = { 100L })
        mealRepository = LocalMealRepository(database, nowProvider = { 100L })
        service = ImportExportService(foodRepository, mealRepository, nowProvider = { 999L })
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exportFoodsToJsonContainsFoodsArray() = runTest {
        foodRepository.saveFood(food("Quark"))

        val json = service.exportFoodsToJson()

        assertTrue(json.contains("\"type\": \"foods\""))
        assertTrue(json.contains("\"foods\""))
        assertTrue(json.contains("\"name\": \"Quark\""))
    }

    @Test
    fun importFoodsFromExampleJsonStoresFood() = runTest {
        val result = service.importFoodsFromJson(exampleFoodJson("Beispiel-Linse"))
        val foods = foodRepository.observeActiveFoods().first()

        assertTrue(result.success)
        assertEquals(1, result.importedFoods)
        assertEquals("Beispiel-Linse", foods.single().name)
        assertEquals(FoodCategory.GRAIN, foods.single().category)
        assertEquals(FoodSourceType.USER_CREATED, foods.single().sourceType)
    }

    @Test
    fun exportMealsToJsonContainsMealAndIngredientSnapshot() = runTest {
        val foodId = foodRepository.saveFood(food("Reis"))
        val storedFood = requireNotNull(foodRepository.getFoodById(foodId))
        mealRepository.saveMeal(
            Meal(
                name = "Reis Bowl",
                category = MealCategory.LUNCH,
                ingredients = listOf(MealIngredient(foodItem = storedFood, amount = 150.0)),
            ),
        )

        val json = service.exportMealsToJson()

        assertTrue(json.contains("\"type\": \"meals\""))
        assertTrue(json.contains("\"name\": \"Reis Bowl\""))
        assertTrue(json.contains("\"foodSnapshot\""))
        assertTrue(json.contains("\"name\": \"Reis\""))
    }

    @Test
    fun importMealsFromExampleJsonStoresMealWithIngredient() = runTest {
        val result = service.importMealsFromJson(exampleMealJson())
        val meals = mealRepository.observeMeals().first()
        val foods = foodRepository.observeActiveFoods().first()

        assertTrue(result.success)
        assertEquals(1, result.importedMeals)
        assertEquals("Import Bowl", meals.single().name)
        assertEquals(1, meals.single().ingredients.size)
        assertEquals("Import Reis", meals.single().ingredients.single().foodItem.name)
        assertEquals(1, foods.size)
    }

    private fun food(name: String): FoodItem =
        FoodItem(
            name = name,
            category = FoodCategory.DAIRY,
            kcalPer100g = 68.0,
            proteinPer100g = 12.0,
            carbsPer100g = 4.0,
            fatPer100g = 0.2,
            tags = listOf("test"),
            sourceType = FoodSourceType.USER_CREATED,
            isUserCreated = true,
        )

    private fun exampleFoodJson(name: String): String =
        """
        {
          "schemaVersion": 1,
          "type": "foods",
          "foods": [
            {
              "serverId": null,
              "ownerDeviceId": "import-test",
              "name": "$name",
              "category": "GRAIN",
              "kcalPer100g": 116.0,
              "proteinPer100g": 9.0,
              "carbsPer100g": 20.0,
              "fatPer100g": 0.4,
              "fiberPer100g": 8.0,
              "tags": ["import"],
              "isPublic": false,
              "isArchived": false,
              "updatedAt": 0,
              "deletedAt": null
            }
          ]
        }
        """

    private fun exampleMealJson(): String =
        """
        {
          "schemaVersion": 1,
          "type": "meals",
          "meals": [
            {
              "serverId": null,
              "ownerDeviceId": "import-test",
              "name": "Import Bowl",
              "category": "LUNCH",
              "notes": "Importiert",
              "portions": 1,
              "lastScore": 8.0,
              "isPublic": false,
              "isArchived": false,
              "updatedAt": 0,
              "deletedAt": null,
              "ingredients": [
                {
                  "amount": 120.0,
                  "unit": "GRAM",
                  "foodServerId": null,
                  "foodSnapshot": {
                    "serverId": null,
                    "ownerDeviceId": "import-test",
                    "name": "Import Reis",
                    "category": "GRAIN",
                    "kcalPer100g": 130.0,
                    "proteinPer100g": 2.7,
                    "carbsPer100g": 28.0,
                    "fatPer100g": 0.3,
                    "fiberPer100g": 0.4,
                    "tags": ["import"],
                    "isPublic": false,
                    "isArchived": false,
                    "updatedAt": 0,
                    "deletedAt": null
                  }
                }
              ]
            }
          ]
        }
        """
}
