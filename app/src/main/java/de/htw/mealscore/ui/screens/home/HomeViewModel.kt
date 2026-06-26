package de.htw.mealscore.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val currentGoal: UserGoal = UserGoal.BALANCED,
    val tipOfTheDay: String = DEFAULT_TIPS.first(),
) {
    companion object {
        val DEFAULT_TIPS = listOf(
            "Für mehr Vielfalt auf dem Teller: Kombiniere verschiedene Farben, um viele Nährstoffe abzudecken.",
            "Eine proteinreiche Zutat kann helfen, länger satt zu bleiben.",
            "Gemüse erhöht meist Ballaststoffe und Volumen, ohne viele Kalorien hinzuzufügen.",
        )
    }
}

class HomeViewModel(
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        settingsRepository.currentGoal
            .map { goal ->
                HomeUiState(
                    currentGoal = goal,
                    tipOfTheDay = HomeUiState.DEFAULT_TIPS[goal.ordinal % HomeUiState.DEFAULT_TIPS.size],
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeUiState(),
            )
}
