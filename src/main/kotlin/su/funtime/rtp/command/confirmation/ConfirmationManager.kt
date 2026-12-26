package su.funtime.rtp.command.confirmation

import su.funtime.rtp.teleport.TeleportRequest
import java.util.UUID

class ConfirmationManager {
    private val pending = mutableMapOf<UUID, PurchaseConfirmation>()

    fun confirm(request: TeleportRequest): Boolean {
        val previous = pending.remove(request.id)
        val type = request.type
        val now = System.currentTimeMillis()
        if (type.price == 0L || (previous?.type == type.id && previous.price == type.price && previous.expiresAt > now))
            return true
        pending[request.id] = PurchaseConfirmation(type.id, type.price, now + 15_000)
        return false
    }

    fun clear(id: UUID) { pending.remove(id) }
}
