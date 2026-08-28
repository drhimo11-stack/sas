@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@Composable
fun PinVerifyScreen(vm: MainViewModel, onVerified: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var backoff by remember { mutableLongStateOf(vm.backoffMillis()) }
    LaunchedEffect(Unit) { while (true) { backoff = vm.backoffMillis(); kotlinx.coroutines.delay(1000) } }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.pin_verify_title)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.pin_verify_description))
            OutlinedTextField(pin, { if (it.all(Char::isDigit) && it.length <= 8) pin = it }, label = { Text(stringResource(R.string.pin_label)) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if (backoff > 0) Text(stringResource(R.string.pin_backoff, backoff / 60_000 + 1), color = MaterialTheme.colorScheme.error)
            if (error) Text(stringResource(R.string.pin_wrong), color = MaterialTheme.colorScheme.error)
            Button(enabled = backoff == 0L, onClick = { if (vm.verifyPin(pin)) onVerified() else error = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.login)) }
        }
    }
}
