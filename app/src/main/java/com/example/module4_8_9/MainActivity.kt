package com.example.module4_8_9

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.module4_8_9.ui.AppScreen
import com.example.module4_8_9.ui.Task8PhotoChainScreen
import com.example.module4_8_9.ui.Task9WeatherParallelScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RealApp()
        }
    }
}

@Composable
fun RealApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.Task8) }
    val context = androidx.compose.ui.platform.LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    MaterialTheme {
        Surface {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.Task8,
                            onClick = { currentScreen = AppScreen.Task8 },
                            icon = { Icon(Icons.Default.Image, contentDescription = null) },
                            label = { Text("8") }
                        )
                        NavigationBarItem(
                            selected = currentScreen == AppScreen.Task9,
                            onClick = { currentScreen = AppScreen.Task9 },
                            icon = { Icon(Icons.Default.Cloud, contentDescription = null) },
                            label = { Text("9") }
                        )
                    }
                }
            ) { innerPadding ->
                when (currentScreen) {
                    AppScreen.Task8 -> Task8PhotoChainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                    AppScreen.Task9 -> Task9WeatherParallelScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}