package com.dola.mcandroidlauncher.data.remote

import com.dola.mcandroidlauncher.data.model.VersionManifest
import retrofit2.http.GET

interface MojangService {
    @GET("mc/game/version_manifest_v2.json")
    suspend fun getVersionManifest(): VersionManifest

    companion object {
        const val BASE_URL = "https://launchermeta.mojang.com/"
    }
}
