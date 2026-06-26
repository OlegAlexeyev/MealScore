package de.htw.mealscore.domain.model

data class SyncResult(
    val success: Boolean,
    val message: String,
    val uploadedFoods: Int = 0,
    val uploadedMeals: Int = 0,
    val downloadedFoods: Int = 0,
    val downloadedMeals: Int = 0,
)
