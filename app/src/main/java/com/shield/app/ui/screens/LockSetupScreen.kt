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
fun LockSetupScreen(vm: MainViewModel, onBack: () -> Unit) {
    val locked by vm.locked.collectAsState()
    val remaining by vm.remaining.collectAsState()
    var daysText by remember { mutableStateOf("7") }
    var error by remember { mutableStateOf(false) }
    val presets = listOf(1, 3, 7, 30, 90)
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.lock_setup_title)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (locked) {
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.lock_is_active), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.time_remaining, formatRemaining(remaining)))
                } }
                Text(stringResource(R.string.cannot_disable_during_lock))
            } else {
                Text(stringResource(R.string.choose_lock_days))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { presets.forEach { d -> OutlinedButton(onClick = { daysText = d.toString() }) { Text(d.toString()) } } }
                OutlinedTextField(daysText, { daysText = it.filter(Char::isDigit).take(3) }, label = { Text(stringResource(R.string.days_label)) }, modifier = Modifier.fillMaxWidth())
                if (error) Text(stringResource(R.string.days_error), color = MaterialTheme.colorScheme.error)
                Button(onClick = { val days = daysText.toIntOrNull(); error = days == null || !vm.activateLock(days) }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.activate_lock)) }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.back)) }
        }
    }
}
