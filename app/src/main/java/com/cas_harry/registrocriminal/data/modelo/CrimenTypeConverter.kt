package com.cas_harry.registrocriminal.data.modelo

import androidx.room.TypeConverter
import java.util.Date
import java.util.UUID

class CrimenTypeConverter {
    @TypeConverter
    fun fromDate(fecha: Date): Long {
        return fecha.time
    }

    @TypeConverter
    fun toDate(miliseg: Long): Date {
        return Date(miliseg)
    }

    @TypeConverter
    fun fromUUID(uuid: UUID): String {
        return uuid.toString()
    }

    @TypeConverter
    fun toUUID(uuid: String): UUID {
        return UUID.fromString(uuid)
    }
}