package su.funtime.rtp.teleport

import org.bukkit.World
import org.bukkit.entity.Player
import su.funtime.rtp.teleport.terrain.TerrainCenter

data class TeleportRequest(val player: Player, val type: TeleportType, val world: World, val center: TerrainCenter) {
    val id = player.uniqueId
}
