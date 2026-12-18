package com.contadordias.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.ZoneId

/** Refresca widget + notificación y programa la próxima actualización a medianoche. */
object Updater {
    const val ACTION_REFRESH = "com.contadordias.app.REFRESH"

    fun updateAll(context: Context) {
        val app = context.applicationContext
        CounterWidget.refresh(app)
        if (Prefs.isLockNotificationEnabled(app)) {
            LockNotification.show(app)
        } else {
            LockNotification.cancel(app)
        }
        scheduleMidnight(app)
    }

    fun scheduleMidnight(context: Context) {
        val app = context.applicationContext
        val alarmManager = app.getSystemService(AlarmManager::class.java) ?: return
        val nextMidnight = LocalDate.now()
            .plusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli() + 2_000L

        val intent = Intent(app, RefreshReceiver::class.java).setAction(ACTION_REFRESH)
        val pending = PendingIntent.getBroadcast(
            app, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Alarma inexacta: no requiere permisos especiales y basta para cambiar de día.
        alarmManager.set(AlarmManager.RTC_WAKEUP, nextMidnight, pending)
    }
}

/** Se dispara a medianoche, al reiniciar el teléfono y al cambiar hora, fecha o zona horaria. */
class RefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Updater.updateAll(context)
    }
}
