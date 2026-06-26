package de.htw.mealscore

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import de.htw.mealscore.data.importexport.ImportExportService
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.data.local.seed.SeedDataImporter
import de.htw.mealscore.data.repository.LocalFoodRepository
import de.htw.mealscore.data.repository.LocalMealRepository
import de.htw.mealscore.data.repository.RemoteSyncRepository
import de.htw.mealscore.data.repository.SharedPreferencesSettingsRepository
import de.htw.mealscore.domain.repository.FoodRepository
import de.htw.mealscore.domain.repository.MealRepository
import de.htw.mealscore.domain.repository.SettingsRepository
import de.htw.mealscore.domain.repository.SyncRepository
import de.htw.mealscore.ui.screens.food.FoodViewModel
import de.htw.mealscore.ui.screens.home.HomeViewModel
import de.htw.mealscore.ui.screens.meal.MealCreateViewModel
import de.htw.mealscore.ui.screens.meal.MealViewModel
import de.htw.mealscore.ui.screens.settings.SettingsViewModel

class MealScoreAppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext

    val database: MealScoreDatabase = MealScoreDatabase.getInstance(appContext)
    val seedDataImporter: SeedDataImporter = SeedDataImporter()

    val foodRepository: FoodRepository = LocalFoodRepository(database.foodDao())
    val mealRepository: MealRepository = LocalMealRepository(database)
    val settingsRepository: SettingsRepository = SharedPreferencesSettingsRepository(appContext)
    val syncRepository: SyncRepository = RemoteSyncRepository(foodRepository, mealRepository, settingsRepository)
    val importExportService: ImportExportService = ImportExportService(foodRepository, mealRepository)

    fun homeViewModelFactory(): ViewModelProvider.Factory =
        factory { HomeViewModel(settingsRepository) }

    fun foodViewModelFactory(): ViewModelProvider.Factory =
        factory { FoodViewModel(foodRepository) }

    fun mealViewModelFactory(): ViewModelProvider.Factory =
        factory { MealViewModel(mealRepository) }

    fun mealCreateViewModelFactory(): ViewModelProvider.Factory =
        factory { MealCreateViewModel(mealRepository, settingsRepository) }

    fun settingsViewModelFactory(): ViewModelProvider.Factory =
        factory { SettingsViewModel(settingsRepository, syncRepository, importExportService) }

    private inline fun <reified T : ViewModel> factory(crossinline creator: () -> T): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
                require(modelClass.isAssignableFrom(T::class.java)) {
                    "Unbekannte ViewModel-Klasse: ${modelClass.name}"
                }
                return creator() as VM
            }
        }
}
