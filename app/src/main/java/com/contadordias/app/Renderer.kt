package com.contadordias.app

import android.content.Context
import android.view.View
import android.widget.RemoteViews

/**
 * Lógica compartida entre el widget y la notificación.
 *
 * El número se dibuja en uno de 8 TextView superpuestos (tv_0..tv_7), cada uno con una
 * fuente distinta definida en el XML. Solo se muestra el que corresponde a los días actuales.
 * El orden de FONT_FAMILIES debe coincidir con android:fontFamily de cada tv_N en los layouts.
 */
object Renderer {
    /** Cada cuántos días cambia la fuente. */
    const val DAYS_PER_FONT = 10

    val FONT_IDS = intArrayOf(
        R.id.tv_0, R.id.tv_1, R.id.tv_2, R.id.tv_3,
        R.id.tv_4, R.id.tv_5, R.id.tv_6, R.id.tv_7
    )

    val FONT_FAMILIES = listOf(
        "sans-serif-thin",
        "sans-serif-light",
        "sans-serif",
        "sans-serif-medium",
        "sans-serif-condensed",
        "serif",
        "serif-monospace",
        "monospace"
    )

    val FONT_NAMES = listOf(
        "Thin", "Light", "Regular", "Medium",
        "Condensed", "Serif", "Serif mono", "Mono"
    )

    /** Días 0-9 -> fuente 0, 10-19 -> fuente 1, ... y vuelve a empezar tras la última. */
    fun fontIndex(days: Int): Int = (days / DAYS_PER_FONT) % FONT_IDS.size

    fun bindNumber(views: RemoteViews, days: Int) {
        val active = fontIndex(days)
        FONT_IDS.forEachIndexed { index, id ->
            if (index == active) {
                views.setTextViewText(id, days.toString())
                views.setViewVisibility(id, View.VISIBLE)
            } else {
                views.setViewVisibility(id, View.GONE)
            }
        }
    }

    fun label(context: Context, days: Int): String =
        context.getString(if (days == 1) R.string.day_singular else R.string.day_plural)
}
