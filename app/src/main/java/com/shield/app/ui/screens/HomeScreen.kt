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
fun HomeScreen(vm: MainViewModel, onLock: () -> Unit, onStats: () -> Unit, onSettings: () -> Unit, onAccessibility: () -> Unit, onAdmin: () -> Unit) {
    val stats by vm.stats.collectAsState()
    val settings by vm.settings.collectAsState()
    val locked by vm.locked.collectAsState()
    val remaining by vm.remaining.collectAsState()
    val accessibility = vm.isAccessibilityEnabled()
    val admin = vm.isAdminEnabled()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text(stringResource(R.string.protection_status), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(if (settings.pornBlocking && accessibility) R.string.protection_enabled else R.string.protection_needs_setup))
                    if (locked) Text(stringResource(R.string.lock_active, formatRemaining(remaining)), color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.blocked_today, stats.today), style = MaterialTheme.typography.headlineSmall)
                }
            }
            Button(enabled = !locked, onClick = { vm.setPornBlocking(!settings.pornBlocking) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (settings.pornBlocking) R.string.disable_blocking else R.string.enable_blocking))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLock, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.temporary_lock)) }
                OutlinedButton(onClick = onStats, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.statistics)) }
            }
            Button(onClick = onAccessibility, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (accessibility) R.string.accessibility_enabled else R.string.enable_accessibility))
            }
            OutlinedButton(onClick = onAdmin, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (admin) R.string.admin_enabled else R.string.enable_admin))
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.settings)) }
            Text(stringResource(
                R.string.setup_checklist,
                if (accessibility) "✓" else "○",
                if (admin) "✓" else "○",
                if (vm.blocklistSize() > 0) "✓" else "○"
            ))
        }
    }
}

fun formatRemaining(ms: Long): String {
    val totalMinutes = ms / 60_000
    return "${totalMinutes / 1440}d ${(totalMinutes % 1440) / 60}h ${totalMinutes % 60}m"
}
