package de.htw.mealscore.data.local.seed

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import de.htw.mealscore.data.local.database.MealScoreDatabase
import de.htw.mealscore.domain.model.FoodCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SeedDataImporterTest {

    private lateinit var context: Context
    private lateinit var database: MealScoreDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MealScoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun readSeedFoodsReadsTwentyFoods() {
        val foods = SeedDataImporter(nowProvider = { 123L }).readSeedFoods(context)

        assertEquals(20, foods.size)
        assertEquals("Apfel", foods.first().name)
        assertEquals(FoodCategory.FRUIT, foods.first().category)
        assertEquals(123L, foods.first().updatedAt)
    }

    @Test
    fun importInitialFoodsIfEmptyImportsOnlyOnce() = runBlocking {
        val importer = SeedDataImporter(nowProvider = { 123L })

        val firstImportCount = importer.importInitialFoodsIfEmpty(context, database)
        val secondImportCount = importer.importInitialFoodsIfEmpty(context, database)

        assertEquals(20, firstImportCount)
        assertEquals(0, secondImportCount)
        assertEquals(20, database.foodDao().countFoods())
        assertEquals("Apfel", database.foodDao().searchFoods("Apfel").first().single().name)
    }
}
