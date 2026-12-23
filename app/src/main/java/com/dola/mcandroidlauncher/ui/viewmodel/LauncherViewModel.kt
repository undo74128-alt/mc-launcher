package com.dola.mcandroidlauncher.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dola.mcandroidlauncher.data.model.Account
import com.dola.mcandroidlauncher.data.model.LaunchSettings
import com.dola.mcandroidlauncher.data.model.ModLoader
import com.dola.mcandroidlauncher.data.model.VersionSummary
import com.dola.mcandroidlauncher.data.repository.AccountRepository
import com.dola.mcandroidlauncher.data.repository.ModLoaderRepository
import com.dola.mcandroidlauncher.data.repository.SettingsRepository
import com.dola.mcandroidlauncher.data.repository.VersionRepository
import com.dola.mcandroidlauncher.launcher.LauncherController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val busy: Boolean = false,
    val message: String? = null,
    val accounts: List<Account> = emptyList(),
    val selectedAccount: Account? = null,
    val versions: List<VersionSummary> = emptyList(),
    val latestRelease: String = "",
    val latestSnapshot: String = "",
    val selectedVersionId: String? = null,
    val loaders: List<ModLoader> = emptyList(),
    val selectedLoaderId: String? = null,
    val settings: LaunchSettings = LaunchSettings()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val accountRepository = AccountRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val versionRepository = VersionRepository()
    private val modLoaderRepository = ModLoaderRepository()
    private val launcherController = LauncherController(application)

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        refreshAccounts()
        refreshSettings()
    }

    fun refreshAccounts() {
        val accounts = accountRepository.load()
        val selected = accounts.firstOrNull { it.selected } ?: accounts.firstOrNull()
        _state.update { current ->
            current.copy(
                accounts = accounts,
                selectedAccount = selected,
                settings = current.settings.copy(selectedAccountId = selected?.id)
            )
        }
    }

    fun refreshSettings() {
        val settings = settingsRepository.load()
        _state.update { current ->
            current.copy(
                settings = settings,
                selectedVersionId = settings.selectedVersionId,
                selectedLoaderId = settings.selectedLoaderId
            )
        }
    }

    fun refreshVersions() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(busy = true, message = "Đang tải danh sách phiên bản...") }
            runCatching { versionRepository.getManifest() }
                .onSuccess { manifest ->
                    _state.update { current ->
                        current.copy(
                            busy = false,
                            versions = manifest.versions,
                            latestRelease = manifest.latest.release,
                            latestSnapshot = manifest.latest.snapshot,
                            selectedVersionId = current.selectedVersionId ?: manifest.latest.release,
                            message = "Đã tải ${manifest.versions.size} phiên bản từ Mojang."
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(busy = false, message = "Không tải được danh sách phiên bản: ${error.message}")
                    }
                }
        }
    }

    fun refreshLoaders() {
        val gameVersion = _state.value.selectedVersionId ?: _state.value.latestRelease
        if (gameVersion.isBlank()) {
            _state.update { it.copy(message = "Hãy chọn phiên bản trước khi tải Fabric/Quilt.") }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _state.update { it.copy(busy = true) }
            runCatching { modLoaderRepository.available(gameVersion) }
                .onSuccess { loaders ->
                    val localForge = modLoaderRepository.scanLocalForge(_state.value.settings.gameDirectory)
                    _state.update { current ->
                        current.copy(
                            busy = false,
                            loaders = loaders + localForge,
                            message = if (loaders.isEmpty()) {
                                "Không có Fabric/Quilt cho $gameVersion; có thể Forge đã được cài thủ công trong app ngoài."
                            } else {
                                "Đã tải ${loaders.size} bản Fabric/Quilt cho $gameVersion."
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(busy = false, message = "Không tải được mod loader: ${error.message}") }
                }
        }
    }

    fun addOfflineAccount(username: String) {
        val normalized = username.trim()
        if (!normalized.matches(Regex("^[A-Za-z0-9_]{3,16}$"))) {
            _state.update { it.copy(message = "Tên cần dài 3–16 ký tự, chỉ gồm chữ, số và dấu gạch dưới.") }
            return
        }
        accountRepository.addOfflineAccount(normalized)
        refreshAccounts()
        persistSelection()
        _state.update { it.copy(message = "Đã tạo hồ sơ offline “$normalized”. Hồ sơ này không thay thế tài khoản Minecraft đã mua.") }
    }

    fun selectAccount(id: String) {
        accountRepository.select(id)
        refreshAccounts()
        persistSelection()
    }

    fun deleteAccount(id: String) {
        accountRepository.delete(id)
        refreshAccounts()
        persistSelection()
    }

    fun selectVersion(versionId: String) {
        _state.update { it.copy(selectedVersionId = versionId, selectedLoaderId = null) }
        persistSelection()
    }

    fun selectLoader(loaderId: String) {
        _state.update { it.copy(selectedLoaderId = loaderId) }
        persistSelection()
    }

    fun microsoftSignIn() {
        _state.update {
            it.copy(
                message = "Tính năng Microsoft cần Azure OAuth Client ID, OAuth WebView và bước đổi Xbox/Minecraft token. " +
                    "Bản mẫu chỉ dựng khối dữ liệu; không lưu token giả."
            )
        }
    }

    fun updateSettings(transform: (LaunchSettings) -> LaunchSettings) {
        val updated = transform(_state.value.settings)
        settingsRepository.save(updated)
        _state.update { it.copy(settings = updated) }
    }

    fun launch() {
        val state = _state.value
        val account = state.selectedAccount
        if (account == null) {
            _state.update { it.copy(message = "Chưa có tài khoản.") }
            return
        }
        if (state.selectedVersionId.isNullOrBlank()) {
            _state.update { it.copy(message = "Chưa chọn phiên bản.") }
            return
        }
        val loader = state.loaders.firstOrNull { it.id == state.selectedLoaderId }
        val result = launcherController.launch(account, state.selectedVersionId!!, loader, state.settings)
        _state.update { it.copy(message = result.message) }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    private fun persistSelection() {
        val current = _state.value
        val settings = current.settings.copy(
            selectedAccountId = current.selectedAccount?.id,
            selectedVersionId = current.selectedVersionId,
            selectedLoaderId = current.selectedLoaderId
        )
        settingsRepository.save(settings)
        _state.update { it.copy(settings = settings) }
    }
}
