package de.htw.mealscore.ui.screens.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.repository.MealRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MealUiState(
    val meals: List<Meal> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: MealCategory? = null,
    val errorMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MealViewModel(
    private val mealRepository: MealRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<MealCategory?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val meals = combine(searchQuery, selectedCategory) { query, category -> query.trim() to category }
        .flatMapLatest { (query, category) ->
            when {
                query.isNotBlank() -> mealRepository.searchMeals(query)
                category != null -> mealRepository.filterMeals(category)
                else -> mealRepository.observeMeals()
            }
        }

    val uiState: StateFlow<MealUiState> =
        combine(meals, searchQuery, selectedCategory, errorMessage) { meals, query, category, error ->
            MealUiState(
                meals = meals,
                searchQuery = query,
                selectedCategory = category,
                errorMessage = error,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MealUiState(),
        )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: MealCategory?) {
        selectedCategory.value = category
    }

    fun archiveMeal(id: Long) {
        viewModelScope.launch {
            runCatching { mealRepository.archiveMeal(id) }
                .onFailure { error -> errorMessage.value = error.message ?: "Gericht konnte nicht archiviert werden." }
        }
    }

    fun saveMeal(
        meal: Meal,
        name: String,
        category: MealCategory,
        notes: String,
        isPublic: Boolean,
    ) {
        viewModelScope.launch {
            runCatching {
                mealRepository.saveMeal(
                    meal.copy(
                        name = name.trim(),
                        category = category,
                        notes = notes,
                        isPublic = isPublic,
                        syncStatus = if (isPublic) SyncStatus.PENDING_UPLOAD else SyncStatus.LOCAL_ONLY,
                        updatedAt = System.currentTimeMillis(),
                    ),
                )
            }.onFailure { error ->
                errorMessage.value = error.message ?: "Gericht konnte nicht gespeichert werden."
            }.onSuccess {
                errorMessage.value = null
            }
        }
    }
}
