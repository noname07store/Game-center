package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.navigation.MainAppNavigation
import com.example.ui.components.AppLockOverlay
import com.example.ui.theme.Noname07GameCenterTheme
import com.example.ui.viewmodel.GameSpaceViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GameSpaceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shortcutRoute = intent?.getStringExtra("target_route")

        setContent {
            val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
            val selectedRgbTheme by viewModel.selectedRgbTheme.collectAsStateWithLifecycle()
            val isAntiScreenshotEnabled by viewModel.isAntiScreenshotEnabled.collectAsStateWithLifecycle()
            val isAppCurrentlyLocked by viewModel.isAppCurrentlyLocked.collectAsStateWithLifecycle()
            val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()

            LaunchedEffect(isAntiScreenshotEnabled) {
                if (isAntiScreenshotEnabled) {
                    window.setFlags(
                        WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE
                    )
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            Noname07GameCenterTheme(
                gamingThemeMode = currentTheme,
                darkTheme = true
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainAppNavigation(
                        viewModel = viewModel,
                        initialShortcutRoute = shortcutRoute
                    )

                    AppLockOverlay(
                        isLocked = isAppCurrentlyLocked,
                        rgbTheme = selectedRgbTheme,
                        isBiometricEnabled = isBiometricEnabled,
                        onUnlockWithPin = { pin -> viewModel.unlockAppWithPin(pin) },
                        onUnlockWithBiometric = { viewModel.unlockAppWithBiometric() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkOverlayPermission()
        viewModel.onAppResumed()
    }

    override fun onStop() {
        super.onStop()
        if (viewModel.isAutoLockOnCloseEnabled.value && viewModel.isAppLockEnabled.value) {
            viewModel.lockSession()
        }
    }
}
