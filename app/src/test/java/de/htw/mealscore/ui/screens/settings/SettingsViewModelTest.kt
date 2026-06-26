package de.htw.mealscore.ui.screens.settings

import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.testutil.MainDispatcherRule
import de.htw.mealscore.ui.FakeSettingsRepository
import de.htw.mealscore.ui.FakeSyncRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsCurrentGoal() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository(UserGoal.MUSCLE_GAIN), FakeSyncRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(UserGoal.MUSCLE_GAIN, viewModel.uiState.value.currentGoal)
    }

    @Test
    fun changesCurrentGoal() = runTest {
        val settingsRepository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(settingsRepository, FakeSyncRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.changeGoal(UserGoal.WEIGHT_LOSS)
        advanceUntilIdle()

        assertEquals(UserGoal.WEIGHT_LOSS, settingsRepository.currentGoal.value)
        assertEquals(UserGoal.WEIGHT_LOSS, viewModel.uiState.value.currentGoal)
    }

    @Test
    fun syncButtonTriggersSync() = runTest {
        val syncRepository = FakeSyncRepository()
        val settingsRepository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(settingsRepository, syncRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.syncNow()
        advanceUntilIdle()

        assertEquals(1, syncRepository.callCount)
        assertTrue(settingsRepository.lastSyncAt.value > 0)
        assertEquals("Sync erfolgreich", viewModel.uiState.value.syncMessage)
    }

    @Test
    fun storesServerBaseUrl() = runTest {
        val settingsRepository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(settingsRepository, FakeSyncRepository())

        viewModel.updateServerBaseUrl("http://192.168.0.10:8080")
        advanceUntilIdle()

        assertEquals("http://192.168.0.10:8080", settingsRepository.serverBaseUrl.value)
    }
}
