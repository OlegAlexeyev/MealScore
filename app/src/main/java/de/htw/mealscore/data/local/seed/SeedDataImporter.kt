package de.htw.mealscore.data.local.seed

import android.content.Context
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.SyncStatus
import org.json.JSONArray

class SeedDataImporter(
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) {

    suspend fun importInitialFoodsIfEmpty(
        context: Context,
        database: MealScoreDatabase,
    ): Int {
        val foodDao = database.foodDao()
        if (foodDao.countFoods() > 0) return 0

        val foods = readSeedFoods(context)
        foodDao.insertFoods(foods)
        return foods.size
    }

    fun readSeedFoods(context: Context): List<FoodItemEntity> {
        val json = context.assets.open(SEED_FILE_NAME)
            .bufferedReader()
            .use { it.readText() }

        val updatedAt = nowProvider()
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            FoodItemEntity(
                name = item.getString("name"),
                category = FoodCategory.valueOf(item.getString("category")),
                kcalPer100g = item.getDouble("kcalPer100g"),
                proteinPer100g = item.getDouble("proteinPer100g"),
                carbsPer100g = item.getDouble("carbsPer100g"),
                fatPer100g = item.getDouble("fatPer100g"),
                fiberPer100g = item.optDouble("fiberPer100g", 0.0),
                tags = item.optJSONArray("tags").toStringList(),
                sourceType = FoodSourceType.PREDEFINED,
                isUserCreated = false,
                isPublic = false,
                isArchived = false,
                syncStatus = SyncStatus.LOCAL_ONLY,
                updatedAt = updatedAt,
            )
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { index -> getString(index) }
    }

    private companion object {
        private const val SEED_FILE_NAME = "seed_foods.json"
    }
}
