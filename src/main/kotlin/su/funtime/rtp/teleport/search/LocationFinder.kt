package su.funtime.rtp.teleport.search

import org.bukkit.Chunk
import org.bukkit.World
import org.bukkit.plugin.java.JavaPlugin
import su.funtime.rtp.configuration.PluginConfiguration
import su.funtime.rtp.teleport.TeleportRequest
import su.funtime.rtp.teleport.TeleportResult
import su.funtime.rtp.teleport.TeleportType
import su.funtime.rtp.teleport.terrain.Terrain.Column
import su.funtime.rtp.teleport.terrain.TerrainCenter
import java.util.UUID
import java.util.concurrent.CompletableFuture

class LocationFinder(private val plugin: JavaPlugin, private val config: PluginConfiguration) {
    private val pool = LocationPool(config)
    private class Search(val type: TeleportType, val world: World, val center: TerrainCenter,
                         val deadline: Long, val owner: UUID? = null, val done: ((TeleportResult) -> Unit)? = null) {
        var count = 0
        var pending: CompletableFuture<Chunk>? = null
        lateinit var candidate: Column
    }

    private val jobs = mutableListOf<Search>()

    init {
        plugin.server.scheduler.runTaskTimer(plugin, Runnable { tick() }, 1L, 1L)
        if (pool.enabled) plugin.server.scheduler.runTaskTimer(plugin, Runnable {
            if (plugin.server.onlinePlayers.isEmpty() || jobs.size >= config.maxSearches - 1) return@Runnable
            val type = pool.nextForRefill() ?: return@Runnable
            if (jobs.any { it.type == type }) return@Runnable
            val world = plugin.server.getWorld(type.world) ?: return@Runnable
            jobs += Search(type, world, type.terrain.center!!, System.currentTimeMillis() + config.timeout)
        }, config.interval, config.interval)
    }

    fun search(request: TeleportRequest, done: (TeleportResult) -> Unit): Boolean {
        if (jobs.size >= config.maxSearches) return false
        jobs += Search(request.type, request.world, request.center, System.currentTimeMillis() + config.timeout, request.id, done)
        return true
    }

    fun cancel(id: UUID) {
        val job = jobs.firstOrNull { it.owner == id } ?: return
        jobs.remove(job)
        job.done?.invoke(TeleportResult.Failed)
    }

    private fun tick() {
        if (jobs.isEmpty()) return
        for (index in jobs.indices.reversed()) {
            val job = jobs[index]
            val result = try {
                advance(job) ?: continue
            } catch (e: Exception) {
                plugin.logger.warning("RTP: ${e.message}")
                TeleportResult.Failed
            }
            jobs.removeAt(index)
            if (job.done != null) job.done.invoke(result)
            else if (result is TeleportResult.Found) pool.add(job.type, job.candidate)
        }
    }


    private fun advance(job: Search): TeleportResult? {
        if (plugin.server.getWorld(job.type.world) !== job.world) return TeleportResult.Failed
        if (System.currentTimeMillis() >= job.deadline) return TeleportResult.NotFound
        val future = job.pending
        if (future != null) {
            if (!future.isDone) return null
            if (!future.isCompletedExceptionally) {
                val point = LocationValidator.find(job.world, job.candidate.x, job.candidate.z, job.type)
                if (point != null) return TeleportResult.Found(point)
            }
        }
        val limit = if (job.owner == null) 1 else config.attempts
        if (job.count >= limit) return TeleportResult.NotFound
        val cached = if (job.owner != null) pool.take(job.type) else null
        val column = cached ?: job.type.terrain.sample(job.center)
        job.candidate = column
        job.count++
        job.pending = job.world.getChunkAtAsync(column.x shr 4, column.z shr 4, true)
        return null
    }
}
