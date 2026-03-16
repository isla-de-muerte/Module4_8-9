package com.example.module4_8_9.worker
import android.app.Notification
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.example.module4_8_9.util.WeatherApi

class UploadPhotoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        private const val NOTIFICATION_ID = 8001

        // Замените на ваш реальный сервер / storage endpoint
        private const val UPLOAD_URL = "https://example.com/upload"
    }

    override suspend fun doWork(): Result {
        return try {
            val inputPath = inputData.getString(WorkerKeys.KEY_OUTPUT_PATH)
                ?: return Result.failure()

            setForeground(createForegroundInfo("Загружаем фото в облако..."))

            val message = WeatherApi.uploadMultipart(
                filePath = inputPath,
                uploadUrl = UPLOAD_URL
            )

            Result.success(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, message)
                    .putString(WorkerKeys.KEY_STATUS, "Загрузка завершена")
                    .putInt(WorkerKeys.KEY_PROGRESS, 100)
                    .build()
            )
        } catch (e: Exception) {
            Result.failure(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, e.message ?: "Ошибка загрузки")
                    .build()
            )
        }
    }

    private fun createForegroundInfo(text: String): ForegroundInfo {
        val notification: Notification = WorkNotificationHelper.buildNotification(
            applicationContext,
            "Задание 8",
            text
        )

        return ForegroundInfo(
            NOTIFICATION_ID,
            notification,
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )
    }
}