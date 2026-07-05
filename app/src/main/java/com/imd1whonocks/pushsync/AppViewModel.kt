package com.imd1whonocks.pushsync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import java.util.UUID

@HiltViewModel
class AppViewModel @Inject constructor(
    private val dataStore: AppDataStore,
    private val apiService: RelayApiService
): ViewModel() {
    private val _uiState = MutableStateFlow<AppUiState>(AppUiState.Loading)
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private var pairingId: String? = null

    private var fcmToken: String? = null
    private var deviceId: String? = null
    private var activePairingCode: String? = null

    init {
        loadInitialState()
    }
    private fun loadInitialState() {
        viewModelScope.launch {
            deviceId = dataStore.getDeviceId() ?: UUID.randomUUID().toString().also {
                dataStore.saveDeviceId(it)
            }
            val savedRole = dataStore.getSavedUserRole()
            pairingId = dataStore.getPairingId()
            activePairingCode = dataStore.getPairingCode()

            _uiState.value = when(savedRole) {
                UserRole.SENDER_ACTIVE -> AppUiState.SenderActive(
                    pairingId!!,
                    deviceId!!,
                    activePairingCode!!
                )
                UserRole.RECEIVER_ACTIVE -> AppUiState.ReceiverActive(
                    pairingId!!,
                    deviceId!!
                )
                else -> AppUiState.Unregistered()
            }
        }
    }

    fun registerSender() {
        if (deviceId == null || _uiState.value is AppUiState.Working) return
        _uiState.value = AppUiState.Working
        viewModelScope.launch {
            try {
                val request = SenderRegistrationRequest(senderDeviceId = deviceId!!)
                val response = apiService.registerSender(request)
                dataStore.savePairingKeys(
                    documentId = response.pairingId,
                    role = UserRole.SENDER_ACTIVE,
                    pairingCode = response.pairingCode
                )
                _uiState.value = AppUiState.SenderActive(
                    response.pairingId,
                    deviceId!!,
                    response.pairingCode
                )
            } catch (e: Exception) {
                // Revert state on failure
                _uiState.value = AppUiState.Unregistered("Registration failed. Try again.")
                println("API Error: ${e.message}")
            }
        }
    }

    fun linkReceiver(code: String) {
        if (deviceId == null || _uiState.value is AppUiState.Working) return
        _uiState.value = AppUiState.Working
        viewModelScope.launch {
            try {
                fcmToken = dataStore.getFCMToken()
                val request = ReceiverRegistrationRequest(
                    pairingCode = code,
                    receiverDeviceId = deviceId!!,
                    fcmToken = fcmToken!!
                )

                val response = apiService.pairReceiver(request)
                dataStore.savePairingKeys(
                    pairingCode = code,
                    documentId = response.pairingId,
                    role = UserRole.RECEIVER_ACTIVE
                )
                _uiState.value = AppUiState.ReceiverActive(
                    pairingId!!,
                    deviceId!!
                )
            } catch (e: Exception) {
                _uiState.value = AppUiState.Unregistered("Linking failed: Invalid code or server error.")
                println("API Error: ${e}")
            }
        }
    }

    fun exitPairing() {
        viewModelScope.launch {

        }
    }
}