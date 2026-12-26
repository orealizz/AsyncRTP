package su.funtime.rtp.teleport.search

import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import su.funtime.rtp.teleport.TeleportType

object LocationValidator {
    private val hazards = setOf(Material.MAGMA_BLOCK, Material.CACTUS, Material.CAMPFIRE,
        Material.SOUL_CAMPFIRE, Material.POWDER_SNOW, Material.POINTED_DRIPSTONE,
        Material.FIRE, Material.SOUL_FIRE, Material.SWEET_BERRY_BUSH, Material.WITHER_ROSE)

    private fun clear(block: Block) = block.type.isAir


    fun find(world: World, x: Int, z: Int, type: TeleportType): Location? {
        if (!world.isChunkLoaded(x shr 4, z shr 4)) return null
        val rise = type.terrain.rise
        val ceiling = if (world.environment == World.Environment.NETHER) 126 else world.maxHeight - 2
        val top = minOf(ceiling - maxOf(0, rise), type.terrain.height?.last ?: ceiling)
        val bottom = maxOf(world.minHeight + 1, type.terrain.height?.first ?: world.minHeight + 1)
        val start = if (type.terrain.height == null && world.environment != World.Environment.NETHER)
            minOf(top, world.getHighestBlockYAt(x, z) + 1) else top
        val limit = if (type.terrain.height == null && world.environment != World.Environment.NETHER) start.coerceAtLeast(bottom) else bottom
        for (y in start downTo limit) {
            val floor = world.getBlockAt(x, y - 1, z)
            if (!floor.type.isSolid || floor.type in hazards || !floor.isCollidable ||
                floor.boundingBox.maxY != y.toDouble()) continue
            if (rise < 0 || (y..y + rise + 1).any { !clear(world.getBlockAt(x, it, z)) }) continue
            val point = Location(world, x + 0.5, (y + rise).toDouble(), z + 0.5)
            if (world.worldBorder.isInside(point)) return point
        }
        return null
    }
}
