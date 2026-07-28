package com.shanshan.diary.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.shanshan.diary.MainActivity
import com.shanshan.diary.R
import com.shanshan.diary.ShanshanApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0)
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val doseIndex = intent.getIntExtra(EXTRA_DOSE_INDEX, 0)
        createChannel(context)
        val open = PendingIntent.getActivity(
            context,
            doseRequestCode(id, doseIndex),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("该服用${name}啦")
            .setContentText("按时记录，守护你和宝宝的每一天")
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        if (
            android.os.Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context)
                .notify(doseRequestCode(id, doseIndex), notification)
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val app = context.applicationContext as ShanshanApplication
                app.repository.getSupplement(id)?.let(app.reminderScheduler::schedule)
            }
            pending.finish()
        }
    }

    private fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "补剂提醒",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "每日补剂服用提醒" },
        )
    }

    companion object {
        const val EXTRA_ID = "supplement_id"
        const val EXTRA_NAME = "supplement_name"
        const val EXTRA_DOSE_INDEX = "supplement_dose_index"
        private const val CHANNEL_ID = "supplement_reminders"
    }
}
