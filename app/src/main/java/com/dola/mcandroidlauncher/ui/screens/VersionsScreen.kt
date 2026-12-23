package com.dola.mcandroidlauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dola.mcandroidlauncher.data.model.VersionSummary
import com.dola.mcandroidlauncher.ui.viewmodel.LauncherViewModel

@Composable
fun VersionsScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsState()
    var filter by rememberSaveable { mutableStateOf("release") }
    val versions = when (filter) {
        "release" -> state.versions.filter { it.type.equals("release", ignoreCase = true) }
        "snapshot" -> state.versions.filter { it.type.equals("snapshot", ignoreCase = true) }
        else -> state.versions
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == "release", onClick = { filter = "release" }, label = { Text("Release") })
            FilterChip(selected = filter == "snapshot", onClick = { filter = "snapshot" }, label = { Text("Snapshot") })
            FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("Tất cả") })
            OutlinedButton(onClick = viewModel::refreshVersions) { Text("Tải lại") }
        }
        Text("Bản mới nhất: release ${state.latestRelease.ifBlank { "..." }} / snapshot ${state.latestSnapshot.ifBlank { "..." }}")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(versions, key = VersionSummary::id) { version ->
                Card(onClick = { viewModel.selectVersion(version.id) }) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(version.id, style = MaterialTheme.typography.titleMedium)
                            Text(version.type, style = MaterialTheme.typography.bodySmall)
                        }
                        if (version.id == state.selectedVersionId) {
                            Text("Đang chọn", color = MaterialTheme.colorScheme.primary)
                        }
                        version.releaseTime?.let { Text(it.take(10), style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}
