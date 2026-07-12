package com.azad.xchill.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var darkThemeEnabled by remember { mutableStateOf(true) }
    var autoPlayNextEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is SettingsEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Settings") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(text = "App Preferences", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            ListItem(
                headlineContent = { Text("Dark Theme") },
                supportingContent = { Text("Toggle light or dark interface") },
                trailingContent = {
                    Switch(
                        checked = darkThemeEnabled,
                        onCheckedChange = { darkThemeEnabled = it }
                    )
                }
            )

            ListItem(
                headlineContent = { Text("Auto-Play Next Episode") },
                supportingContent = { Text("Play next video in playlist automatically") },
                trailingContent = {
                    Switch(
                        checked = autoPlayNextEnabled,
                        onCheckedChange = { autoPlayNextEnabled = it }
                    )
                }
            )

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            Text(text = "Storage & Performance", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            ListItem(
                headlineContent = { Text("Clear Offline Video Cache") },
                supportingContent = { Text("Delete ExoPlayer downloaded video chunks") },
                trailingContent = {
                    Button(onClick = { viewModel.clearVideoCache() }) {
                        Text("Clear")
                    }
                }
            )

            ListItem(
                headlineContent = { Text("Download Quality") },
                supportingContent = { Text("Medium (720p)") },
                modifier = Modifier.clickable {
                    // Change download quality dialog trigger
                }
            )
        }
    }
}
