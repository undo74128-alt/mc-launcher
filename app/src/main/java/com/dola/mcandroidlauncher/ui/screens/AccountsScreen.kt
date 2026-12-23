package com.dola.mcandroidlauncher.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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

@Composable
fun AccountsScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsState()
    var username by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tài khoản", style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Tên hiển thị offline") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Tên offline chỉ dùng để hiển thị/local profile; không đăng nhập được server online-mode và không thay thế bản Minecraft đã mua.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { viewModel.addOfflineAccount(username); username = "" }) { Text("Thêm tài khoản offline") }
                    OutlinedButton(onClick = viewModel::microsoftSignIn) { Text("Microsoft (khung OAuth)") }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.accounts, key = { it.id }) { account ->
                Card {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = account.selected,
                            onClick = { viewModel.selectAccount(account.id) }
                        )
                        Column(Modifier.weight(1f)) {
                            Text(account.username)
                            Text(
                                if (account.type == com.dola.mcandroidlauncher.data.model.AccountType.MICROSOFT) "Microsoft" else "Offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.deleteAccount(account.id) }) {
                            Icon(Icons.Default.Close, contentDescription = "Xóa")
                        }
                    }
                }
            }
        }

        state.message?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
