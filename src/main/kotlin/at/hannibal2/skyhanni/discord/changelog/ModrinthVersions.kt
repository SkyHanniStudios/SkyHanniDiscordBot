package at.hannibal2.skyhanni.discord.changelog

import at.hannibal2.changelog.ModVersion
import at.hannibal2.skyhanni.discord.github.ArtifactNames
import at.hannibal2.skyhanni.discord.json.discord.ModrinthVersion
import com.google.gson.Gson
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/** Reads which Minecraft versions a release was uploaded to Modrinth for. */
object ModrinthVersions {

    // Fabric only and without the changelogs, which grow the answer with every release
    private const val VERSIONS_URL = "https://api.modrinth.com/v2/project/skyhanni/version" +
            "?loaders=%5B%22fabric%22%5D&include_changelog=false"

    private val client = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(10))
        .build()
    private val gson = Gson()

    /** Modrinth could not be reached or answered with an error code. */
    class UnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

    /**
     * [fileNames] are all files uploaded for the release,
     * [minecraftVersions] the versions of the SkyHanni jars among them.
     */
    data class Upload(val fileNames: List<String>, val minecraftVersions: List<String>)

    /**
     * Null when Modrinth has no file for [version]. Throws [UnavailableException] when Modrinth cannot be reached,
     * and other exceptions when its answer cannot be read.
     */
    fun findUpload(version: ModVersion): Upload? {
        val request = HttpRequest.newBuilder(URI.create(VERSIONS_URL))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent", "SkyHanniStudios/DiscordBot")
            .build()
        val response = try {
            client.send(request, HttpResponse.BodyHandlers.ofString())
        } catch (e: IOException) {
            throw UnavailableException(e.message ?: e.javaClass.simpleName, e)
        }
        val code = response.statusCode()
        if (code !in 200..299) throw UnavailableException("answered with code $code")
        // Gson ignores Kotlin nullability, so every level of the answer is read as nullable
        val versions = gson.fromJson(response.body(), Array<ModrinthVersion?>::class.java)
            ?: error("Modrinth answered with an empty body")
        val fileNames = versions.filterNotNull()
            .filter { it.versionNumber == version.toString() }
            .flatMap { it.files.orEmpty() }
            .mapNotNull { it?.filename }
        if (fileNames.isEmpty()) return null
        return Upload(fileNames, ArtifactNames.minecraftVersions(fileNames))
    }
}
