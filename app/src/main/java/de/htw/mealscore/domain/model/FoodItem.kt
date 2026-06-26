package de.htw.mealscore.domain.model

data class FoodItem(
    val id: Long = 0,
    val serverId: Long? = null,
    val ownerDeviceId: String? = null,
    val name: String,
    val category: FoodCategory,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val tags: List<String> = emptyList(),
    val sourceType: FoodSourceType = FoodSourceType.PREDEFINED,
    val isUserCreated: Boolean = false,
    val isPublic: Boolean = false,
    val isArchived: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val updatedAt: Long = 0,
    val deletedAt: Long? = null,
) {
    init {
        require(name.isNotBlank()) { "Name darf nicht leer sein." }
        require(kcalPer100g >= 0) { "Kalorien dürfen nicht negativ sein." }
        require(proteinPer100g >= 0) { "Proteine dürfen nicht negativ sein." }
        require(carbsPer100g >= 0) { "Kohlenhydrate dürfen nicht negativ sein." }
        require(fatPer100g >= 0) { "Fette dürfen nicht negativ sein." }
        require(fiberPer100g >= 0) { "Ballaststoffe dürfen nicht negativ sein." }
    }
}
