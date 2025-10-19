package com.example.petpatrol.data

import android.content.Context
import androidx.room.*

/** Room database; uses UUID converters and exposes PetDao. */
@Database(entities = [PetEntry::class], version = 1, exportSchema = false)
@TypeConverters(UuidConverters::class)
abstract class PetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao

    companion object {
        @Volatile private var INSTANCE: PetDatabase? = null
        fun get(ctx: Context): PetDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                ctx.applicationContext,
                PetDatabase::class.java,
                "petpatrol.db"
            ).build().also { INSTANCE = it }
        }
    }
}
