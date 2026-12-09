package at.hannibal2.skyhanni.discord.json.discord

import com.google.gson.annotations.SerializedName

data class ModrinthVersion(
    @SerializedName("version_number") val versionNumber: String?,
    @SerializedName("files") val files: List<ModrinthFile?>?,
)

data class ModrinthFile(
    @SerializedName("filename") val filename: String?,
)
