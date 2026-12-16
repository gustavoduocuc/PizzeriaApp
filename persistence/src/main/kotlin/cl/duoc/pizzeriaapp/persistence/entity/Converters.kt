package cl.duoc.pizzeriaapp.persistence.entity

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

/**
 * Conversiones de tipos que Room no guarda por sí solo. Los enums se guardan por nombre (Room lo hace sin
 * conversor); aquí van las fechas, la hora y las colecciones.
 */
class Converters {

    @TypeConverter
    fun dateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun epochDayToDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun timeToSecondOfDay(time: LocalTime?): Int? = time?.toSecondOfDay()

    @TypeConverter
    fun secondOfDayToTime(seconds: Int?): LocalTime? = seconds?.let { LocalTime.ofSecondOfDay(it.toLong()) }

    /** Ingredientes como `clave=cantidad;clave=cantidad`. */
    @TypeConverter
    fun mapToText(map: Map<String, Int>?): String? = map?.entries?.joinToString(";") { "${it.key}=${it.value}" }

    @TypeConverter
    fun textToMap(text: String?): Map<String, Int>? =
        text?.takeIf { it.isNotEmpty() }?.split(";")?.associate { entry ->
            val (key, value) = entry.split("=")
            key to value.toInt()
        } ?: text?.let { emptyMap() }

    /** Lista de ids como `1,2,3`. */
    @TypeConverter
    fun idsToText(ids: List<Long>?): String? = ids?.joinToString(",")

    @TypeConverter
    fun textToIds(text: String?): List<Long>? =
        text?.let { if (it.isEmpty()) emptyList() else it.split(",").map(String::toLong) }
}
