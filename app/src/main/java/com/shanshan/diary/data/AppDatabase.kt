package com.shanshan.diary.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

@Database(
    entities = [
        ProfileEntity::class,
        RecordEntity::class,
        SupplementEntity::class,
        SupplementLogEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ShanshanDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shanshan-diary.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE supplements ADD COLUMN timesJson TEXT NOT NULL DEFAULT '[]'",
                )
                database.execSQL(
                    "ALTER TABLE supplements ADD COLUMN createdEpochDay INTEGER NOT NULL DEFAULT 0",
                )
                database.execSQL(
                    """
                    UPDATE supplements
                    SET createdEpochDay = COALESCE(
                        (
                            SELECT MIN(epochDay)
                            FROM supplement_logs
                            WHERE supplementId = supplements.id
                        ),
                        ${LocalDate.now().toEpochDay()}
                    )
                    WHERE createdEpochDay = 0
                    """.trimIndent(),
                )
                database.execSQL(
                    """
                    CREATE TABLE supplement_logs_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        supplementId INTEGER NOT NULL,
                        epochDay INTEGER NOT NULL,
                        doseIndex INTEGER NOT NULL DEFAULT 0,
                        completed INTEGER NOT NULL,
                        completedAt INTEGER,
                        FOREIGN KEY(supplementId) REFERENCES supplements(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                database.execSQL(
                    """
                    INSERT INTO supplement_logs_new
                        (id, supplementId, epochDay, doseIndex, completed, completedAt)
                    SELECT id, supplementId, epochDay, 0, completed, completedAt
                    FROM supplement_logs
                    """.trimIndent(),
                )
                database.execSQL("DROP TABLE supplement_logs")
                database.execSQL(
                    "ALTER TABLE supplement_logs_new RENAME TO supplement_logs",
                )
                database.execSQL(
                    """
                    CREATE UNIQUE INDEX
                        index_supplement_logs_supplementId_epochDay_doseIndex
                    ON supplement_logs(supplementId, epochDay, doseIndex)
                    """.trimIndent(),
                )
            }
        }
    }
}
