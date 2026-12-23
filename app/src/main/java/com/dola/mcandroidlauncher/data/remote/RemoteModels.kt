package com.dola.mcandroidlauncher.data.remote

import com.google.gson.annotations.SerializedName

data class FabricLoaderWrapper(
    @SerializedName("loader") val loader: FabricLoaderVersion? = null
)

data class FabricLoaderVersion(
    @SerializedName("version") val version: String? = null,
    @SerializedName("stable") val stable: Boolean = false
)

data class ForgeLocalEntry(
    val versionId: String,
    val displayName: String
)
