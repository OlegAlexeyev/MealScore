package de.htw.mealscore.domain.model

data class NutritionValues(
    val kcal: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0,
) {
    init {
        require(kcal >= 0) { "Kalorien dürfen nicht negativ sein." }
        require(protein >= 0) { "Proteine dürfen nicht negativ sein." }
        require(carbs >= 0) { "Kohlenhydrate dürfen nicht negativ sein." }
        require(fat >= 0) { "Fette dürfen nicht negativ sein." }
        require(fiber >= 0) { "Ballaststoffe dürfen nicht negativ sein." }
    }

    operator fun plus(other: NutritionValues): NutritionValues =
        NutritionValues(
            kcal = kcal + other.kcal,
            protein = protein + other.protein,
            carbs = carbs + other.carbs,
            fat = fat + other.fat,
            fiber = fiber + other.fiber,
        )

    fun dividedBy(divisor: Int): NutritionValues {
        require(divisor > 0) { "Teiler muss größer als 0 sein." }
        return NutritionValues(
            kcal = kcal / divisor,
            protein = protein / divisor,
            carbs = carbs / divisor,
            fat = fat / divisor,
            fiber = fiber / divisor,
        )
    }
}
