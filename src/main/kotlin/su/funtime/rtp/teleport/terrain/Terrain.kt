package su.funtime.rtp.teleport.terrain

import org.bukkit.configuration.ConfigurationSection
import kotlin.random.Random

class Terrain(section: ConfigurationSection) {
    private val radiusX: Int
    private val radiusZ: Int
    val center: TerrainCenter?
    val height: IntRange?
    private val dx: Int
    val rise: Int
    private val dz: Int

    init {
        fun numbers(key: String, count: Int) = requireNotNull(section.getString(key))
            .split(';').map { it.trim().toInt() }.also { require(it.size == count) }

        val (rx, rz) = numbers("terrain", 2)
        require(rx in 0..29999984 && rz in 0..29999984)
        radiusX = rx
        radiusZ = rz
        center = if (section.getString("center") == "<eventX>;<eventZ>") null
            else numbers("center", 2).let { TerrainCenter(it[0], it[1]) }
        val offset = if (section.contains("offset")) numbers("offset", 3) else listOf(0, 0, 0)
        dx = offset[0]
        rise = offset[1]
        dz = offset[2]
        height = if (section.contains("height")) numbers("height", 2).let { it.min()..it.max() } else null
    }

    fun sample(origin: TerrainCenter) = Column(
        origin.x + Random.nextInt(-radiusX, radiusX + 1) + dx,
        origin.z + Random.nextInt(-radiusZ, radiusZ + 1) + dz
    )

    data class Column(val x: Int, val z: Int)
}
