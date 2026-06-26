package de.htw.mealscore.ui.screens.home

import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.testutil.MainDispatcherRule
import de.htw.mealscore.ui.FakeSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsCurrentGoal() = runTest {
        val settingsRepository = FakeSettingsRepository(initialGoal = UserGoal.HIGH_PROTEIN)
        val viewModel = HomeViewModel(settingsRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(UserGoal.HIGH_PROTEIN, viewModel.uiState.value.currentGoal)
    }
}
