package com.example.module4_8_9.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.module4_8_9.util.WeatherApi

class WeatherWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val city = inputData.getString(WorkerKeys.KEY_CITY) ?: return Result.failure()
        val lat = inputData.getDouble(WorkerKeys.KEY_LAT, Double.NaN)
        val lon = inputData.getDouble(WorkerKeys.KEY_LON, Double.NaN)

        if (lat.isNaN() || lon.isNaN()) return Result.failure()

        return try {
            val now = WeatherApi.fetchCurrentWeather(lat, lon)

            Result.success(
                Data.Builder()
                    .putString(WorkerKeys.KEY_CITY, city)
                    .putDouble(WorkerKeys.KEY_TEMP, now.temperature)
                    .putInt(WorkerKeys.KEY_WEATHER_CODE, now.weatherCode)
                    .build()
            )
        } catch (e: Exception) {
            Result.failure(
                Data.Builder()
                    .putString(
                        WorkerKeys.KEY_RESULT_MESSAGE,
                        "Ошибка получения погоды для города $city"
                    )
                    .build()
            )
        }
    }
}