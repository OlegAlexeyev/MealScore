package de.htw.mealscore.data.local.database

import androidx.room.TypeConverter
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.domain.model.SyncStatus
import de.htw.mealscore.domain.model.UnitType

class MealScoreTypeConverters {

    @TypeConverter
    fun foodCategoryToString(value: FoodCategory): String = value.name

    @TypeConverter
    fun stringToFoodCategory(value: String): FoodCategory = FoodCategory.valueOf(value)

    @TypeConverter
    fun foodSourceTypeToString(value: FoodSourceType): String = value.name

    @TypeConverter
    fun stringToFoodSourceType(value: String): FoodSourceType = FoodSourceType.valueOf(value)

    @TypeConverter
    fun mealCategoryToString(value: MealCategory): String = value.name

    @TypeConverter
    fun stringToMealCategory(value: String): MealCategory = MealCategory.valueOf(value)

    @TypeConverter
    fun syncStatusToString(value: SyncStatus): String = value.name

    @TypeConverter
    fun stringToSyncStatus(value: String): SyncStatus = SyncStatus.valueOf(value)

    @TypeConverter
    fun unitTypeToString(value: UnitType): String = value.name

    @TypeConverter
    fun stringToUnitType(value: String): UnitType = UnitType.valueOf(value)

    @TypeConverter
    fun tagsToString(tags: List<String>): String =
        tags.joinToString(separator = TAG_SEPARATOR)

    @TypeConverter
    fun stringToTags(value: String): List<String> =
        if (value.isBlank()) {
            emptyList()
        } else {
            value.split(TAG_SEPARATOR).filter { it.isNotBlank() }
        }

    private companion object {
        private const val TAG_SEPARATOR = "\u001F"
    }
}
