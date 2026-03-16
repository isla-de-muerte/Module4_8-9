package com.example.module4_8_9.ui
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkContinuation
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.hasKeyWithValueOfType
import androidx.work.workDataOf
import com.example.module4_8_9.util.WeatherCodeMapper
import com.example.module4_8_9.worker.FinalWeatherReportWorker
import com.example.module4_8_9.worker.WeatherWorker
import com.example.module4_8_9.worker.WorkerKeys

@SuppressLint("EnqueueWork")
@Composable
fun Task9WeatherParallelScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    val cities = remember {
        listOf(
            Triple("Москва", 55.7558, 37.6176),
            Triple("Санкт-Петербург", 59.9343, 30.3351),
            Triple("Казань", 55.7961, 49.1064),
            Triple("Новосибирск", 55.0084, 82.9357)
        )
    }

    var status by remember { mutableStateOf("Нажмите кнопку для получения погоды") }
    var progress by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val workInfos by workManager
        .getWorkInfosByTagLiveData(WorkerKeys.TAG_TASK9)
        .observeAsState(emptyList())

    LaunchedEffect(workInfos) {
        if (workInfos.isEmpty()) return@LaunchedEffect

        val succeededCount = workInfos.count { it.state == WorkInfo.State.SUCCEEDED }
        val totalCount = workInfos.size
        progress = if (totalCount > 0) (succeededCount * 100 / totalCount) else 0

        when {
            workInfos.any { it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED } -> {
                isRunning = true
                status = "Получаем реальную погоду..."
            }

            workInfos.any { it.state == WorkInfo.State.FAILED } -> {
                isRunning = false
                status = "Ошибка"
                result = "Одна из задач завершилась с ошибкой"
            }

            workInfos.all { it.state == WorkInfo.State.SUCCEEDED } -> {
                isRunning = false
                status = "Готово"

                val weatherItems = workInfos
                    .filter { it.outputData.hasKeyWithValueOfType<String>(WorkerKeys.KEY_CITY) }
                    .map {
                        val city = it.outputData.getString(WorkerKeys.KEY_CITY).orEmpty()
                        val temp = it.outputData.getDouble(WorkerKeys.KEY_TEMP, 0.0)
                        val code = it.outputData.getInt(WorkerKeys.KEY_WEATHER_CODE, -1)
                        "$city: ${temp}°C, ${WeatherCodeMapper.map(code)}"
                    }

                val report = workInfos.lastOrNull()?.outputData?.getString(WorkerKeys.KEY_RESULT_MESSAGE)
                    ?: "Итоговый отчёт готов"

                result = buildString {
                    appendLine(report)
                    appendLine()
                    weatherItems.forEach { appendLine(it) }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Задание 9. Реальная погода",
            style = MaterialTheme.typography.titleLarge
        )

        Text(status, style = MaterialTheme.typography.bodyLarge)

        if (isRunning) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                result = ""
                progress = 0

                val weatherRequests = cities.map { (name, lat, lon) ->
                    OneTimeWorkRequestBuilder<WeatherWorker>()
                        .setInputData(
                            workDataOf(
                                WorkerKeys.KEY_CITY to name,
                                WorkerKeys.KEY_LAT to lat,
                                WorkerKeys.KEY_LON to lon
                            )
                        )
                        .addTag(WorkerKeys.TAG_TASK9)
                        .build()
                }

                val finalReport = OneTimeWorkRequestBuilder<FinalWeatherReportWorker>()
                    .addTag(WorkerKeys.TAG_TASK9)
                    .build()

                workManager.cancelAllWorkByTag(WorkerKeys.TAG_TASK9)

                val continuations: List<WorkContinuation> = weatherRequests.map { request ->
                    workManager.beginUniqueWork(
                        "${WorkerKeys.UNIQUE_TASK9}_${request.id}",
                        ExistingWorkPolicy.REPLACE,
                        request
                    )
                }

                WorkContinuation.combine(continuations)
                    .then(finalReport)
                    .enqueue()
            },
            enabled = !isRunning
        ) {
            Text("Получить погоду")
        }

        if (result.isNotBlank()) {
            Text(result, style = MaterialTheme.typography.bodyLarge)
        }
    }
}