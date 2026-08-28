@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.shield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.shield.app.R
import com.shield.app.ui.MainViewModel

@Composable
fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val stats by vm.stats.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.stats_title)) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile(stringResource(R.string.today), stats.today, Modifier.weight(1f))
                    StatTile(stringResource(R.string.week), stats.week, Modifier.weight(1f))
                    StatTile(stringResource(R.string.total), stats.total, Modifier.weight(1f))
                }
            }
            item { Text(stringResource(R.string.top_hosts), style = MaterialTheme.typography.titleLarge) }
            items(stats.topHosts) { host ->
                ListItem(headlineContent = { Text(host.host) }, trailingContent = { Text(host.count.toString()) })
                HorizontalDivider()
            }
            item {
                Text(stringResource(R.string.blocklist_size, vm.blocklistSize()))
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.back)) }
            }
        }
    }
}
@Composable
private fun StatTile(label: String, value: Int, modifier: Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp)) { Text(label); Text(value.toString(), style = MaterialTheme.typography.headlineMedium) } }
}
