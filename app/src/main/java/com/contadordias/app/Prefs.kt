package com.contadordias.app

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Guarda la fecha de inicio del contador. Los días se calculan siempre a partir de ella. */
object Prefs {
    private const val FILE = "contador"
    private const val KEY_START = "start_epoch_day"
    private const val KEY_LOCK_NOTIFICATION = "lock_notification"

    private fun sp(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun startDate(context: Context): LocalDate {
        val prefs = sp(context)
        if (!prefs.contains(KEY_START)) {
            setStartDate(context, LocalDate.now())
        }
        return LocalDate.ofEpochDay(prefs.getLong(KEY_START, LocalDate.now().toEpochDay()))
    }

    fun setStartDate(context: Context, date: LocalDate) {
        sp(context).edit().putLong(KEY_START, date.toEpochDay()).apply()
    }

    /** Días transcurridos desde la fecha de inicio (nunca negativo). */
    fun days(context: Context): Int {
        val elapsed = ChronoUnit.DAYS.between(startDate(context), LocalDate.now())
        return elapsed.coerceAtLeast(0L).toInt()
    }

    fun reset(context: Context) = setStartDate(context, LocalDate.now())

    fun isLockNotificationEnabled(context: Context): Boolean =
        sp(context).getBoolean(KEY_LOCK_NOTIFICATION, false)

    fun setLockNotificationEnabled(context: Context, enabled: Boolean) {
        sp(context).edit().putBoolean(KEY_LOCK_NOTIFICATION, enabled).apply()
    }
}
