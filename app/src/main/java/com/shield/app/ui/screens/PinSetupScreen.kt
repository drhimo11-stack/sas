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
fun PinSetupScreen(vm: MainViewModel, onDone: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.pin_setup_title)) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.pin_setup_description))
            OutlinedTextField(pin, { if (it.all(Char::isDigit) && it.length <= 8) pin = it }, label = { Text(stringResource(R.string.pin_label)) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(confirm, { if (it.all(Char::isDigit) && it.length <= 8) confirm = it }, label = { Text(stringResource(R.string.pin_confirm_label)) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if (error) Text(stringResource(R.string.pin_setup_error), color = MaterialTheme.colorScheme.error)
            Button(onClick = { error = !vm.setPin(pin, confirm); if (!error) onDone() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save_continue)) }
        }
    }
}
