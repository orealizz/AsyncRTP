package su.funtime.rtp.teleport.search

import su.funtime.rtp.configuration.PluginConfiguration
import su.funtime.rtp.teleport.TeleportType
import su.funtime.rtp.teleport.terrain.Terrain.Column

class LocationPool(private val config: PluginConfiguration) {
    private data class Entry(val column: Column, val expires: Long)
    private val pools = config.types.values.filter { it.terrain.center != null }.associateWith { ArrayDeque<Entry>() }
    private val rotation = pools.keys.toList()
    private var cursor = 0
    val enabled = config.capacity > 0 && rotation.isNotEmpty()

    private fun prune(pool: ArrayDeque<Entry>) {
        val now = System.currentTimeMillis()
        while (pool.isNotEmpty() && pool.first().expires <= now) pool.removeFirst()
    }

    fun nextForRefill(): TeleportType? {
        if (!enabled) return null
        val type = rotation[cursor]
        cursor = (cursor + 1) % rotation.size
        val pool = pools.getValue(type)
        prune(pool)
        return type.takeIf { pool.size < config.capacity }
    }

    fun add(type: TeleportType, column: Column) {
        val pool = pools.getValue(type)
        if (pool.size < config.capacity) pool.addLast(Entry(column, System.currentTimeMillis() + config.ttl))
    }

    fun take(type: TeleportType): Column? {
        val pool = pools[type] ?: return null
        prune(pool)
        return pool.removeFirstOrNull()?.column
    }
}
