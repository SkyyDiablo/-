package com.artem.greeting

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class WeatherWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val city = AppData.city(applicationContext)
            val coords = if (city.isBlank()) getLocation() else geocodeCity(city)
            if (coords == null) return Result.retry()
            val (lat, lon) = coords
            val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto")
            val json = JSONObject(url.readText())
            val current = json.getJSONObject("current")
            val temp = current.getDouble("temperature_2m").toInt()
            val feels = current.getDouble("apparent_temperature").toInt()
            val code = current.getInt("weather_code")
            val description = weatherDescription(code)
            val advice = when {
                feels <= 0 -> "Одевайся теплее: ощущается как $feels°C."
                feels < 10 -> "На улице прохладно — пригодится тёплая куртка."
                feels >= 27 -> "Жарко: возьми воду и избегай долгого солнца."
                code in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82) -> "Возможны осадки — захвати зонт."
                current.getDouble("wind_speed_10m") >= 30 -> "Ветрено — лучше выбрать одежду по погоде."
                else -> "На улице комфортно."
            }
            AppData.setWeather(applicationContext, "$temp°C · $description. $advice")
            Result.success()
        } catch (_: Exception) { Result.retry() }
    }

    private fun getLocation(): Pair<Double, Double>? {
        val fine = ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        val lm = applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        val location: Location = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time } ?: return null
        return location.latitude to location.longitude
    }

    private fun geocodeCity(city: String): Pair<Double, Double>? {
        val encoded = java.net.URLEncoder.encode(city, "UTF-8")
        val json = JSONObject(URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=ru&format=json").readText())
        val result = json.optJSONArray("results")?.optJSONObject(0) ?: return null
        return result.getDouble("latitude") to result.getDouble("longitude")
    }

    private fun weatherDescription(code: Int) = when (code) {
        0 -> "ясно"; 1, 2 -> "малооблачно"; 3 -> "пасмурно"; 45, 48 -> "туман"
        51, 53, 55 -> "морось"; 61, 63, 65 -> "дождь"; 71, 73, 75 -> "снег"
        80, 81, 82 -> "ливень"; 95, 96, 99 -> "гроза"; else -> "переменная погода"
    }
}
