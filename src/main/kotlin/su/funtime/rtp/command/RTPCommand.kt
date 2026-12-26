package su.funtime.rtp.command

import org.bukkit.command.*
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import su.funtime.rtp.configuration.PluginConfiguration
import su.funtime.rtp.teleport.TeleportManager

class RTPCommand(private val plugin: JavaPlugin, private val config: PluginConfiguration,
                 private val manager: TeleportManager) : TabExecutor {
    private val buttons = mapOf('S' to "small", 'B' to "big", 'N' to "nether",
        'C' to "copper_dungeon", 'W' to "warden_city", 'E' to "event")

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("Команда доступна только игрокам.")
            return true
        }
        when (args.size) {
            0 -> config.gui.create(plugin) {
                for ((symbol, id) in buttons) node(symbol) {
                    onClick {
                        cancel()
                        plugin.server.scheduler.runTask(plugin, Runnable {
                            if (sender.isOnline && sender.openInventory.topInventory === event.view.topInventory) {
                                sender.closeInventory()
                                request(sender, id)
                            }
                        })
                    }
                }
            }.open(sender)
            1 -> request(sender, args[0].lowercase())
            else -> config.messages.send(sender, "too-much-arguments")
        }
        return true
    }

    private fun request(player: Player, name: String) {
        val type = config.types[name] ?: return config.messages.send(player, "wrong-type")
        manager.request(player, type)
    }

    override fun onTabComplete(sender: CommandSender, command: Command, alias: String, args: Array<out String>) =
        if (args.size == 1) config.types.keys.filter { it.startsWith(args[0], true) } else emptyList()
}
