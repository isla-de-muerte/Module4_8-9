package com.example.module4_8_9.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters

class FinalWeatherReportWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val report = "Итоговый отчёт о погоде сформирован."

            WorkNotificationHelper.showNotification(
                applicationContext,
                8002,
                "Задание 9",
                "Параллельная обработка погоды завершена"
            )

            Result.success(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, report)
                    .build()
            )
        } catch (e: Exception) {
            Result.failure(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, e.message ?: "Ошибка итогового отчёта")
                    .build()
            )
        }
    }
}