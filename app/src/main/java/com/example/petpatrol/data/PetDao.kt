package com.example.petpatrol.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Room DAO for PetEntry operations. */
@Dao
interface PetDao {
    @Query("SELECT * FROM pet_entries ORDER BY date DESC")
    fun observeAll(): Flow<List<PetEntry>>

    @Query("SELECT * FROM pet_entries WHERE id = :id")
    fun observe(id: UUID): Flow<PetEntry?>

    @Query("SELECT * FROM pet_entries WHERE id = :id")
    suspend fun getById(id: UUID): PetEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: PetEntry)

    @Delete
    suspend fun delete(entry: PetEntry)
    
    @Query("DELETE FROM pet_entries WHERE id = :id")
    suspend fun deleteById(id: UUID)

}
