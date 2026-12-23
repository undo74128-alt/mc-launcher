package com.dola.mcandroidlauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dola.mcandroidlauncher.ui.viewmodel.LauncherViewModel
import kotlin.math.min

@Composable
fun SettingsScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsState()
    var javaPath by rememberSaveable { mutableStateOf(state.settings.javaPath) }
    var gameDirectory by rememberSaveable { mutableStateOf(state.settings.gameDirectory) }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Cài đặt RAM / Java", style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("RAM tối thiểu: ${state.settings.minRamMb} MB")
                Slider(
                    value = state.settings.minRamMb.toFloat(),
                    onValueChange = { value ->
                        viewModel.updateSettings { settings ->
                            settings.copy(minRamMb = value.toInt().coerceAtMost(state.settings.maxRamMb - 512))
                        }
                    },
                    valueRange = 512f..(state.settings.maxRamMb - 512).coerceAtLeast(512).toFloat()
                )
                Text("RAM tối đa: ${state.settings.maxRamMb} MB")
                Slider(
                    value = state.settings.maxRamMb.toFloat(),
                    onValueChange = { value ->
                        viewModel.updateSettings { settings ->
                            val max = value.toInt().coerceAtLeast(1024)
                            settings.copy(maxRamMb = max, minRamMb = min(settings.minRamMb, max - 512))
                        }
                    },
                    valueRange = 1024f..8192f
                )
                Text("Đừng cấp quá cao so với RAM còn trống của Android; 2–4 GB thường đủ cho mod nhẹ.", style = MaterialTheme.typography.bodySmall)
            }
        }

        Card {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = javaPath,
                    onValueChange = { javaPath = it },
                    label = { Text("Đường dẫn Java (để trống = auto)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = gameDirectory,
                    onValueChange = { gameDirectory = it },
                    label = { Text("Thư mục game .minecraft (tùy chọn)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.settings.fullscreen,
                        onCheckedChange = { checked ->
                            viewModel.updateSettings { it.copy(fullscreen = checked) }
                        }
                    )
                    Text("Ưu tiên cửa sổ toàn màn hình khi app ngoài hỗ trợ")
                }
                Button(onClick = {
                    viewModel.updateSettings {
                        it.copy(javaPath = javaPath.trim(), gameDirectory = gameDirectory.trim())
                    }
                }) { Text("Lưu cài đặt") }
            }
        }
        state.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}
