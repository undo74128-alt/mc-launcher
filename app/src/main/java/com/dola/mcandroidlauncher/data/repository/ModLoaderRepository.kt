package com.dola.mcandroidlauncher.data.repository

import com.dola.mcandroidlauncher.data.model.ModLoader
import com.dola.mcandroidlauncher.data.model.LoaderKind
import com.dola.mcandroidlauncher.data.remote.ApiClient
import com.dola.mcandroidlauncher.data.remote.ModLoaderService
import java.io.File

class ModLoaderRepository {
    private val fabric = ApiClient.create(ModLoaderService.FABRIC_URL, ModLoaderService::class.java)
    private val quilt = ApiClient.create(ModLoaderService.QUILT_URL, ModLoaderService::class.java)

    suspend fun available(gameVersion: String): List<ModLoader> {
        val fabricLoaders = runCatching { fabric.fabricLoaders(gameVersion) }
            .getOrDefault(emptyList())
            .mapNotNull { wrapper ->
                val version = wrapper.loader?.version ?: return@mapNotNull null
                ModLoader(
                    id = "fabric-$version",
                    name = "Fabric $version",
                    kind = LoaderKind.FABRIC,
                    gameVersion = gameVersion,
                    stable = wrapper.loader.stable
                )
            }

        val quiltLoaders = runCatching { quilt.quiltLoaders(gameVersion) }
            .getOrDefault(emptyList())
            .mapNotNull { wrapper ->
                val version = wrapper.loader?.version ?: return@mapNotNull null
                ModLoader(
                    id = "quilt-$version",
                    name = "Quilt $version",
                    kind = LoaderKind.QUILT,
                    gameVersion = gameVersion,
                    stable = wrapper.loader.stable
                )
            }

        return (fabricLoaders + quiltLoaders).sortedByDescending { it.stable }
    }

    fun scanLocalForge(gameDirectory: String?): List<ModLoader> {
        if (gameDirectory.isNullOrBlank()) return emptyList()
        val versionsDir = File(gameDirectory, "versions")
        if (!versionsDir.exists() || !versionsDir.isDirectory) return emptyList()
        return versionsDir.listFiles()?.filter { it.isDirectory }
            ?.filter { it.name.startsWith("forge") || File(it, "forge.json").exists() }
            ?.map { dir ->
                ModLoader(
                    id = "local-forge-${dir.name}",
                    name = dir.name,
                    kind = LoaderKind.FORGE,
                    gameVersion = dir.name,
                    installedLocally = true
                )
            }.orEmpty()
    }
}
