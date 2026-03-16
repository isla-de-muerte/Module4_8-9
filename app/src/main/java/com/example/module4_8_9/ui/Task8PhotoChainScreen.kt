package com.example.module4_8_9.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.module4_8_9.util.FileUtils
import com.example.module4_8_9.worker.CompressPhotoWorker
import com.example.module4_8_9.worker.UploadPhotoWorker
import com.example.module4_8_9.worker.WatermarkPhotoWorker
import com.example.module4_8_9.worker.WorkerKeys

@Composable
fun Task8PhotoChainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val workManager = remember { WorkManager.getInstance(context) }

    var selectedPath by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Выберите фото и запустите обработку") }
    var progress by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val copied = FileUtils.copyPickedUriToInternalFile(context, uri, "picked_input.jpg")
                selectedPath = copied.absolutePath
                status = "Фото выбрано: ${copied.name}"
                result = ""
            } catch (e: Exception) {
                status = "Ошибка выбора файла: ${e.message}"
            }
        }
    }

    val workInfos by workManager
        .getWorkInfosForUniqueWorkLiveData(WorkerKeys.UNIQUE_TASK8)
        .observeAsState(emptyList())

    LaunchedEffect(workInfos) {
        val info = workInfos.lastOrNull() ?: return@LaunchedEffect

        when (info.state) {
            WorkInfo.State.ENQUEUED,
            WorkInfo.State.RUNNING -> {
                isRunning = true
                status = info.progress.getString(WorkerKeys.KEY_STATUS)
                    ?: info.outputData.getString(WorkerKeys.KEY_STATUS)
                            ?: "Обработка..."
                progress = info.progress.getInt(WorkerKeys.KEY_PROGRESS, progress)
            }
            WorkInfo.State.SUCCEEDED -> {
                isRunning = false
                progress = 100
                status = "Готово"
                result = info.outputData.getString(WorkerKeys.KEY_RESULT_MESSAGE)
                    ?: "Фото обработано и загружено"
            }
            WorkInfo.State.FAILED -> {
                isRunning = false
                status = "Ошибка"
                result = info.outputData.getString(WorkerKeys.KEY_RESULT_MESSAGE)
                    ?: "Цепочка завершилась с ошибкой"
            }
            WorkInfo.State.CANCELLED -> {
                isRunning = false
                status = "Отменено"
            }
            WorkInfo.State.BLOCKED -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Задание 8. Реальная обработка фото",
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
                picker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            enabled = !isRunning
        ) {
            Text("Выбрать фото")
        }

        Button(
            onClick = {
                val path = selectedPath ?: return@Button
                result = ""
                progress = 0

                val compress = OneTimeWorkRequestBuilder<CompressPhotoWorker>()
                    .setInputData(workDataOf(WorkerKeys.KEY_INPUT_PATH to path))
                    .addTag(WorkerKeys.TAG_TASK8)
                    .build()

                val watermark = OneTimeWorkRequestBuilder<WatermarkPhotoWorker>()
                    .addTag(WorkerKeys.TAG_TASK8)
                    .build()

                val upload = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
                    .addTag(WorkerKeys.TAG_TASK8)
                    .build()

                workManager.beginUniqueWork(
                    WorkerKeys.UNIQUE_TASK8,
                    ExistingWorkPolicy.REPLACE,
                    compress
                ).then(watermark)
                    .then(upload)
                    .enqueue()
            },
            enabled = selectedPath != null && !isRunning
        ) {
            Text("Обработать и загрузить")
        }

        if (result.isNotBlank()) {
            Text(result, style = MaterialTheme.typography.bodyLarge)
        }
    }
}