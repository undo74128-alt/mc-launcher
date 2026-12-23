package com.dola.mcandroidlauncher.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface ModLoaderService {
    @GET("v2/versions/loader/{gameVersion}")
    suspend fun fabricLoaders(@Path("gameVersion") gameVersion: String): List<FabricLoaderWrapper>

    @GET("v3/versions/loader/{gameVersion}")
    suspend fun quiltLoaders(@Path("gameVersion") gameVersion: String): List<FabricLoaderWrapper>

    companion object {
        const val FABRIC_URL = "https://meta.fabricmc.net/"
        const val QUILT_URL = "https://meta.quiltmc.org/"
    }
}
