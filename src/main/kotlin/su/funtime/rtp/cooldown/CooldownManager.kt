package su.funtime.rtp.cooldown

import java.util.UUID

class CooldownManager(private val resolver: CooldownResolver) {
    private class Entry(val started: Long, @Volatile var duration: Long)
    private val entries = mutableMapOf<UUID, Entry>()

    fun start(id: UUID) {
        val entry = Entry(System.currentTimeMillis(), resolver.defaultMillis)
        entries[id] = entry

        resolver.overrideFor(id)?.thenAccept { entry.duration = it }
    }

    fun remaining(id: UUID): Long {
        val entry = entries[id] ?: return 0
        return (entry.started + entry.duration - System.currentTimeMillis()).coerceAtLeast(0)
    }

    fun prune() {
        val now = System.currentTimeMillis()
        entries.values.removeIf { it.started + it.duration <= now }
    }
}
