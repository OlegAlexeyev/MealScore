package de.htw.mealscore.ui.screens.food

import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.testutil.MainDispatcherRule
import de.htw.mealscore.ui.FakeFoodRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FoodViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsFoods() = runTest {
        val viewModel = FoodViewModel(FakeFoodRepository(listOf(food("Apfel"), food("Banane"))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(listOf("Apfel", "Banane"), viewModel.uiState.value.foods.map { it.name })
    }

    @Test
    fun searchQueryUpdatesUiState() = runTest {
        val viewModel = FoodViewModel(FakeFoodRepository(listOf(food("Apfel"), food("Brokkoli"))))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.updateSearchQuery("bro")
        advanceUntilIdle()

        assertEquals("bro", viewModel.uiState.value.searchQuery)
        assertEquals(listOf("Brokkoli"), viewModel.uiState.value.foods.map { it.name })
    }

    @Test
    fun categoryFilterUpdatesUiState() = runTest {
        val viewModel = FoodViewModel(
            FakeFoodRepository(
                listOf(
                    food("Apfel", FoodCategory.FRUIT),
                    food("Brokkoli", FoodCategory.VEGETABLE),
                ),
            ),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.selectCategory(FoodCategory.VEGETABLE)
        advanceUntilIdle()

        assertEquals(FoodCategory.VEGETABLE, viewModel.uiState.value.selectedCategory)
        assertEquals(listOf("Brokkoli"), viewModel.uiState.value.foods.map { it.name })
    }

    @Test
    fun saveFoodCallsRepository() = runTest {
        val repository = FakeFoodRepository()
        val viewModel = FoodViewModel(repository, nowProvider = { 777L })

        viewModel.saveFood(
            name = "Tomate",
            category = FoodCategory.VEGETABLE,
            kcalPer100g = 18.0,
            proteinPer100g = 0.9,
            carbsPer100g = 3.9,
            fatPer100g = 0.2,
            fiberPer100g = 1.2,
            isPublic = true,
        )
        advanceUntilIdle()

        assertEquals(1, repository.savedFoods.size)
        assertEquals("Tomate", repository.savedFoods.first().name)
        assertEquals(SyncStatus.PENDING_UPLOAD, repository.savedFoods.first().syncStatus)
        assertEquals(777L, repository.savedFoods.first().updatedAt)
    }

    @Test
    fun archiveFoodCallsRepository() = runTest {
        val repository = FakeFoodRepository(listOf(food("Apfel").copy(id = 4L)))
        val viewModel = FoodViewModel(repository)

        viewModel.archiveFood(4L)
        advanceUntilIdle()

        assertEquals(listOf(4L), repository.archivedFoodIds)
    }

    private fun food(
        name: String,
        category: FoodCategory = FoodCategory.FRUIT,
    ): FoodItem =
        FoodItem(
            name = name,
            category = category,
            kcalPer100g = 50.0,
            proteinPer100g = 1.0,
            carbsPer100g = 10.0,
            fatPer100g = 1.0,
        )
}
