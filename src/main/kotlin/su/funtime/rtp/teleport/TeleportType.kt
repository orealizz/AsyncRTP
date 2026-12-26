package su.funtime.rtp.teleport

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.potion.PotionEffect
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import su.funtime.rtp.teleport.terrain.Terrain

class TeleportType(val id: String, config: ConfigurationSection) {
    private val section = requireNotNull(config.getConfigurationSection("types.$id"))
    val world = requireNotNull(section.getString("world"))
    val price = section.getLong("price").also { require(it >= 0) }
    val terrain = Terrain(section)
    val effects = section.getStringList("effects").map { name ->
        val effect = requireNotNull(config.getConfigurationSection("effects.$name"))
        PotionEffect(requireNotNull(Registry.MOB_EFFECT.get(NamespacedKey.minecraft(name.lowercase()))), effect.getInt("ticks"), effect.getInt("level") - 1)
    }
}
