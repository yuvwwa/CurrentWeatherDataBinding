package com.example.currentweatherdatabinding

import android.util.Log
import org.json.JSONObject
import java.io.InputStream
import java.net.URL
import java.util.Scanner

object WeatherRepository {
    private const val API_KEY = "6e25ddb4c85a0e2c442c49ae5ee43f65"
    fun fetchWeather(city: String): WeatherData? {
        return try {
            val url = "https://api.openweathermap.org/data/2.5/weather" +
                    "?q=${city.trim()}&appid=$API_KEY&units=metric"
            val stream = URL(url).openStream() as InputStream
            val json = Scanner(stream).use { it.nextLine() }
            Log.d("WeatherRepo", json)
            parseWeather(json)
        } catch (e: Exception) {
            Log.e("WeatherRepo", "fetchWeather error: ${e.message}")
            null
        }
    }

    private fun parseWeather(json: String): WeatherData {
        val root = JSONObject(json)
        val main = root.getJSONObject("main")
        val wind = root.getJSONObject("wind")
        val clouds = root.getJSONObject("clouds")
        return WeatherData(
            cityName = root.getString("name"),
            temperature = main.getDouble("temp"),
            humidity = main.getInt("humidity"),
            windSpeed = wind.getDouble("speed"),
            windDeg = wind.optInt("deg", 0),
            cloudiness = clouds.getInt("all")
        )
    }
}
