package su.funtime.rtp.teleport

import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.potion.PotionEffectType
import org.bukkit.plugin.java.JavaPlugin
import su.funtime.eco.api.FunEcoAPI
import su.funtime.eco.economy.*
import su.funtime.rtp.command.confirmation.ConfirmationManager
import su.funtime.rtp.configuration.MessagesConfiguration
import su.funtime.rtp.cooldown.CooldownManager
import su.funtime.rtp.teleport.search.LocationFinder
import su.funtime.rtp.teleport.search.LocationValidator
import su.funtime.rtp.teleport.terrain.CenterResolver
import java.util.UUID

class TeleportManager(
    private val plugin: JavaPlugin,
    private val finder: LocationFinder,
    private val cooldowns: CooldownManager,
    private val confirmations: ConfirmationManager,
    private val messages: MessagesConfiguration
) {
    private val active = mutableSetOf<UUID>()
    private val scheduler = plugin.server.scheduler
    private val log = plugin.logger

    fun request(player: Player, type: TeleportType) {
        val center = CenterResolver.resolve(type.terrain) ?: return messages.send(player, "event-not-started")
        val id = player.uniqueId
        if (id in active) return messages.send(player, "busy")
        val left = cooldowns.remaining(id)
        if (left > 0) return messages.send(player, "cooldown", "time" to "${(left + 999) / 1000} сек.")
        val world = plugin.server.getWorld(type.world) ?: return messages.send(player, "failed")
        if (type.price > 0 && plugin.server.servicesManager.load(FunEcoAPI::class.java) == null)
            return messages.send(player, "payment-error")
        val request = TeleportRequest(player, type, world, center)
        if (!confirmations.confirm(request))
            return messages.send(player, "confirm-buy", "type" to type.id, "price" to type.price)
        if (!finder.search(request) { finishSearch(request, it) }) return messages.send(player, "busy")
        active.add(id)
        messages.send(player, "searching")
    }

    private fun finishSearch(request: TeleportRequest, result: TeleportResult) {
        val (player, type) = request
        if (!player.isOnline || result !is TeleportResult.Found) active.remove(request.id)
        if (!player.isOnline) return
        when (result) {
            TeleportResult.NotFound -> messages.title(player, "not-found")
            TeleportResult.Failed -> {}
            is TeleportResult.Found -> if (type.price == 0L) teleport(player, type, result.point)
                else pay(player, type, result.point)
        }
    }

    private fun pay(player: Player, type: TeleportType, point: Location) {
        val id = player.uniqueId
        val service = plugin.server.servicesManager.load(FunEcoAPI::class.java)
        if (service == null) {
            active.remove(id)
            return messages.send(player, "payment-error")
        }
        service.withdraw(id, "coin", type.price, "RTP ${type.id}").whenComplete { result, error ->
            val paid = result is EconomyResult.Success
            try {
                scheduler.runTask(plugin, Runnable {
                    if (paid) teleport(player, type, point, service)
                    else {
                        active.remove(id)
                        val funds = result is EconomyResult.Failure && result.reason == Reason.FUNDS
                        if (player.isOnline) messages.send(player, if (funds) "not-enough-money" else "payment-error")
                        if (error != null) log.warning("RTP: $id: $error")
                    }
                })
            } catch (e: org.bukkit.plugin.IllegalPluginAccessException) {
                if (paid) refund(id, type, service)
            }
        }
    }

    private fun refund(id: UUID, type: TeleportType, economy: FunEcoAPI) {
        economy.deposit(id, "coin", type.price, EconomySource.ADMIN, "Возврат RTP ${type.id}").whenComplete { result, error ->
            if (result !is EconomyResult.Success) log.severe("RTP: ошибка возврата ${type.price} coin игроку $id: ${error ?: result}")
        }
    }

    private fun teleport(player: Player, type: TeleportType, point: Location, service: FunEcoAPI? = null) {
        val id = player.uniqueId
        fun fail() {
            active.remove(id)
            if (service != null) refund(id, type, service)
            if (player.isOnline) messages.send(player, "failed")
        }
        if (!player.isOnline || player.isDead || !point.isWorldLoaded ||
            LocationValidator.find(point.world, point.blockX, point.blockZ, type) != point) return fail()
        point.yaw = player.yaw
        point.pitch = player.pitch
        val flightEnabled = player.allowFlight || player.isFlying
        try {
            player.teleportAsync(point).whenComplete { success, error ->

                if (success != true || error != null) fail()
                else {
                    active.remove(id)
                    cooldowns.start(id)
                    if (player.isOnline) {
                        for (effect in type.effects) {
                            if (flightEnabled && effect.type == PotionEffectType.SLOW_FALLING) continue
                            player.addPotionEffect(effect)
                        }
                        messages.title(player, "successful", "x" to point.blockX, "y" to point.blockY, "z" to point.blockZ)
                    }
                }
            }
        } catch (e: Exception) {
            log.warning("RTP: $id: ${e.message}")
            fail()
        }
    }
}
