package su.funtime.rtp.configuration

import net.kyori.adventure.title.Title
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import su.funtime.library.text.TextFormatter
import java.io.File
import java.time.Duration

class MessagesConfiguration(file: File, private val titles: ConfigurationSection) {
    private val messages = YamlConfiguration.loadConfiguration(file)
    private val timings = titles.getKeys(false).associateWith { key ->
        val times = titles.getString("$key.times")!!.split(';').map { Duration.ofMillis(it.toLong() * 50) }
        Title.Times.times(times[0], times[1], times[2])
    }

    fun send(player: Player, key: String, vararg values: Pair<String, Any>) {
        player.sendMessage(TextFormatter.format(messages.getString("messages.$key")!!, *values))
    }

    fun title(player: Player, key: String, vararg values: Pair<String, Any>) {
        fun component(path: String) = TextFormatter.format(titles.getString("$key.$path")!!, *values)
        player.showTitle(Title.title(component("title"), component("subtitle"), timings.getValue(key)))
    }
}
