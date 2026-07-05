package com.imd1whonocks.pushsync

interface AppDataStore {
    suspend fun getDeviceId(): String?
    suspend fun saveDeviceId(id: String)
    suspend fun getFCMToken(): String?
    suspend fun saveFCMToken(token: String)
    suspend fun getSavedUserRole(): UserRole
    suspend fun getPairingId(): String?
    suspend fun savePairingKeys(documentId: String?, role: UserRole, pairingCode: String)
    suspend fun getPairingCode(): String?
    suspend fun clearAllPairingKeys()
}
