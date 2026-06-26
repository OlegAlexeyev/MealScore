package de.htw.mealscore.domain.repository

import de.htw.mealscore.domain.model.SyncResult

interface SyncRepository {
    suspend fun syncNow(): SyncResult
}
