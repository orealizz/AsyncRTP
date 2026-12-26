package su.funtime.rtp.configuration

import org.bukkit.plugin.java.JavaPlugin
import su.funtime.agui.configuration.gui.GUIConfigLoader
import su.funtime.rtp.teleport.TeleportType
import kotlin.time.Duration

class PluginConfiguration(plugin: JavaPlugin) {
    init {
        plugin.saveDefaultConfig()
        for (file in listOf("messages.yml", "rtp.json")) {
            if (!plugin.dataFolder.resolve(file).exists()) plugin.saveResource(file, false)
        }
    }

    private val config = plugin.config
    val messages = MessagesConfiguration(plugin.dataFolder.resolve("messages.yml"), config.getConfigurationSection("titles")!!)
    val gui = GUIConfigLoader.load(plugin.dataFolder.resolve("rtp.json"))
    val types = config.getConfigurationSection("types")!!.getKeys(false).associateWith { TeleportType(it, config) }
    val cooldown = Duration.parse(config.getString("cooldown.default")!!).inWholeMilliseconds
    val groups = config.getConfigurationSection("cooldown.groups")?.let { section ->
        section.getKeys(false).associateWith { Duration.parse(section.getString(it)!!).inWholeMilliseconds }
    }.orEmpty()
    private val search = config.getConfigurationSection("search")!!
    val maxSearches = search.getInt("max-concurrent-searches").coerceAtLeast(1)
    val attempts = search.getInt("max-attempts")
    val timeout = Duration.parse(search.getString("timeout")!!).inWholeMilliseconds
    val ttl = Duration.parse(search.getString("pool.expiration")!!).inWholeMilliseconds
    val capacity = if (search.getBoolean("pool.enabled")) search.getInt("pool.capacity") else 0
    val interval = search.getString("pool.refill-interval")!!.removeSuffix("t").toLong()
}
