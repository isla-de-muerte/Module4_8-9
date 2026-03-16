package com.example.module4_8_9.worker
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.module4_8_9.util.FileUtils
import java.io.FileOutputStream

class CompressPhotoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val inputPath = inputData.getString(WorkerKeys.KEY_INPUT_PATH)
                ?: return Result.failure()

            setProgress(
                Data.Builder()
                    .putString(WorkerKeys.KEY_STATUS, "Сжимаем фото...")
                    .putInt(WorkerKeys.KEY_PROGRESS, 25)
                    .build()
            )

            val srcBitmap = BitmapFactory.decodeFile(inputPath)
                ?: error("Не удалось декодировать изображение")

            val outFile = FileUtils.tempFile(applicationContext, "compressed_photo.jpg")

            FileOutputStream(outFile).use { out ->
                srcBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
            }

            Result.success(
                Data.Builder()
                    .putString(WorkerKeys.KEY_OUTPUT_PATH, outFile.absolutePath)
                    .putString(WorkerKeys.KEY_STATUS, "Фото сжато")
                    .putInt(WorkerKeys.KEY_PROGRESS, 100)
                    .build()
            )
        } catch (e: Exception) {
            Result.failure(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, e.message ?: "Ошибка сжатия")
                    .build()
            )
        }
    }
}