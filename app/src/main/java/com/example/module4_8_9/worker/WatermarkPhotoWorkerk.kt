package com.example.module4_8_9.worker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.module4_8_9.util.FileUtils
import java.io.FileOutputStream

class WatermarkPhotoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val inputPath = inputData.getString(WorkerKeys.KEY_OUTPUT_PATH)
                ?: inputData.getString(WorkerKeys.KEY_INPUT_PATH)
                ?: return Result.failure()

            setProgress(
                Data.Builder()
                    .putString(WorkerKeys.KEY_STATUS, "Добавляем водяной знак...")
                    .putInt(WorkerKeys.KEY_PROGRESS, 50)
                    .build()
            )

            val srcBitmap = BitmapFactory.decodeFile(inputPath)
                ?: error("Не удалось открыть изображение")

            val mutable = srcBitmap.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(mutable)

            val paint = Paint().apply {
                color = Color.WHITE
                textSize = 42f
                isAntiAlias = true
                setShadowLayer(8f, 2f, 2f, Color.BLACK)
            }

            canvas.drawText(
                "Module 4",
                24f,
                mutable.height - 36f,
                paint
            )

            val outFile = FileUtils.tempFile(applicationContext, "watermarked_photo.jpg")
            FileOutputStream(outFile).use { out ->
                mutable.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            Result.success(
                Data.Builder()
                    .putString(WorkerKeys.KEY_OUTPUT_PATH, outFile.absolutePath)
                    .putString(WorkerKeys.KEY_STATUS, "Водяной знак добавлен")
                    .putInt(WorkerKeys.KEY_PROGRESS, 100)
                    .build()
            )
        } catch (e: Exception) {
            Result.failure(
                Data.Builder()
                    .putString(WorkerKeys.KEY_RESULT_MESSAGE, e.message ?: "Ошибка водяного знака")
                    .build()
            )
        }
    }
}