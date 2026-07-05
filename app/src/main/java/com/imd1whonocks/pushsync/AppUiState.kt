package com.imd1whonocks.pushsync

enum class UserRole {
    SENDER_ACTIVE,
    RECEIVER_ACTIVE,
    UNREGISTERED
}

sealed class AppUiState {
    object Loading : AppUiState()
    object Working : AppUiState()

    data class Unregistered(val error: String? = null) : AppUiState()

    data class SenderActive(
        val pairingId: String,
        val senderId: String,
        val pairingCode: String
    ) : AppUiState()

    data class ReceiverActive(
        val pairingId: String,
        val receiverId: String
        // You'd add other relevant data here, but the code is the key for UI
    ) : AppUiState()
}