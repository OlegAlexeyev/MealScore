package de.htw.mealscore.ui.screens.meal

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.testutil.MainDispatcherRule
import de.htw.mealscore.ui.FakeMealRepository
import de.htw.mealscore.ui.FakeSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MealCreateViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun addIngredientToDraftMeal() = runTest {
        val viewModel = viewModel()

        viewModel.addIngredient(food(), amount = 100.0)

        assertEquals(1, viewModel.uiState.value.ingredients.size)
        assertEquals(100.0, viewModel.uiState.value.ingredients.first().amount, 0.001)
    }

    @Test
    fun updateIngredientAmount() = runTest {
        val viewModel = viewModel()
        viewModel.addIngredient(food(), amount = 100.0)

        viewModel.updateIngredientAmount(index = 0, amount = 150.0)

        assertEquals(150.0, viewModel.uiState.value.ingredients.first().amount, 0.001)
    }

    @Test
    fun removeIngredient() = runTest {
        val viewModel = viewModel()
        viewModel.addIngredient(food(), amount = 100.0)

        viewModel.removeIngredient(index = 0)

        assertEquals(0, viewModel.uiState.value.ingredients.size)
    }

    @Test
    fun evaluateDraftMeal() = runTest {
        val viewModel = viewModel(settingsRepository = FakeSettingsRepository(UserGoal.BALANCED))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        viewModel.updateName("Testgericht")
        viewModel.updateCategory(MealCategory.LUNCH)
        viewModel.addIngredient(food(), amount = 150.0)

        viewModel.evaluateDraftMeal()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.evaluationResult)
    }

    @Test
    fun saveDraftMealLocally() = runTest {
        val repository = FakeMealRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Testgericht")
        viewModel.addIngredient(food(), amount = 100.0)

        viewModel.saveDraftMealLocally()
        advanceUntilIdle()

        assertEquals(1, repository.savedMeals.size)
        assertEquals(SyncStatus.LOCAL_ONLY, repository.savedMeals.first().syncStatus)
    }

    @Test
    fun saveDraftMealWithSyncFlag() = runTest {
        val repository = FakeMealRepository()
        val viewModel = viewModel(repository)
        viewModel.updateName("Syncgericht")
        viewModel.addIngredient(food(), amount = 100.0)

        viewModel.saveDraftMealWithSyncFlag()
        advanceUntilIdle()

        assertEquals(1, repository.savedMeals.size)
        assertEquals(SyncStatus.PENDING_UPLOAD, repository.savedMeals.first().syncStatus)
    }

    private fun viewModel(
        repository: FakeMealRepository = FakeMealRepository(),
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
    ): MealCreateViewModel =
        MealCreateViewModel(
            mealRepository = repository,
            settingsRepository = settingsRepository,
        )

    private fun food(): FoodItem =
        FoodItem(
            id = 1L,
            name = "Reis",
            category = FoodCategory.GRAIN,
            kcalPer100g = 130.0,
            proteinPer100g = 2.7,
            carbsPer100g = 28.0,
            fatPer100g = 0.3,
            fiberPer100g = 0.4,
        )
}
