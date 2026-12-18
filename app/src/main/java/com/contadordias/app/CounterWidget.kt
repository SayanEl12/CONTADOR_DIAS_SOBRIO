package com.contadordias.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CounterWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetManager.updateAppWidget(appWidgetIds, build(context))
        Updater.scheduleMidnight(context)
    }

    override fun onEnabled(context: Context) {
        Updater.scheduleMidnight(context)
    }

    companion object {
        /** Redibuja todos los widgets del contador que haya en la pantalla de inicio. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CounterWidget::class.java))
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, build(context))
        }

        private fun build(context: Context): RemoteViews {
            val days = Prefs.days(context)
            val views = RemoteViews(context.packageName, R.layout.widget_counter)

            Renderer.bindNumber(views, days)
            views.setTextViewText(R.id.tv_label, Renderer.label(context, days))

            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

            // Tocar el botón de reinicio abre un diálogo de confirmación.
            val resetIntent = Intent(context, ResetActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            views.setOnClickPendingIntent(
                R.id.btn_reset,
                PendingIntent.getActivity(context, 1, resetIntent, flags)
            )

            // Tocar el resto del widget abre la app.
            val openIntent = Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(context, 2, openIntent, flags)
            )

            return views
        }
    }
}
