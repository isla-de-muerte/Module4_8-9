package com.example.module4_8_9.util

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject

object WeatherApi {

    private val client = OkHttpClient()

    data class WeatherNow(
        val temperature: Double,
        val weatherCode: Int
    )

    fun fetchCurrentWeather(lat: Double, lon: Double): WeatherNow {
        val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code&timezone=auto"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code}")
            }

            val body = response.body?.string().orEmpty()
            val root = JSONObject(body)
            val current = root.getJSONObject("current")

            return WeatherNow(
                temperature = current.getDouble("temperature_2m"),
                weatherCode = current.getInt("weather_code")
            )
        }
    }

    fun uploadMultipart(filePath: String, uploadUrl: String): String {
        val file = java.io.File(filePath)
        require(file.exists()) { "Файл для загрузки не найден" }

        val fileBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, fileBody)
            .build()

        val request = Request.Builder()
            .url(uploadUrl)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Ошибка загрузки: HTTP ${response.code}")
            }
            return "Файл ${file.name} успешно загружен"
        }
    }
}