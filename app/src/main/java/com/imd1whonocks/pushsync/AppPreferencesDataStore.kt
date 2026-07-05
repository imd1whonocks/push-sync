package com.imd1whonocks.pushsync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object DataStoreKeys {
    // Permanent ID for the device (Sender/Receiver)
    val DEVICE_ID_KEY = stringPreferencesKey("device_id")

    // The user's current role: SENDER_ACTIVE, RECEIVER_ACTIVE, UNREGISTERED
    val USER_ROLE_KEY = stringPreferencesKey("user_role")

    // The Firestore Document ID (Only saved by the Sender for direct lookup)
    val PAIRING_ID_KEY = stringPreferencesKey("pairing_id")

    // The last known FCM token (saved by the app when fetched)
    val FCM_TOKEN_KEY = stringPreferencesKey("fcm_token")

    // The pairing code to be visible on sender side
    val PAIRING_CODE_KEY = stringPreferencesKey("pairing_code")
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_prefs")

class AppPreferencesDataStore(private val context: Context): AppDataStore {
    override suspend fun getDeviceId(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[DataStoreKeys.DEVICE_ID_KEY] }
            .first()
    }

    override suspend fun saveDeviceId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[DataStoreKeys.DEVICE_ID_KEY] = id
        }
    }

    override suspend fun getFCMToken(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[DataStoreKeys.FCM_TOKEN_KEY] }
            .first()
    }

    override suspend fun saveFCMToken(token: String) {
        context.dataStore.edit { preferences ->
            preferences[DataStoreKeys.FCM_TOKEN_KEY] = token
        }
    }

    override suspend fun getSavedUserRole(): UserRole {
        val roleString = context.dataStore.data
            .map { preferences -> preferences[DataStoreKeys.USER_ROLE_KEY] }
            .first()
        return try {
            roleString?.let { UserRole.valueOf(it) } ?: UserRole.UNREGISTERED
        } catch (e: IllegalArgumentException) {
            // Handle case where a saved string doesn't match a UserRole enum value
            UserRole.UNREGISTERED
        }
    }

    override suspend fun getPairingId(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[DataStoreKeys.PAIRING_ID_KEY] }
            .first()
    }

    override suspend fun savePairingKeys(documentId: String?, role: UserRole, pairingCode: String) {
        context.dataStore.edit { preferences ->
            preferences[DataStoreKeys.USER_ROLE_KEY] = role.name
            preferences[DataStoreKeys.PAIRING_CODE_KEY] = pairingCode
            if (documentId != null) {
                preferences[DataStoreKeys.PAIRING_ID_KEY] = documentId
            } else {
                preferences.remove(DataStoreKeys.PAIRING_ID_KEY)
            }
        }
    }

    override suspend fun getPairingCode(): String? {
        return context.dataStore.data
            .map { preferences -> preferences[DataStoreKeys.PAIRING_CODE_KEY] }
            .first()
    }

    override suspend fun clearAllPairingKeys() {
        context.dataStore.edit { preferences ->
            preferences.remove(DataStoreKeys.PAIRING_ID_KEY)
            preferences[DataStoreKeys.USER_ROLE_KEY] = UserRole.UNREGISTERED.name
        }
    }
}