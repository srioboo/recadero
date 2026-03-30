package org.sirantar.recadero.modelo.db

import androidx.room.TypeConverter
import java.util.Date

// Helper class for Room type conversion (e.g., Date, BigDecimal)
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromString(value: String?): java.math.BigDecimal? = value?.let { java.math.BigDecimal(it) }

    @TypeConverter
    fun toString(bigDecimal: java.math.BigDecimal?): String? = bigDecimal?.toString()
}
