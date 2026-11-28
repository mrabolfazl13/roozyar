package ir.roozyaar.app.domain.model

data class UpdateManifest(
    val productId: String,
    val platform: String,
    val latestVersion: String,
    val minimumSupportedVersion: String? = null,
    val forceUpdate: Boolean = false,
    val updatePolicy: String = "optional",
    val releaseChannel: String = "stable",
    val downloadUrl: String,
    val sha256: String,
    val releaseNotes: String = "",
    val publishedAt: String,
    val versionCode: Long? = null,
    val apkSize: Long? = null
)

enum class UpdatePolicy(val wireValue: String) {
    OPTIONAL("optional"),
    MINIMUM_VERSION("minimum_version"),
    FORCED("forced");

    companion object {
        fun from(value: String): UpdatePolicy? = entries.firstOrNull { it.wireValue == value }
    }
}

sealed interface UpdateDecision {
    data object UpToDate : UpdateDecision
    data class Available(val manifest: UpdateManifest, val mandatory: Boolean) : UpdateDecision
    data class Invalid(val reason: String) : UpdateDecision
}