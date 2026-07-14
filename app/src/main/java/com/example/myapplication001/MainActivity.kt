package com.example.myapplication001

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.myapplication001.data.notification.NotificationHelper
import com.example.myapplication001.ui.navigation.NavigationGraph
import com.example.myapplication001.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var notificationHelper: NotificationHelper
    private var pendingNavigationRoute: String? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d(TAG, "Permiso POST_NOTIFICATIONS concedido")
        } else {
            Log.w(TAG, "Permiso POST_NOTIFICATIONS denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()

        // Verificar si la Activity fue abierta desde una notificación
        handleNotificationIntent(intent)

        // Solicitar permiso de notificaciones (Android 13+)
        askNotificationPermission()

        // Obtener FCM Token (solo para depuración)
        notificationHelper.getFCMToken()

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                // Manejar navegación pendiente desde notificación
                val route = pendingNavigationRoute
                if (route != null) {
                    LaunchedEffect(route) {
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                        pendingNavigationRoute = null
                    }
                }

                NavigationGraph(
                    navController = navController
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        intent?.let {
            val navRoute = it.getStringExtra(NotificationHelper.EXTRA_NAV_ROUTE)
            if (navRoute != null) {
                Log.d(TAG, "handleNotificationIntent: navegar a $navRoute")
                pendingNavigationRoute = navRoute
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
