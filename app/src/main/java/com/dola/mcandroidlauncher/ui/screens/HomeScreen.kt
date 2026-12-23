package com.dola.mcandroidlauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dola.mcandroidlauncher.ui.viewmodel.LauncherViewModel

@Composable
fun HomeScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MC Android Launcher", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Lưu ý pháp lý và kỹ thuật", fontWeight = FontWeight.SemiBold)
                Text("App này không tải/bundled file Minecraft của Mojang/Microsoft. Trên Android, Java Edition thường chạy qua app bên thứ ba tương thích; app này quản lý hồ sơ, phiên bản, mod loader và cấu hình rồi mở app đó.")
            }
        }

        Card {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryRow("Tài khoản", state.selectedAccount?.username ?: "Chưa chọn")
                SummaryRow("Phiên bản", state.selectedVersionId ?: "Chưa chọn")
                val loader = state.loaders.firstOrNull { it.id == state.selectedLoaderId }
                SummaryRow("Mod loader", loader?.name ?: "Vanilla / chưa chọn")
                SummaryRow("RAM", "${state.settings.minRamMb}–${state.settings.maxRamMb} MB")
                SummaryRow("Java", state.settings.javaPath.ifBlank { "auto" })
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = viewModel::launch,
                enabled = !state.busy && state.selectedAccount != null && !state.selectedVersionId.isNullOrBlank()
            ) {
                Text("Khởi chạy")
            }
            OutlinedButton(onClick = viewModel::refreshVersions) { Text("Tải phiên bản") }
        }

        if (state.busy) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(modifier = Modifier.height(20.dp).fillMaxWidth(0.08f), strokeWidth = 2.dp)
                Text("Đang xử lý...")
            }
        }

        state.message?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(12.dp)) {
                    Text(message)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = viewModel::clearMessage) { Text("Đóng thông báo") }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
