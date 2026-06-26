package de.htw.mealscore.domain.model

data class Meal(
    val id: Long = 0,
    val serverId: Long? = null,
    val ownerDeviceId: String? = null,
    val name: String,
    val category: MealCategory = MealCategory.OTHER,
    val notes: String = "",
    val portions: Int = 1,
    val ingredients: List<MealIngredient> = emptyList(),
    val isUserCreated: Boolean = true,
    val isPublic: Boolean = false,
    val isArchived: Boolean = false,
    val lastScore: Double? = null,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val updatedAt: Long = 0,
    val deletedAt: Long? = null,
) {
    init {
        require(name.isNotBlank()) { "Gerichtsname darf nicht leer sein." }
        require(portions > 0) { "Portionszahl muss größer als 0 sein." }
        lastScore?.let { require(it in 0.0..10.0) { "Letzter Score muss zwischen 0 und 10 liegen." } }
    }
}
