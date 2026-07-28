package com.shanshan.diary.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.shanshan.diary.data.SupplementEntity
import com.shanshan.diary.data.doseTimes
import com.shanshan.diary.data.isScheduledOn
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(supplement: SupplementEntity) {
        cancel(supplement.id)
        if (!supplement.enabled || supplement.id == 0L) return
        supplement.doseTimes().forEachIndexed { index, time ->
            val now = LocalDateTime.now()
            var next = now
                .withHour(time.hour)
                .withMinute(time.minute)
                .withSecond(0)
                .withNano(0)
            while (!next.isAfter(now) || !supplement.isScheduledOn(next.toLocalDate())) {
                next = next.plusDays(1)
            }
            val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val pending = pendingIntent(supplement, index)
            if (Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            }
        }
    }

    fun cancel(id: Long) {
        repeat(MAX_DAILY_DOSES) { index ->
            val intent = Intent(context, ReminderReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                doseRequestCode(id, index),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pending != null) alarmManager.cancel(pending)
        }
    }

    private fun pendingIntent(supplement: SupplementEntity, doseIndex: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(ReminderReceiver.EXTRA_ID, supplement.id)
            .putExtra(ReminderReceiver.EXTRA_NAME, supplement.name)
            .putExtra(ReminderReceiver.EXTRA_DOSE_INDEX, doseIndex)
        return PendingIntent.getBroadcast(
            context,
            doseRequestCode(supplement.id, doseIndex),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val MAX_DAILY_DOSES = 8
    }
}

internal fun doseRequestCode(id: Long, doseIndex: Int): Int =
    ((id * ReminderScheduler.MAX_DAILY_DOSES + doseIndex) % Int.MAX_VALUE).toInt()
