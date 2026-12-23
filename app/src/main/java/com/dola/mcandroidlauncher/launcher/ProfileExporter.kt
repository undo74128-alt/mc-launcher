package com.dola.mcandroidlauncher.launcher

import com.dola.mcandroidlauncher.data.model.LaunchProfile
import com.google.gson.GsonBuilder
import java.io.File

object ProfileExporter {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    fun export(profile: LaunchProfile, gameRootDirectory: String): File {
        val directory = File(gameRootDirectory, "launcher_profiles").apply { mkdirs() }
        val file = File(directory, "active-profile.json")
        file.writeText(gson.toJson(profile), Charsets.UTF_8)
        return file
    }
}
