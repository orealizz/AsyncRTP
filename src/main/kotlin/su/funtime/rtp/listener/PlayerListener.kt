package su.funtime.rtp.listener

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import su.funtime.rtp.command.confirmation.ConfirmationManager
import su.funtime.rtp.teleport.search.LocationFinder

class PlayerListener(private val confirmations: ConfirmationManager, private val finder: LocationFinder) : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val id = event.player.uniqueId
        confirmations.clear(id)
        finder.cancel(id)
    }
}
