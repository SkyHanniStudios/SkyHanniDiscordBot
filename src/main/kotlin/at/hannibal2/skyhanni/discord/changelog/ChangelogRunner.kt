package at.hannibal2.skyhanni.discord.changelog

import at.hannibal2.changelog.ModVersion
import at.hannibal2.changelog.SkyHanniChangelogBuilder
import at.hannibal2.changelog.WhatToFetch

/**
 * Started by [ChangelogGenerator] in its own JVM, because the builder never clears its caches.
 * Touches nothing of the bot.
 */
object ChangelogRunner {

    /** Stands in for a missing previous version when Minecraft versions follow. */
    const val NO_PREVIOUS_VERSION = "-"

    @JvmStatic
    fun main(args: Array<String>) {
        require(args.size in 1..3) {
            "Expected <version> [previous version] [minecraft versions], got ${args.toList()}"
        }
        val version = ModVersion.fromString(args[0])
        val previousVersion = args.getOrNull(1)
            ?.takeIf { it != NO_PREVIOUS_VERSION }
            ?.let { ModVersion.fromString(it) }
        val minecraftVersions = args.getOrNull(2)?.split(",") ?: SkyHanniChangelogBuilder.defaultMinecraftVersions
        SkyHanniChangelogBuilder.generateChangelog(
            WhatToFetch.ALREADY_MERGED,
            version,
            previousVersion,
            minecraftVersions,
        )
    }
}
