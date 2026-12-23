package com.dola.mcandroidlauncher.data.repository

import com.dola.mcandroidlauncher.data.model.VersionManifest
import com.dola.mcandroidlauncher.data.remote.ApiClient
import com.dola.mcandroidlauncher.data.remote.MojangService

class VersionRepository {
    private val service = ApiClient.create(MojangService.BASE_URL, MojangService::class.java)

    suspend fun getManifest(): VersionManifest = service.getVersionManifest()
}
