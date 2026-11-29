package com.galaxypulse.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.galaxypulse.app.ui.screens.GalaxyPulseRoot
import com.galaxypulse.app.ui.theme.GalaxyPulseTheme
import com.galaxypulse.app.viewmodel.GalaxyPulseViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GalaxyPulseViewModel by viewModels()

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permiso gestionado */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.shizukuManager.registerListeners()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            GalaxyPulseTheme {
                GalaxyPulseRoot(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        viewModel.shizukuManager.unregisterListeners()
        super.onDestroy()
    }
}
