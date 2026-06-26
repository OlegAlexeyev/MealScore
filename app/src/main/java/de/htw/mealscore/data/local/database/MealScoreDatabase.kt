package de.htw.mealscore.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import de.htw.mealscore.data.local.dao.FoodDao
import de.htw.mealscore.data.local.dao.MealDao
import de.htw.mealscore.data.local.entity.FoodItemEntity
import de.htw.mealscore.data.local.entity.MealEntity
import de.htw.mealscore.data.local.entity.MealIngredientEntity

@Database(
    entities = [
        FoodItemEntity::class,
        MealEntity::class,
        MealIngredientEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(MealScoreTypeConverters::class)
abstract class MealScoreDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao

    abstract fun mealDao(): MealDao

    companion object {
        private const val DATABASE_NAME = "mealscore.db"

        @Volatile
        private var instance: MealScoreDatabase? = null

        fun getInstance(context: Context): MealScoreDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MealScoreDatabase::class.java,
                    DATABASE_NAME,
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { instance = it }
            }
    }
}
