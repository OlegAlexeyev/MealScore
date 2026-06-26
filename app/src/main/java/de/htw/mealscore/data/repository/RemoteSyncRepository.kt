package de.htw.mealscore.data.repository

import de.htw.mealscore.data.remote.RemoteApi
import de.htw.mealscore.data.remote.RetrofitClient
import de.htw.mealscore.data.remote.dto.FoodDto
import de.htw.mealscore.data.remote.dto.MealIngredientDto
import de.htw.mealscore.data.remote.toDomain
import de.htw.mealscore.data.remote.toDto
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.SyncResult
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UnitType
import de.htw.mealscore.domain.repository.FoodRepository
import de.htw.mealscore.domain.repository.MealRepository
import de.htw.mealscore.domain.repository.SettingsRepository
import de.htw.mealscore.domain.repository.SyncRepository
import kotlinx.coroutines.flow.first

class RemoteSyncRepository(
    private val foodRepository: FoodRepository,
    private val mealRepository: MealRepository,
    private val settingsRepository: SettingsRepository,
    private val apiFactory: (String) -> RemoteApi = RetrofitClient::createApi,
) : SyncRepository {

    override suspend fun syncNow(): SyncResult =
        runCatching {
            val baseUrl = settingsRepository.serverBaseUrl.first()
            val deviceId = settingsRepository.deviceId.first()
            val lastSyncAt = settingsRepository.lastSyncAt.first()
            val api = apiFactory(baseUrl)

            val uploadedFoods = uploadPendingFoods(api, deviceId)
            val uploadedMeals = uploadPendingMeals(api, deviceId)

            val syncDto = api.getSync(updatedSince = lastSyncAt)
            val downloadedFoods = syncDto.foods.count { upsertRemoteFood(it) != null }
            val downloadedMeals = syncDto.meals.count { mealDto ->
                val serverId = mealDto.serverId ?: return@count false
                val existingMeal = mealRepository.getMealByServerId(serverId)
                val ingredients = mealDto.ingredients.mapNotNull { resolveRemoteIngredient(it) }
                mealRepository.saveMeal(
                    mealDto.toDomain(localId = existingMeal?.id ?: 0L).copy(
                        ingredients = ingredients,
                        isUserCreated = existingMeal?.isUserCreated ?: false,
                        syncStatus = SyncStatus.SYNCED,
                    ),
                )
                true
            }

            settingsRepository.setLastSyncAt(syncDto.serverTime)

            SyncResult(
                success = true,
                message = "Synchronisation erfolgreich: $uploadedFoods Lebensmittel und $uploadedMeals Gerichte hochgeladen, $downloadedFoods Lebensmittel und $downloadedMeals Gerichte geladen.",
                uploadedFoods = uploadedFoods,
                uploadedMeals = uploadedMeals,
                downloadedFoods = downloadedFoods,
                downloadedMeals = downloadedMeals,
            )
        }.getOrElse { error ->
            SyncResult(
                success = false,
                message = "Synchronisation fehlgeschlagen: ${error.message ?: "Server nicht erreichbar."}",
            )
        }

    private suspend fun uploadPendingFoods(api: RemoteApi, deviceId: String): Int {
        val pendingFoods = foodRepository.getPendingUploadFoods()
        pendingFoods.forEach { food ->
            val savedDto = if (food.serverId == null) {
                api.postFood(food.toDto(ownerDeviceIdFallback = deviceId))
            } else {
                api.putFood(food.serverId, food.toDto(ownerDeviceIdFallback = deviceId))
            }
            foodRepository.saveFood(
                food.copy(
                    serverId = savedDto.serverId,
                    ownerDeviceId = savedDto.ownerDeviceId ?: food.ownerDeviceId ?: deviceId,
                    isPublic = savedDto.isPublic,
                    isArchived = savedDto.isArchived,
                    syncStatus = SyncStatus.SYNCED,
                    updatedAt = savedDto.updatedAt,
                    deletedAt = savedDto.deletedAt,
                ),
            )
        }
        return pendingFoods.size
    }

    private suspend fun uploadPendingMeals(api: RemoteApi, deviceId: String): Int {
        val pendingMeals = mealRepository.getPendingUploadMeals()
        pendingMeals.forEach { meal ->
            val savedDto = if (meal.serverId == null) {
                api.postMeal(meal.toDto(ownerDeviceIdFallback = deviceId))
            } else {
                api.putMeal(meal.serverId, meal.toDto(ownerDeviceIdFallback = deviceId))
            }
            mealRepository.saveMeal(
                meal.copy(
                    serverId = savedDto.serverId,
                    ownerDeviceId = savedDto.ownerDeviceId ?: meal.ownerDeviceId ?: deviceId,
                    isPublic = savedDto.isPublic,
                    isArchived = savedDto.isArchived,
                    syncStatus = SyncStatus.SYNCED,
                    updatedAt = savedDto.updatedAt,
                    deletedAt = savedDto.deletedAt,
                    lastScore = savedDto.lastScore,
                ),
            )
        }
        return pendingMeals.size
    }

    private suspend fun upsertRemoteFood(dto: FoodDto): FoodItem? {
        val serverId = dto.serverId ?: return null
        val existingFood = foodRepository.getFoodByServerId(serverId)
        val food = dto.toDomain(
            localId = existingFood?.id ?: 0L,
            sourceType = existingFood?.sourceType ?: FoodSourceType.REMOTE_SHARED,
            isUserCreated = existingFood?.isUserCreated ?: false,
            syncStatus = SyncStatus.SYNCED,
        )
        val localId = foodRepository.saveFood(food)
        return foodRepository.getFoodById(localId)
    }

    private suspend fun resolveRemoteIngredient(dto: MealIngredientDto): MealIngredient? {
        val existingFood = dto.foodServerId?.let { foodRepository.getFoodByServerId(it) }
        val food = existingFood ?: dto.foodSnapshot?.let { upsertRemoteFood(it) } ?: return null

        return MealIngredient(
            foodItem = food,
            amount = dto.amount,
            unit = runCatching { UnitType.valueOf(dto.unit) }.getOrDefault(UnitType.GRAM),
        )
    }
}
