package su.funtime.rtp.hook

import su.funtime.library.FunLibrary
import java.util.UUID
import java.util.concurrent.CompletableFuture

class LuckPermsHook(private val library: FunLibrary) {
    fun primaryGroup(id: UUID): CompletableFuture<String>? = library.hooks.permissions?.getPrimaryGroup(id)
}
