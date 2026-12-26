package su.funtime.rtp.command.confirmation

data class PurchaseConfirmation(val type: String, val price: Long, val expiresAt: Long)
