package com.example.petpatrol.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Simple repository wrapper to keep UI unaware of Room details. */
class PetRepository(private val db: PetDatabase) {
    private val dao = db.petDao()

    fun entries(): Flow<List<PetEntry>> = dao.observeAll()
    fun entry(id: UUID): Flow<PetEntry?> = dao.observe(id)

    suspend fun get(id: UUID): PetEntry? = dao.getById(id)
    suspend fun save(e: PetEntry) = dao.upsert(e)



    suspend fun deleteById(id: UUID) = db.petDao().deleteById(id)

}
