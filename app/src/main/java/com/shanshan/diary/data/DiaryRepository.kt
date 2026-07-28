package com.shanshan.diary.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.DayOfWeek

class DiaryRepository(private val dao: ShanshanDao) {
    val profile: Flow<ProfileEntity?> = dao.observeProfile()
    val records: Flow<List<RecordEntity>> = dao.observeRecords()
    val supplements: Flow<List<SupplementEntity>> = dao.observeSupplements()

    fun todaySupplements(): Flow<List<SupplementToday>> {
        val day = LocalDate.now().toEpochDay()
        return combine(supplements, dao.observeLogsForDay(day)) { supplements, logs ->
            val date = LocalDate.ofEpochDay(day)
            supplements
                .filter { it.isScheduledOn(date) }
                .flatMap { supplement ->
                    supplement.doseTimes().mapIndexed { index, time ->
                        SupplementToday(
                            supplement = supplement,
                            doseIndex = index,
                            hour = time.hour,
                            minute = time.minute,
                            completed = logs.firstOrNull {
                                it.supplementId == supplement.id && it.doseIndex == index
                            }?.completed == true,
                        )
                    }
                }
                .sortedBy { it.hour * 60 + it.minute }
        }
    }

    suspend fun saveProfile(profile: ProfileEntity) = dao.saveProfile(profile)
    suspend fun saveRecord(record: RecordEntity): Long = dao.saveRecord(record)
    suspend fun deleteRecord(id: Long) = dao.deleteRecord(id)
    suspend fun getRecord(id: Long) = dao.getRecord(id)
    suspend fun saveSupplement(supplement: SupplementEntity): Long = dao.saveSupplement(supplement)
    suspend fun deleteSupplement(id: Long) = dao.deleteSupplement(id)
    suspend fun getSupplement(id: Long) = dao.getSupplement(id)
    suspend fun allSupplements() = dao.getAllSupplements()

    suspend fun setSupplementCompleted(
        supplementId: Long,
        epochDay: Long,
        doseIndex: Int,
        completed: Boolean,
    ) {
        dao.saveLog(
            SupplementLogEntity(
                supplementId = supplementId,
                epochDay = epochDay,
                doseIndex = doseIndex,
                completed = completed,
                completedAt = if (completed) System.currentTimeMillis() else null,
            ),
        )
    }
}

fun SupplementEntity.isScheduledOn(date: LocalDate): Boolean {
    if (!enabled || date.toEpochDay() < createdEpochDay) return false
    return when (cycle) {
        "工作日" -> date.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
        "周末" -> date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
        else -> true
    }
}
