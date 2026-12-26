package su.funtime.rtp.teleport

import org.bukkit.Location

sealed interface TeleportResult {
    data class Found(val point: Location) : TeleportResult
    data object NotFound : TeleportResult
    data object Failed : TeleportResult
}
