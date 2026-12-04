package com.maktab.alkhatt.ui.pin

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.repository.SettingsRepository
import com.maktab.alkhatt.utils.PinSecurity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class PinLockViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _pinEnabled = MutableStateFlow(false)
    val pinEnabled: Flow<Boolean> = _pinEnabled.asStateFlow()

    private val _pinVerified = MutableStateFlow(false)
    val pinVerified: Flow<Boolean> = _pinVerified.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: Flow<String?> = _error.asStateFlow()

    private val _requiresPinEntry = MutableStateFlow(false)
    val requiresPinEntry: Flow<Boolean> = _requiresPinEntry.asStateFlow()

    init {
        loadPinState()
    }

    private fun loadPinState() {
        viewModelScope.launch {
            val enabled = settingsRepository.pinEnabled.first()
            _pinEnabled.value = enabled
            if (enabled) {
                _requiresPinEntry.value = true
            }
        }
    }

    fun verifyPin(inputPin: String) {
        viewModelScope.launch {
            val storedHash = settingsRepository.pinHash.first()
            storedHash?.let { hash ->
                if (PinSecurity.verifyPin(hash, inputPin)) {
                    _pinVerified.value = true
                    _requiresPinEntry.value = false
                    _error.value = null
                } else {
                    _error.value = "رمز PIN غير صحيح"
                }
            } ?: run {
                _error.value = "لا يوجد رمز PIN محدد"
            }
        }
    }

    fun createPin(pin: String, confirmPin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _error.value = "يجب أن يكون رمز PIN 4 أرقام"
            return
        }
        if (pin != confirmPin) {
            _error.value = "رمزا PIN غير متطابقين"
            return
        }
        viewModelScope.launch {
            val hash = PinSecurity.hashPin(pin)
            settingsRepository.setPinHash(hash)
            settingsRepository.setPinEnabled(true)
            _pinEnabled.value = true
            _pinVerified.value = true
            _requiresPinEntry.value = false
            _error.value = null
        }
    }

    fun changePin(currentPin: String, newPin: String, confirmPin: String) {
        viewModelScope.launch {
            val storedHash = settingsRepository.pinHash.first()
            storedHash?.let { hash ->
                if (!PinSecurity.verifyPin(hash, currentPin)) {
                    _error.value = "رمز PIN الحالي غير صحيح"
                    return@launch
                }
                if (newPin.length != 4 || !newPin.all { it.isDigit() }) {
                    _error.value = "يجب أن يكون رمز PIN الجديد 4 أرقام"
                    return@launch
                }
                if (newPin != confirmPin) {
                    _error.value = "رمزا PIN الجديد غير متطابقين"
                    return@launch
                }
                val newHash = PinSecurity.hashPin(newPin)
                settingsRepository.setPinHash(newHash)
                _error.value = null
            }
        }
    }

    fun removePin() {
        viewModelScope.launch {
            settingsRepository.setPinHash(null)
            settingsRepository.setPinEnabled(false)
            _pinEnabled.value = false
            _pinVerified.value = true
            _requiresPinEntry.value = false
        }
    }

    fun resetPinWithDataClear() {
        viewModelScope.launch {
            settingsRepository.setPinHash(null)
            settingsRepository.setPinEnabled(false)
            _pinEnabled.value = false
            _pinVerified.value = true
            _requiresPinEntry.value = false
        }
    }

    fun onAppResume() {
        viewModelScope.launch {
            val enabled = settingsRepository.pinEnabled.first()
            if (enabled && !_pinVerified.value) {
                _requiresPinEntry.value = true
            }
        }
    }
}