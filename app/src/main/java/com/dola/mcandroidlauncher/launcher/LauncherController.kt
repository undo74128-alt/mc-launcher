package com.dola.mcandroidlauncher.launcher

import android.content.Context
import com.dola.mcandroidlauncher.data.model.Account
import com.dola.mcandroidlauncher.data.model.LaunchProfile
import com.dola.mcandroidlauncher.data.model.LaunchResult
import com.dola.mcandroidlauncher.data.model.LaunchSettings
import com.dola.mcandroidlauncher.data.model.ModLoader
import java.io.File

class LauncherController(context: Context) {
    private val appContext = context.applicationContext

    fun launch(
        account: Account,
        versionId: String,
        loader: ModLoader?,
        settings: LaunchSettings
    ): LaunchResult {
        if (account.username.isBlank()) {
            return LaunchResult(false, "Vui lòng chọn hoặc tạo tài khoản trước.")
        }
        if (versionId.isBlank()) {
            return LaunchResult(false, "Vui lòng chọn phiên bản Minecraft.")
        }

        val gameRoot = resolveGameDirectory(settings)
        gameRoot.mkdirs()

        return runCatching {
            val profile = LaunchProfile(
                account = account,
                versionId = versionId,
                loader = loader,
                settings = settings
            )
            val profileFile = ProfileExporter.export(profile, gameRoot.absolutePath)
            PojavLauncherAdapter(appContext).launch(profileFile)
            LaunchResult(
                true,
                "Đã lưu hồ sơ khởi chạy và mở app Java Edition bên thứ ba. " +
                    "Trong app đó, hãy chọn version/mod loader đã cấu hình nếu được hỏi."
            )
        }.getOrElse { error ->
            LaunchResult(false, error.message ?: "Không khởi chạy được app ngoài.")
        }
    }

    private fun resolveGameDirectory(settings: LaunchSettings): File {
        val configured = settings.gameDirectory.trim()
        if (configured.isNotBlank()) {
            return File(configured)
        }
        val external = appContext.getExternalFilesDir(null)
        return File(external ?: appContext.filesDir, ".minecraft")
    }
}
