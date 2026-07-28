package com.shanshan.diary.data

import org.json.JSONArray

fun List<String>.toJsonString(): String = JSONArray(this).toString()

fun String.toStringList(): List<String> = runCatching {
    val array = JSONArray(this)
    List(array.length()) { array.getString(it) }
}.getOrDefault(emptyList())

fun List<DoseTime>.toDoseTimesJson(): String =
    map { it.label }.toJsonString()

fun SupplementEntity.doseTimes(): List<DoseTime> {
    val parsed = timesJson.toStringList().mapNotNull { value ->
        val parts = value.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()
        val minute = parts.getOrNull(1)?.toIntOrNull()
        if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
            DoseTime(hour, minute)
        } else {
            null
        }
    }
    return (parsed.ifEmpty { listOf(DoseTime(hour, minute)) }).distinct().sorted()
}
