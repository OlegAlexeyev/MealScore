package de.htw.mealscore.ui.screens.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.htw.mealscore.domain.evaluation.EvaluationEngine
import de.htw.mealscore.domain.model.EvaluationResult
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.MealIngredient
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UnitType
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.domain.repository.MealRepository
import de.htw.mealscore.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MealCreateUiState(
    val name: String = "",
    val category: MealCategory = MealCategory.OTHER,
    val portions: Int = 1,
    val ingredients: List<MealIngredient> = emptyList(),
    val evaluationResult: EvaluationResult? = null,
    val savedMealId: Long? = null,
    val errorMessage: String? = null,
)

class MealCreateViewModel(
    private val mealRepository: MealRepository,
    private val settingsRepository: SettingsRepository,
    private val evaluationEngine: EvaluationEngine = EvaluationEngine(),
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(MealCreateUiState())

    val uiState: StateFlow<MealCreateUiState> = mutableUiState.asStateFlow()

    fun updateName(name: String) {
        mutableUiState.update { it.copy(name = name, evaluationResult = null, errorMessage = null) }
    }

    fun updateCategory(category: MealCategory) {
        mutableUiState.update { it.copy(category = category, evaluationResult = null, errorMessage = null) }
    }

    fun updatePortions(portions: Int) {
        mutableUiState.update { it.copy(portions = portions, evaluationResult = null, errorMessage = null) }
    }

    fun addIngredient(foodItem: FoodItem, amount: Double) {
        mutableUiState.update { state ->
            state.copy(
                ingredients = state.ingredients + MealIngredient(
                    foodItem = foodItem,
                    amount = amount,
                    unit = UnitType.GRAM,
                ),
                evaluationResult = null,
                errorMessage = null,
            )
        }
    }

    fun updateIngredientAmount(index: Int, amount: Double) {
        mutableUiState.update { state ->
            if (index !in state.ingredients.indices) {
                state.copy(errorMessage = "Zutat konnte nicht gefunden werden.")
            } else {
                state.copy(
                    ingredients = state.ingredients.mapIndexed { currentIndex, ingredient ->
                        if (currentIndex == index) ingredient.copy(amount = amount) else ingredient
                    },
                    evaluationResult = null,
                    errorMessage = null,
                )
            }
        }
    }

    fun removeIngredient(index: Int) {
        mutableUiState.update { state ->
            if (index !in state.ingredients.indices) {
                state.copy(errorMessage = "Zutat konnte nicht gefunden werden.")
            } else {
                state.copy(
                    ingredients = state.ingredients.filterIndexed { currentIndex, _ -> currentIndex != index },
                    evaluationResult = null,
                    errorMessage = null,
                )
            }
        }
    }

    fun evaluateDraftMeal() {
        viewModelScope.launch {
            runCatching {
                val goal = settingsRepository.currentGoal.first()
                evaluationEngine.evaluateMeal(mutableUiState.value.toMeal(goal = goal), goal)
            }.onSuccess { result ->
                mutableUiState.update { it.copy(evaluationResult = result, errorMessage = null) }
            }.onFailure { error ->
                mutableUiState.update { it.copy(errorMessage = error.message ?: "Gericht konnte nicht bewertet werden.") }
            }
        }
    }

    fun saveDraftMealLocally() {
        saveDraftMeal(isPublic = false)
    }

    fun saveDraftMealWithSyncFlag() {
        saveDraftMeal(isPublic = true)
    }

    private fun saveDraftMeal(isPublic: Boolean) {
        val state = mutableUiState.value
        viewModelScope.launch {
            runCatching {
                val syncStatus = if (isPublic) SyncStatus.PENDING_UPLOAD else SyncStatus.LOCAL_ONLY
                val meal = state.toMeal(goal = settingsRepository.currentGoal.first()).copy(
                    isPublic = isPublic,
                    syncStatus = syncStatus,
                    lastScore = state.evaluationResult?.overallScore,
                    updatedAt = System.currentTimeMillis(),
                )
                mealRepository.saveMeal(meal)
            }.onSuccess { mealId ->
                mutableUiState.update { it.copy(savedMealId = mealId, errorMessage = null) }
            }.onFailure { error ->
                mutableUiState.update { it.copy(errorMessage = error.message ?: "Gericht konnte nicht gespeichert werden.") }
            }
        }
    }

    fun clearDraft() {
        mutableUiState.value = MealCreateUiState()
    }

    private fun MealCreateUiState.toMeal(goal: UserGoal): Meal =
        Meal(
            name = name.trim(),
            category = category,
            portions = portions,
            ingredients = ingredients,
            lastScore = evaluationResult?.overallScore,
            syncStatus = SyncStatus.LOCAL_ONLY,
            updatedAt = System.currentTimeMillis(),
        )
}
