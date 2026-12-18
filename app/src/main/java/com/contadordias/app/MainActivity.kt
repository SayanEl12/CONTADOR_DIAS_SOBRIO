package com.contadordias.app

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.CompoundButton
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class MainActivity : Activity() {

    private lateinit var tvDays: TextView
    private lateinit var tvLabel: TextView
    private lateinit var tvInfo: TextView
    private lateinit var switchLock: Switch

    private val lockToggleListener = CompoundButton.OnCheckedChangeListener { _, checked ->
        onLockToggled(checked)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDays = findViewById(R.id.main_days)
        tvLabel = findViewById(R.id.main_label)
        tvInfo = findViewById(R.id.main_info)
        switchLock = findViewById(R.id.sw_lock)

        findViewById<Button>(R.id.btn_main_reset).setOnClickListener {
            Dialogs.confirmReset(this) { refresh() }
        }
        findViewById<Button>(R.id.btn_main_date).setOnClickListener { pickStartDate() }
        findViewById<Button>(R.id.btn_main_widget).setOnClickListener { pinWidget() }
    }

    override fun onResume() {
        super.onResume()
        Updater.updateAll(this)
        refresh()
    }

    private fun refresh() {
        val days = Prefs.days(this)
        val fontIdx = Renderer.fontIndex(days)

        tvDays.text = days.toString()
        tvDays.typeface = Typeface.create(Renderer.FONT_FAMILIES[fontIdx], Typeface.NORMAL)
        tvLabel.text = Renderer.label(this, days)

        val start = Prefs.startDate(this)
            .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
        val nextChangeDay = (days / Renderer.DAYS_PER_FONT + 1) * Renderer.DAYS_PER_FONT
        tvInfo.text = getString(
            R.string.info_format,
            start,
            fontIdx + 1,
            Renderer.FONT_IDS.size,
            Renderer.FONT_NAMES[fontIdx],
            nextChangeDay
        )

        // Evita disparar el listener al sincronizar el estado del interruptor.
        switchLock.setOnCheckedChangeListener(null)
        switchLock.isChecked = Prefs.isLockNotificationEnabled(this)
        switchLock.setOnCheckedChangeListener(lockToggleListener)
    }

    private fun onLockToggled(enabled: Boolean) {
        if (enabled) {
            if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_NOTIFICATIONS)
                return
            }
            Prefs.setLockNotificationEnabled(this, true)
            LockNotification.show(this)
        } else {
            Prefs.setLockNotificationEnabled(this, false)
            LockNotification.cancel(this)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQ_NOTIFICATIONS) return

        val granted = grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED
        if (granted) {
            Prefs.setLockNotificationEnabled(this, true)
            LockNotification.show(this)
        } else {
            Prefs.setLockNotificationEnabled(this, false)
            Toast.makeText(this, R.string.notifications_denied, Toast.LENGTH_LONG).show()
        }
        refresh()
    }

    private fun pickStartDate() {
        val current = Prefs.startDate(this)
        val dialog = DatePickerDialog(
            this,
            android.R.style.Theme_DeviceDefault_Dialog_Alert,
            { _, year, month, day ->
                Prefs.setStartDate(this, LocalDate.of(year, month + 1, day))
                Updater.updateAll(this)
                refresh()
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    private fun pinWidget() {
        val manager = AppWidgetManager.getInstance(this)
        if (manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(ComponentName(this, CounterWidget::class.java), null, null)
        } else {
            Toast.makeText(this, R.string.pin_unsupported, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        private const val REQ_NOTIFICATIONS = 10
    }
}
