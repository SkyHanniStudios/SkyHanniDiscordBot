package at.hannibal2.skyhanni.discord.github

object ArtifactNames {
    private val skyHanniJarPattern = Regex("""SkyHanni-.+-mc(?<version>\d+(?:\.\d+)+)\.jar""")

    fun isSkyHanniJar(name: String): Boolean = skyHanniJarPattern.matches(name)

    fun minecraftVersion(name: String): String? =
        skyHanniJarPattern.matchEntire(name)?.groups?.get("version")?.value

    /** The Minecraft versions of the SkyHanni jars among [names], without duplicates and sorted. */
    fun minecraftVersions(names: List<String>): List<String> =
        names.mapNotNull { minecraftVersion(it) }
            .distinct()
            .sortedWith { first, second -> compareMinecraftVersions(first, second) }

    /** Ascending by the numbers between the dots, a missing number counts as 0 and a tie falls back to the text. */
    fun compareMinecraftVersions(first: String, second: String): Int {
        val firstParts = first.split(".").map { it.toIntOrNull() ?: 0 }
        val secondParts = second.split(".").map { it.toIntOrNull() ?: 0 }

        for (index in 0 until maxOf(firstParts.size, secondParts.size)) {
            val comparison = firstParts.getOrElse(index) { 0 }.compareTo(secondParts.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }

        return first.compareTo(second)
    }
}
