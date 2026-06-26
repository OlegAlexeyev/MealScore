package de.htw.mealscore.ui.screens.meal

import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.testutil.MainDispatcherRule
import de.htw.mealscore.ui.FakeMealRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MealViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsMeals() = runTest {
        val viewModel = MealViewModel(FakeMealRepository(listOf(meal("Hafer-Bowl"), meal("Pasta"))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(listOf("Hafer-Bowl", "Pasta"), viewModel.uiState.value.meals.map { it.name })
    }

    @Test
    fun searchQueryUpdatesUiState() = runTest {
        val viewModel = MealViewModel(FakeMealRepository(listOf(meal("Hafer-Bowl"), meal("Pasta"))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.updateSearchQuery("pasta")
        advanceUntilIdle()

        assertEquals(listOf("Pasta"), viewModel.uiState.value.meals.map { it.name })
    }

    @Test
    fun categoryFilterUpdatesUiState() = runTest {
        val viewModel = MealViewModel(
            FakeMealRepository(
                listOf(
                    meal("Hafer-Bowl", MealCategory.BREAKFAST),
                    meal("Pasta", MealCategory.DINNER),
                ),
            ),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.selectCategory(MealCategory.DINNER)
        advanceUntilIdle()

        assertEquals(listOf("Pasta"), viewModel.uiState.value.meals.map { it.name })
    }

    @Test
    fun archiveMealCallsRepository() = runTest {
        val repository = FakeMealRepository(listOf(meal("Pasta").copy(id = 3L)))
        val viewModel = MealViewModel(repository)

        viewModel.archiveMeal(3L)
        advanceUntilIdle()

        assertEquals(listOf(3L), repository.archivedMealIds)
    }

    private fun meal(
        name: String,
        category: MealCategory = MealCategory.LUNCH,
    ): Meal =
        Meal(name = name, category = category)
}
