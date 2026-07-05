package com.imd1whonocks.pushsync

import retrofit2.http.*
import kotlinx.serialization.Serializable

@Serializable data class SenderRegistrationRequest(val senderDeviceId: String)
@Serializable data class ReceiverRegistrationRequest(val pairingCode: String, val receiverDeviceId: String, val fcmToken: String)

@Serializable data class SenderRegistrationResponse(val pairingCode: String, val pairingId: String, val message: String)
@Serializable data class ReceiverRegistrationResponse(val senderDeviceId: String, val pairingId: String, val message: String)

@Serializable data class RelayNotificationRequest(val senderDeviceId: String, val pairingId: String, val notificationData: Map<String, String?>)
@Serializable data class RelayNotificationResponse(val error: String?)

interface RelayApiService {
    @POST("registerSender")
    suspend fun registerSender(@Body request: SenderRegistrationRequest): SenderRegistrationResponse

    @POST("pairReceiver")
    suspend fun pairReceiver(@Body request: ReceiverRegistrationRequest): ReceiverRegistrationResponse

    @POST("relayNotification")
    suspend fun relayNotification(@Body request: RelayNotificationRequest): RelayNotificationResponse
}