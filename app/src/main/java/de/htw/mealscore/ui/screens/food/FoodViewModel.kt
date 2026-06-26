package de.htw.mealscore.ui.screens.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.repository.FoodRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodUiState(
    val foods: List<FoodItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: FoodCategory? = null,
    val errorMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FoodViewModel(
    private val foodRepository: FoodRepository,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<FoodCategory?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val foods = combine(searchQuery, selectedCategory) { query, category -> query.trim() to category }
        .flatMapLatest { (query, category) ->
            when {
                query.isNotBlank() -> foodRepository.searchFoods(query)
                category != null -> foodRepository.filterFoodsByCategory(category)
                else -> foodRepository.observeActiveFoods()
            }
        }

    val uiState: StateFlow<FoodUiState> =
        combine(foods, searchQuery, selectedCategory, errorMessage) { foods, query, category, error ->
            FoodUiState(
                foods = foods,
                searchQuery = query,
                selectedCategory = category,
                errorMessage = error,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FoodUiState(),
        )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: FoodCategory?) {
        selectedCategory.value = category
    }

    fun saveFood(
        name: String,
        category: FoodCategory,
        kcalPer100g: Double,
        proteinPer100g: Double,
        carbsPer100g: Double,
        fatPer100g: Double,
        fiberPer100g: Double,
        isPublic: Boolean,
        existingFood: FoodItem? = null,
    ) {
        viewModelScope.launch {
            runCatching {
                val syncStatus = if (isPublic) SyncStatus.PENDING_UPLOAD else SyncStatus.LOCAL_ONLY
                foodRepository.saveFood(
                    FoodItem(
                        id = existingFood?.id ?: 0,
                        serverId = existingFood?.serverId,
                        ownerDeviceId = existingFood?.ownerDeviceId,
                        name = name.trim(),
                        category = category,
                        kcalPer100g = kcalPer100g,
                        proteinPer100g = proteinPer100g,
                        carbsPer100g = carbsPer100g,
                        fatPer100g = fatPer100g,
                        fiberPer100g = fiberPer100g,
                        tags = existingFood?.tags ?: emptyList(),
                        sourceType = if (existingFood?.sourceType == FoodSourceType.PREDEFINED) {
                            FoodSourceType.PREDEFINED
                        } else {
                            FoodSourceType.USER_CREATED
                        },
                        isUserCreated = existingFood?.isUserCreated ?: true,
                        isPublic = isPublic,
                        isArchived = existingFood?.isArchived ?: false,
                        syncStatus = syncStatus,
                        updatedAt = nowProvider(),
                        deletedAt = existingFood?.deletedAt,
                    ),
                )
            }.onFailure { error ->
                errorMessage.update { error.message ?: "Lebensmittel konnte nicht gespeichert werden." }
            }.onSuccess {
                errorMessage.value = null
            }
        }
    }

    fun archiveFood(id: Long) {
        viewModelScope.launch {
            runCatching { foodRepository.archiveFood(id) }
                .onFailure { error ->
                    errorMessage.value = error.message ?: "Lebensmittel konnte nicht archiviert werden."
                }
        }
    }
}
