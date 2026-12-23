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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dola.mcandroidlauncher.ui.viewmodel.LauncherViewModel

@Composable
fun ModLoadersScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Forge / Fabric / Quilt", style = MaterialTheme.typography.headlineSmall)
        Text("Phiên bản hiện tại: ${state.selectedVersionId ?: "chưa chọn"}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::refreshLoaders) { Text("Tải Fabric/Quilt") }
        }
        Text(
            "Fabric và Quilt được lấy từ metadata công khai. Forge phụ thuộc trình cài đặt/metadata riêng và thường nên cài trong app ngoài; app này chỉ quỹ thư mục versions/local để hiển thị.",
            style = MaterialTheme.typography.bodySmall
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.loaders, key = ModLoaderItemKey) { loader ->
                Card {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(
                            selected = loader.id == state.selectedLoaderId,
                            onClick = { viewModel.selectLoader(loader.id) }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(loader.name, style = MaterialTheme.typography.titleMedium)
                            Text("${loader.kind.name} · ${loader.gameVersion}${if (loader.stable) " · stable" else ""}${if (loader.installedLocally) " · local" else ""}")
                        }
                    }
                }
            }
        }
        state.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

private val ModLoaderItemKey: (com.dola.mcandroidlauncher.data.model.ModLoader) -> String = { it.id }
