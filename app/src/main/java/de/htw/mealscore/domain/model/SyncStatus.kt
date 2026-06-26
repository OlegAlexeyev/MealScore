package de.htw.mealscore.domain.model

enum class SyncStatus {
    LOCAL_ONLY,
    PENDING_UPLOAD,
    SYNCED,
    CONFLICT,
    ERROR,
}
