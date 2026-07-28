package com.shanshan.diary.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.shanshan.diary.ShanshanApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (
            intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val app = context.applicationContext as ShanshanApplication
                app.repository.allSupplements()
                    .filter { it.enabled }
                    .forEach(app.reminderScheduler::schedule)
            }
            pending.finish()
        }
    }
}
