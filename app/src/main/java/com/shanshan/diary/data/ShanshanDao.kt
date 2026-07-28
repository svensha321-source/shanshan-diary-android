package com.shanshan.diary.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShanshanDao {
    @Query("SELECT * FROM profiles WHERE id = 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    @Query("SELECT * FROM records ORDER BY timestamp DESC")
    fun observeRecords(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records ORDER BY timestamp DESC")
    suspend fun getAllRecords(): List<RecordEntity>

    @Query("SELECT * FROM records WHERE id = :id")
    suspend fun getRecord(id: Long): RecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRecord(record: RecordEntity): Long

    @Update
    suspend fun updateRecord(record: RecordEntity)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteRecord(id: Long)

    @Query("SELECT * FROM supplements ORDER BY hour, minute, id")
    fun observeSupplements(): Flow<List<SupplementEntity>>

    @Query("SELECT * FROM supplements ORDER BY hour, minute, id")
    suspend fun getAllSupplements(): List<SupplementEntity>

    @Query("SELECT * FROM supplements WHERE id = :id")
    suspend fun getSupplement(id: Long): SupplementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSupplement(supplement: SupplementEntity): Long

    @Query("DELETE FROM supplements WHERE id = :id")
    suspend fun deleteSupplement(id: Long)

    @Query("SELECT * FROM supplement_logs")
    suspend fun getAllLogs(): List<SupplementLogEntity>

    @Query("SELECT * FROM supplement_logs WHERE epochDay = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<SupplementLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLog(log: SupplementLogEntity)

    @Query("DELETE FROM supplement_logs")
    suspend fun deleteAllLogs()

    @Query("DELETE FROM records")
    suspend fun deleteAllRecords()

    @Query("DELETE FROM supplements")
    suspend fun deleteAllSupplements()

    @Query("DELETE FROM profiles")
    suspend fun deleteAllProfiles()

    @Transaction
    suspend fun replaceAll(
        profile: ProfileEntity?,
        records: List<RecordEntity>,
        supplements: List<SupplementEntity>,
        logs: List<SupplementLogEntity>,
    ) {
        deleteAllLogs()
        deleteAllRecords()
        deleteAllSupplements()
        deleteAllProfiles()
        profile?.let { saveProfile(it) }
        records.forEach { saveRecord(it) }
        supplements.forEach { saveSupplement(it) }
        logs.forEach { saveLog(it) }
    }
}
