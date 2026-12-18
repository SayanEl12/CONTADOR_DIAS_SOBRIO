package com.contadordias.app

import android.app.Activity
import android.app.AlertDialog

object Dialogs {
    /**
     * Pide confirmación y, si se acepta, reinicia el contador a 0 (hoy).
     * [onFinished] se llama siempre al cerrar el diálogo (acepte o cancele).
     */
    fun confirmReset(activity: Activity, onFinished: () -> Unit) {
        val days = Prefs.days(activity)
        AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle(R.string.reset_title)
            .setMessage(activity.getString(R.string.reset_message, days))
            .setPositiveButton(R.string.reset_confirm) { _, _ ->
                Prefs.reset(activity)
                Updater.updateAll(activity)
            }
            .setNegativeButton(R.string.cancel, null)
            .setOnDismissListener { onFinished() }
            .show()
    }
}
