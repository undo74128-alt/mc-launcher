package com.dola.mcandroidlauncher.data.model

data class Account(
    val id: String,
    val username: String,
    val type: AccountType,
    val accessToken: String? = null,
    val selected: Boolean = false
)

enum class AccountType {
    OFFLINE,
    MICROSOFT
}

data class LatestVersions(
    val release: String = "",
    val snapshot: String = ""
)

data class VersionSummary(
    val id: String = "",
    val type: String = "",
    val url: String? = null,
    val releaseTime: String? = null
)

data class VersionManifest(
    val latest: LatestVersions = LatestVersions(),
    val versions: List<VersionSummary> = emptyList()
)

enum class LoaderKind {
    FABRIC,
    QUILT,
    FORGE
}

data class ModLoader(
    val id: String,
    val name: String,
    val kind: LoaderKind,
    val gameVersion: String,
    val url: String? = null,
    val stable: Boolean = false,
    val installedLocally: Boolean = false
)

data class LaunchSettings(
    val maxRamMb: Int = 4096,
    val minRamMb: Int = 1024,
    val javaPath: String = "auto",
    val gameDirectory: String = "",
    val resolutionWidth: Int = 854,
    val resolutionHeight: Int = 480,
    val fullscreen: Boolean = false,
    val selectedAccountId: String? = null,
    val selectedVersionId: String? = null,
    val selectedLoaderId: String? = null
)

data class LaunchProfile(
    val account: Account,
    val versionId: String,
    val loader: ModLoader?,
    val settings: LaunchSettings
)

data class LaunchResult(
    val success: Boolean,
    val message: String
)
