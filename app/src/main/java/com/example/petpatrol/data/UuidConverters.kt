package com.example.petpatrol.data

import androidx.room.TypeConverter
import java.util.UUID

/** UUID converters for Room. Keep this (and delete any duplicate Converters class). */
class UuidConverters {
    @TypeConverter fun fromUuid(uuid: UUID?): String? = uuid?.toString()
    @TypeConverter fun toUuid(uuidString: String?): UUID? = uuidString?.let(UUID::fromString)
}
