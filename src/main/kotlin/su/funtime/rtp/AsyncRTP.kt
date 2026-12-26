package su.funtime.rtp

import org.bukkit.plugin.java.JavaPlugin
import su.funtime.library.FunLibrary
import su.funtime.rtp.command.RTPCommand
import su.funtime.rtp.command.confirmation.ConfirmationManager
import su.funtime.rtp.configuration.PluginConfiguration
import su.funtime.rtp.cooldown.CooldownManager
import su.funtime.rtp.cooldown.CooldownResolver
import su.funtime.rtp.hook.LuckPermsHook
import su.funtime.rtp.listener.PlayerListener
import su.funtime.rtp.teleport.TeleportManager
import su.funtime.rtp.teleport.search.LocationFinder

class AsyncRTP : JavaPlugin() {
    override fun onEnable() {
        val settings = PluginConfiguration(this)
        val permissions = LuckPermsHook(getPlugin(FunLibrary::class.java))
        val cooldowns = CooldownManager(CooldownResolver(settings, permissions))
        val confirmations = ConfirmationManager()
        val finder = LocationFinder(this, settings)
        val manager = TeleportManager(this, finder, cooldowns, confirmations, settings.messages)

        server.scheduler.runTaskTimer(this, Runnable { cooldowns.prune() }, 1200L, 1200L)
        server.pluginManager.registerEvents(PlayerListener(confirmations, finder), this)
        getCommand("rtp")!!.setExecutor(RTPCommand(this, settings, manager))
    }
}
