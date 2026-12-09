package com.example.license

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LicenseViewModel(application: Application) : AndroidViewModel(application) {

  private val repo = LicenseRepository(application)

  private val _state = MutableStateFlow(LicenseState.UNKNOWN)
  val state: StateFlow<LicenseState> = _state.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _deviceId = MutableStateFlow("")
  val deviceId: StateFlow<String> = _deviceId.asStateFlow()

  init {
    _deviceId.value = repo.getDeviceId()
    refresh(forceOnline = true)
  }

  fun refresh(forceOnline: Boolean = false) {
    viewModelScope.launch {
      _isLoading.value = true
      _message.value = null
      try {
        _state.value = repo.resolveState(forceOnline = forceOnline)
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun activate(key: String) {
    if (key.isBlank()) {
      _message.value = "Please enter a license key"
      return
    }
    viewModelScope.launch {
      _isLoading.value = true
      _message.value = null
      try {
        val result = repo.checkLicense(key.trim().uppercase(), action = "activate")
        if (result.ok) {
          repo.saveLicense(key.trim().uppercase(), result.expiry)
          _state.value = LicenseState.VALID
          _message.value = null
        } else {
          _state.value = LicenseState.INVALID
          _message.value = result.message
        }
      } catch (e: Exception) {
        _message.value = e.message ?: "Activation failed"
      } finally {
        _isLoading.value = false
      }
    }
  }

  fun clearAndShowActivation() {
    viewModelScope.launch {
      repo.clearLicense()
      _state.value = LicenseState.NOT_ACTIVATED
      _message.value = null
    }
  }
}
