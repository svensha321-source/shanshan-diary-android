package com.shanshan.diary

import android.app.Application
import com.shanshan.diary.data.AppDatabase
import com.shanshan.diary.data.DiaryRepository
import com.shanshan.diary.reminder.ReminderScheduler
import com.shanshan.diary.storage.BackupManager
import com.shanshan.diary.storage.PhotoStore

class ShanshanApplication : Application() {
    val database by lazy { AppDatabase.get(this) }
    val repository by lazy { DiaryRepository(database.dao()) }
    val photoStore by lazy { PhotoStore(this) }
    val reminderScheduler by lazy { ReminderScheduler(this) }
    val backupManager by lazy { BackupManager(this, database.dao()) }
}
