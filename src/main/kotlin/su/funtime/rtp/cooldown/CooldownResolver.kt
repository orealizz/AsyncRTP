package su.funtime.rtp.cooldown

import su.funtime.rtp.configuration.PluginConfiguration
import su.funtime.rtp.hook.LuckPermsHook
import java.util.UUID
import java.util.concurrent.CompletableFuture

class CooldownResolver(private val config: PluginConfiguration, private val permissions: LuckPermsHook) {
    val defaultMillis = config.cooldown

    fun overrideFor(id: UUID): CompletableFuture<Long>? {
        if (config.groups.isEmpty()) return null
        return permissions.primaryGroup(id)?.thenApply { config.groups[it] ?: defaultMillis }
    }
}
