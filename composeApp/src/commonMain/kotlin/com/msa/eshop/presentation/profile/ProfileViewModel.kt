package com.msa.eshop.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.core.Validators
import com.msa.eshop.domain.model.User
import com.msa.eshop.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val user: StateFlow<User?> =
        authRepository.user.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val biometricEnabled: StateFlow<Boolean> =
        authRepository.biometricEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _securityMessage = MutableStateFlow<String?>(null)
    val securityMessage: StateFlow<String?> = _securityMessage

    fun setBiometricEnabled(enabled: Boolean) = viewModelScope.launch {
        _securityMessage.value = null
        when (val result = authRepository.setBiometricEnabled(enabled)) {
            is AppResult.Success -> _securityMessage.value = if (enabled) "ورود بیومتریک فعال شد" else "ورود بیومتریک غیرفعال شد"
            is AppResult.Error -> _securityMessage.value = result.message
        }
    }

    fun logout() = viewModelScope.launch { authRepository.logout() }
}

data class ChangePasswordUiState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class ChangePasswordViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state

    fun onOldChanged(value: String) = _state.update { it.copy(oldPassword = value, error = null, success = false) }
    fun onNewChanged(value: String) = _state.update { it.copy(newPassword = value, error = null, success = false) }
    fun onConfirmChanged(value: String) = _state.update { it.copy(confirmPassword = value, error = null, success = false) }

    fun submit() = viewModelScope.launch {
        val s = _state.value
        Validators.passwordChange(s.oldPassword, s.newPassword, s.confirmPassword)?.let { message ->
            _state.update { it.copy(error = message) }
            return@launch
        }
        _state.update { it.copy(loading = true, error = null, success = false) }
        when (val result = authRepository.changePassword(s.oldPassword, s.newPassword)) {
            is AppResult.Success -> _state.update { ChangePasswordUiState(success = true) }
            is AppResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
        }
    }
}
