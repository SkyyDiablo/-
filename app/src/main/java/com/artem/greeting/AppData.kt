package com.artem.greeting

import android.content.Context
import android.app.NotificationManager
import android.os.Build
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

object AppData {
    private const val PREFS = "artem_greeting"
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun city(context: Context) = prefs(context).getString("city", "") ?: ""
    fun setCity(context: Context, value: String) = prefs(context).edit().putString("city", value).apply()
    fun birthday(context: Context) = prefs(context).getString("birthday", "") ?: ""
    fun setBirthday(context: Context, value: String) = prefs(context).edit().putString("birthday", value).apply()
    fun manualSleep(context: Context) = prefs(context).getBoolean("manual_sleep", false)
    fun setManualSleep(context: Context, value: Boolean) = prefs(context).edit().putBoolean("manual_sleep", value).apply()
    fun useDnd(context: Context) = prefs(context).getBoolean("use_dnd", false)
    fun setUseDnd(context: Context, value: Boolean) = prefs(context).edit().putBoolean("use_dnd", value).apply()

    fun isSleep(context: Context): Boolean {
        if (manualSleep(context)) return true
        if (!useDnd(context)) return false
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return if (Build.VERSION.SDK_INT >= 23) nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL else false
    }

    fun weather(context: Context): String = prefs(context).getString("weather", "Погода пока не загружена") ?: "Погода пока не загружена"
    fun setWeather(context: Context, value: String) = prefs(context).edit().putString("weather", value).putLong("weather_at", System.currentTimeMillis()).apply()

    fun greeting(context: Context, date: LocalDate = LocalDate.now()): Pair<String, String> {
        val birthday = birthday(context).takeIf { it.matches(Regex("\\d{2}-\\d{2}")) }
        if (birthday != null) {
            val md = date.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd"))
            val birthdayMonthDay = "${birthday.substring(3, 5)}-${birthday.substring(0, 2)}"
            if (md == birthdayMonthDay) return "С днём рождения, Артём! 🎂" to "Пусть день будет по-настоящему особенным."
            var next = runCatching { LocalDate.of(date.year, birthday.substring(3,5).toInt(), birthday.substring(0,2).toInt()) }.getOrNull()
            if (next != null && next.isBefore(date)) next = runCatching { next!!.plusYears(1) }.getOrNull()
            if (next != null && ChronoUnit.DAYS.between(date, next) in 1..3) return "Артём, скоро твой день рождения!" to "До праздника осталось ${ChronoUnit.DAYS.between(date, next)} дн."
        }
        val holiday = holidays[date.monthValue to date.dayOfMonth]
        if (holiday != null) return holiday.first to holiday.second
        val upcoming = holidays.entries.mapNotNull { (key, value) ->
            var d = runCatching { LocalDate.of(date.year, key.first, key.second) }.getOrNull() ?: return@mapNotNull null
            if (d.isBefore(date)) d = d.plusYears(1)
            val days = ChronoUnit.DAYS.between(date, d)
            if (days in 1..3) Triple(days, value.first, value.second) else null
        }.minByOrNull { it.first }
        if (upcoming != null) return "Скоро праздник!" to "Хороших праздников, Артём! До ${upcoming.second.lowercase()} осталось ${upcoming.first} дн."
        val hour = LocalTime.now().hour
        return if (isSleep(context)) "Доброй ночи, Артём!" to "Пора отдохнуть 🌙"
        else if (hour in 5..11) "Доброе утро, Артём!" to weather(context)
        else "Привет, Артём!" to weather(context)
    }

    // Казахстанские и общие праздники; список намеренно компактный и легко расширяется.
    private val holidays = mapOf(
        (1 to 1) to ("С Новым годом, Артём! 🎄" to "Пусть новый год принесёт много хорошего."),
        (3 to 8) to ("С праздником!" to "Тёплого и радостного дня."),
        (3 to 21) to ("С Наурызом, Артём! 🌷" to "Пусть весна принесёт обновление и благополучие."),
        (5 to 1) to ("С праздником весны и труда!" to "Хорошего праздничного дня."),
        (5 to 9) to ("С Днём Победы." to "День памяти и уважения."),
        (12 to 16) to ("С Днём Независимости Казахстана!" to "Хорошего праздничного дня.")
    )
}
