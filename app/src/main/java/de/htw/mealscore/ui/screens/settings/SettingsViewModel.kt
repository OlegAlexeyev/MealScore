package de.htw.mealscore.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.htw.mealscore.data.importexport.ImportExportService
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.domain.repository.SettingsRepository
import de.htw.mealscore.domain.repository.SyncRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val currentGoal: UserGoal = UserGoal.BALANCED,
    val lastSyncAt: Long = 0L,
    val serverBaseUrl: String = "http://10.0.2.2:8080",
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val importExportJson: String = "",
    val importExportMessage: String? = null,
    val isImportExportBusy: Boolean = false,
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val syncRepository: SyncRepository,
    private val importExportService: ImportExportService? = null,
) : ViewModel() {

    private val syncState = MutableStateFlow(false to null as String?)
    private val importExportState = MutableStateFlow(ImportExportUiState())

    val uiState: StateFlow<SettingsUiState> =
        combine(
            settingsRepository.currentGoal,
            settingsRepository.lastSyncAt,
            settingsRepository.serverBaseUrl,
            syncState,
            importExportState,
        ) { goal, lastSyncAt, serverBaseUrl, sync, importExport ->
            SettingsUiState(
                currentGoal = goal,
                lastSyncAt = lastSyncAt,
                serverBaseUrl = serverBaseUrl,
                isSyncing = sync.first,
                syncMessage = sync.second,
                importExportJson = importExport.json,
                importExportMessage = importExport.message,
                isImportExportBusy = importExport.isBusy,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    fun changeGoal(goal: UserGoal) {
        viewModelScope.launch {
            settingsRepository.setCurrentGoal(goal)
        }
    }

    fun updateServerBaseUrl(baseUrl: String) {
        viewModelScope.launch {
            settingsRepository.setServerBaseUrl(baseUrl)
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            syncState.value = true to null
            val result = syncRepository.syncNow()
            if (result.success && settingsRepository.lastSyncAt.first() <= 0L) {
                settingsRepository.setLastSyncAt(System.currentTimeMillis())
            }
            syncState.value = false to result.message
        }
    }

    fun updateImportExportJson(json: String) {
        importExportState.value = importExportState.value.copy(json = json, message = null)
    }

    fun exportFoods() {
        runImportExportAction {
            val json = requireImportExportService().exportFoodsToJson()
            importExportState.value = ImportExportUiState(
                json = json,
                message = "Lebensmittel als JSON exportiert.",
                isBusy = false,
            )
        }
    }

    fun exportMeals() {
        runImportExportAction {
            val json = requireImportExportService().exportMealsToJson()
            importExportState.value = ImportExportUiState(
                json = json,
                message = "Gerichte als JSON exportiert.",
                isBusy = false,
            )
        }
    }

    fun importFoods() {
        runImportExportAction {
            val result = requireImportExportService().importFoodsFromJson(importExportState.value.json)
            importExportState.value = importExportState.value.copy(message = result.message, isBusy = false)
        }
    }

    fun importMeals() {
        runImportExportAction {
            val result = requireImportExportService().importMealsFromJson(importExportState.value.json)
            importExportState.value = importExportState.value.copy(message = result.message, isBusy = false)
        }
    }

    fun fillExampleFoodJson() {
        importExportState.value = ImportExportUiState(
            json = EXAMPLE_FOOD_JSON.trimIndent(),
            message = "Beispiel-JSON eingefügt. Du kannst es jetzt importieren.",
            isBusy = false,
        )
    }

    private fun runImportExportAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            importExportState.value = importExportState.value.copy(isBusy = true, message = null)
            runCatching { action() }
                .onFailure { error ->
                    importExportState.value = importExportState.value.copy(
                        isBusy = false,
                        message = error.message ?: "Import/Export konnte nicht ausgeführt werden.",
                    )
                }
        }
    }

    private fun requireImportExportService(): ImportExportService =
        requireNotNull(importExportService) { "Import/Export ist nicht verfügbar." }

    private data class ImportExportUiState(
        val json: String = "",
        val message: String? = null,
        val isBusy: Boolean = false,
    )

    private companion object {
        private val EXAMPLE_FOOD_JSON = """
            {
              "schemaVersion": 1,
              "type": "foods",
              "foods": [
                {
                  "serverId": null,
                  "ownerDeviceId": "example-import",
                  "name": "Beispiel-Linse",
                  "category": "GRAIN",
                  "kcalPer100g": 116.0,
                  "proteinPer100g": 9.0,
                  "carbsPer100g": 20.0,
                  "fatPer100g": 0.4,
                  "fiberPer100g": 8.0,
                  "tags": ["import", "beispiel"],
                  "isPublic": false,
                  "isArchived": false,
                  "updatedAt": 0,
                  "deletedAt": null
                }
              ]
            }
        """
    }
}
