package de.htw.mealscore.data.importexport

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import de.htw.mealscore.data.remote.dto.FoodDto
import de.htw.mealscore.data.remote.dto.MealDto
import de.htw.mealscore.data.remote.dto.MealIngredientDto
import de.htw.mealscore.data.remote.toDomain
import de.htw.mealscore.data.remote.toDto
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UnitType
import de.htw.mealscore.domain.repository.FoodRepository
import de.htw.mealscore.domain.repository.MealRepository
import kotlinx.coroutines.flow.first

data class ImportExportResult(
    val success: Boolean,
    val message: String,
    val importedFoods: Int = 0,
    val importedMeals: Int = 0,
)

class ImportExportService(
    private val foodRepository: FoodRepository,
    private val mealRepository: MealRepository,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create(),
) {

    suspend fun exportFoodsToJson(): String {
        val foods = foodRepository.observeActiveFoods().first().map { it.toDto() }
        return gson.toJson(
            mapOf(
                "schemaVersion" to SCHEMA_VERSION,
                "type" to "foods",
                "exportedAt" to nowProvider(),
                "foods" to foods,
            ),
        )
    }

    suspend fun exportMealsToJson(): String {
        val meals = mealRepository.observeMeals().first().map { it.toDto() }
        return gson.toJson(
            mapOf(
                "schemaVersion" to SCHEMA_VERSION,
                "type" to "meals",
                "exportedAt" to nowProvider(),
                "meals" to meals,
            ),
        )
    }

    suspend fun importFoodsFromJson(json: String): ImportExportResult =
        runCatching {
            val foods = readFoodDtos(json)
            foods.forEach { dto -> upsertFood(dto) }
            ImportExportResult(
                success = true,
                importedFoods = foods.size,
                message = "${foods.size} Lebensmittel importiert.",
            )
        }.getOrElse { error ->
            ImportExportResult(
                success = false,
                message = "Lebensmittel-Import fehlgeschlagen: ${error.message ?: "Ungültiges JSON."}",
            )
        }

    suspend fun importMealsFromJson(json: String): ImportExportResult =
        runCatching {
            val meals = readMealDtos(json)
            meals.forEach { dto ->
                val serverId = dto.serverId
                val existingMeal = serverId?.let { mealRepository.getMealByServerId(it) }
                val ingredients = dto.ingredients.mapNotNull { resolveIngredient(it) }
                mealRepository.saveMeal(
                    dto.toDomain(
                        localId = existingMeal?.id ?: 0L,
                        syncStatus = if (serverId == null) SyncStatus.LOCAL_ONLY else SyncStatus.SYNCED,
                    ).copy(
                        ingredients = ingredients,
                        isUserCreated = existingMeal?.isUserCreated ?: true,
                        updatedAt = dto.updatedAt.takeIf { it > 0 } ?: nowProvider(),
                    ),
                )
            }
            ImportExportResult(
                success = true,
                importedMeals = meals.size,
                message = "${meals.size} Gerichte importiert.",
            )
        }.getOrElse { error ->
            ImportExportResult(
                success = false,
                message = "Gerichte-Import fehlgeschlagen: ${error.message ?: "Ungültiges JSON."}",
            )
        }

    private suspend fun resolveIngredient(dto: MealIngredientDto): MealIngredient? {
        val existingFood = dto.foodServerId?.let { foodRepository.getFoodByServerId(it) }
        val food = existingFood ?: dto.foodSnapshot?.let { upsertFood(it) } ?: return null
        return MealIngredient(
            foodItem = food,
            amount = dto.amount,
            unit = runCatching { UnitType.valueOf(dto.unit) }.getOrDefault(UnitType.GRAM),
        )
    }

    private suspend fun upsertFood(dto: FoodDto): FoodItem {
        val existingFood = dto.serverId?.let { foodRepository.getFoodByServerId(it) }
        val food = dto.toDomain(
            localId = existingFood?.id ?: 0L,
            sourceType = existingFood?.sourceType ?: FoodSourceType.USER_CREATED,
            isUserCreated = existingFood?.isUserCreated ?: true,
            syncStatus = if (dto.serverId == null) SyncStatus.LOCAL_ONLY else SyncStatus.SYNCED,
        ).copy(
            updatedAt = dto.updatedAt.takeIf { it > 0 } ?: nowProvider(),
        )
        val localId = foodRepository.saveFood(food)
        return foodRepository.getFoodById(localId) ?: food.copy(id = localId)
    }

    private fun readFoodDtos(json: String): List<FoodDto> =
        readArray(json, "foods").map { element -> gson.fromJson(element, FoodDto::class.java) }

    private fun readMealDtos(json: String): List<MealDto> =
        readArray(json, "meals").map { element -> gson.fromJson(element, MealDto::class.java) }

    private fun readArray(json: String, propertyName: String): JsonArray {
        require(json.isNotBlank()) { "JSON darf nicht leer sein." }
        val root = JsonParser.parseString(json)
        return when {
            root.isJsonArray -> root.asJsonArray
            root.isJsonObject -> root.asJsonObject.requiredArray(propertyName)
            else -> error("JSON muss ein Objekt oder Array sein.")
        }
    }

    private fun JsonObject.requiredArray(propertyName: String): JsonArray {
        val value = get(propertyName)
        require(value != null && value.isJsonArray) { "JSON-Feld '$propertyName' fehlt oder ist kein Array." }
        return value.asJsonArray
    }

    private companion object {
        private const val SCHEMA_VERSION = 1
    }
}
