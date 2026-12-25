package com.artem.greeting

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class SettingsActivity : Activity() {
    private lateinit var city: EditText
    private lateinit var birthday: EditText
    private lateinit var manualSleep: CheckBox
    private lateinit var dnd: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleWeather()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 36, 40, 36)
            layoutParams = ViewGroup.LayoutParams(-1, -1)
        }
        fun label(text: String) { root.addView(TextView(this).apply { this.text = text; textSize = 16f; setPadding(0, 22, 0, 8) }) }
        root.addView(TextView(this).apply { text = "Artem Greeting"; textSize = 26f })
        root.addView(TextView(this).apply { text = "Настройки приветствий, погоды и праздников"; textSize = 14f })

        label("Город (оставь пустым для автоматического местоположения)")
        city = EditText(this).apply { hint = "Например, Тараз"; setText(AppData.city(this@SettingsActivity)) }
        root.addView(city)
        label("День рождения (ДД-ММ, например 07-09)")
        birthday = EditText(this).apply { hint = "ДД-ММ"; setText(AppData.birthday(this@SettingsActivity)) }
        root.addView(birthday)

        label("Режим сна")
        manualSleep = CheckBox(this).apply {
            text = "Вручную включить ночное приветствие"
            isChecked = AppData.manualSleep(this@SettingsActivity)
        }
        root.addView(manualSleep)
        dnd = CheckBox(this).apply {
            text = "Также считать режимом сна включённый режим «Не беспокоить»"
            isChecked = AppData.useDnd(this@SettingsActivity)
        }
        root.addView(dnd)

        root.addView(TextView(this).apply {
            text = "Если системный режим сна не включает «Не беспокоить», Android не даёт сторонним приложениям универсально узнать его состояние. В таком случае используй ручной переключатель выше."
            textSize = 13f
            setPadding(0, 20, 0, 20)
        })
        root.addView(Button(this).apply {
            text = "Сохранить"
            setOnClickListener {
                val b = birthday.text.toString().trim()
                if (b.isNotEmpty() && !b.matches(Regex("(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[0-2])"))) {
                    Toast.makeText(this@SettingsActivity, "Дата должна быть в формате ДД-ММ", Toast.LENGTH_LONG).show(); return@setOnClickListener
                }
                AppData.setCity(this@SettingsActivity, city.text.toString().trim())
                AppData.setBirthday(this@SettingsActivity, b)
                AppData.setManualSleep(this@SettingsActivity, manualSleep.isChecked)
                AppData.setUseDnd(this@SettingsActivity, dnd.isChecked)
                if (city.text.isNullOrBlank()) requestLocation()
                scheduleWeather()
                Toast.makeText(this@SettingsActivity, "Настройки сохранены", Toast.LENGTH_SHORT).show()
                finish()
            }
        })
        root.addView(Button(this).apply {
            text = "Обновить погоду сейчас"
            setOnClickListener { scheduleWeather(now = true); Toast.makeText(this@SettingsActivity, "Запрос погоды поставлен в очередь", Toast.LENGTH_SHORT).show() }
        })
        setContentView(root)
    }

    private fun requestLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 100)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) scheduleWeather(now = true)
    }

    private fun scheduleWeather(now: Boolean = false) {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val request = PeriodicWorkRequestBuilder<WeatherWorker>(6, TimeUnit.HOURS).setConstraints(constraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("artem_weather", ExistingPeriodicWorkPolicy.UPDATE, request)
        if (now) {
            val once = androidx.work.OneTimeWorkRequestBuilder<WeatherWorker>().setConstraints(constraints).build()
            WorkManager.getInstance(this).enqueue(once)
        }
    }
}
