package com.shield.app

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shield.app.admin.ShieldDeviceAdminReceiver
import com.shield.app.ui.MainViewModel
import com.shield.app.ui.screens.*
import com.shield.app.ui.theme.ShieldTheme

class MainActivity : ComponentActivity() {
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            ShieldTheme {
                val vm: MainViewModel = viewModel()
                val nav = rememberNavController()
                val start = if (vm.hasPin()) "pinVerify" else "welcome"
                NavHost(navController = nav, startDestination = start) {
                    composable("welcome") { WelcomeScreen { nav.navigate("pinSetup") } }
                    composable("pinSetup") { PinSetupScreen(vm) { nav.navigate("home") } }
                    composable("pinVerify") {
                        PinVerifyScreen(vm) { nav.navigate("settings") }
                    }
                    composable("home") {
                        HomeScreen(vm,
                            onLock = { nav.navigate("lock") },
                            onStats = { nav.navigate("stats") },
                            onSettings = { nav.navigate("pinVerify") },
                            onAccessibility = { openAccessibilitySettings() },
                            onAdmin = { openAdminSettings() })
                    }
                    composable("lock") { LockSetupScreen(vm) { nav.popBackStack() } }
                    composable("stats") { StatsScreen(vm) { nav.popBackStack() } }
                    composable("settings") {
                        SettingsScreen(vm,
                            onBack = { nav.navigate("home") { popUpTo("home") { inclusive = false } } },
                            onAccessibility = { openAccessibilitySettings() },
                            onAdmin = { openAdminSettings() })
                    }
                }
            }
        }
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun openAdminSettings() {
        val component = ComponentName(this, ShieldDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, getString(R.string.device_admin_explanation))
        }
        startActivity(intent)
    }
}
