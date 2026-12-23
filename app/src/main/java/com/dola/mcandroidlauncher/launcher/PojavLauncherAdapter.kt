package com.dola.mcandroidlauncher.launcher

import android.content.Context
import android.content.Intent
import java.io.File

class PojavLauncherAdapter(private val context: Context) {
    private val candidatePackages = listOf(
        "com.auraos.pojavlaunch",
        "com.rm.audiencecraft",
        "org.prismlauncher"
    )

    fun launch(profileFile: File) {
        val packageManager = context.packageManager
        val installedPackage = candidatePackages.firstOrNull { packageName ->
            val probe = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(packageName)
            packageManager.resolveActivity(probe, 0) != null
        } ?: error(
            "Chưa phát hiện app khởi chạy Java Edition trên Android (ví dụ PojavLauncher). " +
                "Hãy cài app đó trước, sau đó quay lại bấm Khởi chạy."
        )

        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(installedPackage)
            .putExtra("extra_profile_path", profileFile.absolutePath)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
