package com.shanshan.diary.data

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object RecordType {
    const val DIARY = "diary"
    const val FOOD = "food"
    const val WEIGHT = "weight"
    const val MOOD = "mood"
    const val SYMPTOM = "symptom"
    const val CHECKUP = "checkup"
    const val OTHER = "other"
}

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val motherName: String = "准妈妈",
    val babyName: String = "宝宝",
    val dueDateEpochDay: Long,
    val lastPeriodEpochDay: Long? = null,
    val setupMode: String = "due_date",
    val onboardingCompleted: Boolean = true,
)

@Entity(tableName = "records", indices = [Index("timestamp"), Index("type")])
data class RecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val timestamp: Long,
    val title: String,
    val content: String = "",
    val value: Double? = null,
    val unit: String? = null,
    val photoPathsJson: String = "[]",
    val tagsJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "supplements")
data class SupplementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val hour: Int,
    val minute: Int,
    val cycle: String = "每天",
    val note: String = "",
    val enabled: Boolean = true,
    val icon: String = "pill",
    @ColumnInfo(defaultValue = "'[]'") val timesJson: String = "[]",
    @ColumnInfo(defaultValue = "0") val createdEpochDay: Long = 0,
)

@Entity(
    tableName = "supplement_logs",
    foreignKeys = [
        ForeignKey(
            entity = SupplementEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplementId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["supplementId", "epochDay", "doseIndex"], unique = true)],
)
data class SupplementLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplementId: Long,
    val epochDay: Long,
    @ColumnInfo(defaultValue = "0") val doseIndex: Int = 0,
    val completed: Boolean,
    val completedAt: Long? = null,
)

data class SupplementToday(
    val supplement: SupplementEntity,
    val doseIndex: Int,
    val hour: Int,
    val minute: Int,
    val completed: Boolean,
)

data class DoseTime(val hour: Int, val minute: Int) : Comparable<DoseTime> {
    val minutesOfDay: Int get() = hour * 60 + minute
    val label: String get() = "%02d:%02d".format(hour, minute)

    override fun compareTo(other: DoseTime): Int = minutesOfDay.compareTo(other.minutesOfDay)
}
