@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@Composable
fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit, onAccessibility: () -> Unit, onAdmin: () -> Unit) {
    val settings by vm.settings.collectAsState()
    val locked by vm.locked.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.settings_title)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SettingRow(stringResource(R.string.porn_blocking), settings.pornBlocking, locked) { vm.setPornBlocking(it) }
            SettingRow(stringResource(R.string.youtube_shorts), settings.youtubeShorts, locked) { vm.setShorts(it) }
            SettingRow(stringResource(R.string.instagram_reels), settings.instagramReels, locked) { vm.setReels(it) }
            SettingRow(stringResource(R.string.admin_screen_protection), settings.adminScreenProtection, locked) { vm.setAdminProtection(it) }
            Spacer(Modifier.height(10.dp))
            Button(onClick = onAccessibility, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.open_accessibility_settings)) }
            OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.device_admin_settings)) }
            Text(stringResource(R.string.version_footer), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.privacy_footer), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.back)) }
        }
    }
}
@Composable
private fun SettingRow(label: String, checked: Boolean, locked: Boolean, onChange: (Boolean) -> Unit) {
    ListItem(headlineContent = { Text(label) }, trailingContent = { Switch(checked = checked, onCheckedChange = onChange, enabled = !locked) })
    HorizontalDivider()
}
