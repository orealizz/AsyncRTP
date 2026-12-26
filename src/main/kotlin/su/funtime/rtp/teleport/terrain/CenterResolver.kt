package su.funtime.rtp.teleport.terrain

import su.funtime.rtp.hook.EventsHook

object CenterResolver {
    fun resolve(terrain: Terrain): TerrainCenter? = terrain.center ?: EventsHook.center()
}
