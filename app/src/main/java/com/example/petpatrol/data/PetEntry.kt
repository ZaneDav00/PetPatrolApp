package com.example.petpatrol.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/** Entity representing a pet sighting record. */
@Entity(tableName = "pet_entries")
data class PetEntry(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var title: String = "",
    var address: String = "",
    var date: Long = System.currentTimeMillis(), // epoch millis
    var species: String = "Dog",                 // Dog | Cat | Bird | Other
    var breed: String = "",
    var markings: String = "",
    var status: String = "Seen",                 // Seen | Found | Returned
    var latitude: Double? = null,
    var longitude: Double? = null,
    var photoUri: String? = null
)
