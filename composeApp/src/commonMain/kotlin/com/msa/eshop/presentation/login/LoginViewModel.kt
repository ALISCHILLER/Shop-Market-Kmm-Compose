package com.msa.eshop.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msa.eshop.core.AppResult
import com.msa.eshop.core.Validators
import com.msa.eshop.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val customerCode: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
    val biometricEnabled: Boolean = false,
    val hasSavedSession: Boolean = false,
    val biometricInProgress: Boolean = false
) {
    val canUseBiometric: Boolean get() = biometricEnabled && hasSavedSession && !loggedIn
}

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    init {
        viewModelScope.launch {
            combine(
                authRepository.isLoggedIn,
                authRepository.biometricEnabled,
                authRepository.hasSavedSession
            ) { loggedIn, biometricEnabled, hasSavedSession ->
                Triple(loggedIn, biometricEnabled, hasSavedSession)
            }.collect { (loggedIn, biometricEnabled, hasSavedSession) ->
                _state.update {
                    it.copy(
                        loggedIn = loggedIn,
                        biometricEnabled = biometricEnabled,
                        hasSavedSession = hasSavedSession
                    )
                }
            }
        }
        viewModelScope.launch {
            authRepository.restoreSession(forceUnlock = false)
        }
    }

    fun onCustomerCodeChanged(value: String) = _state.update { it.copy(customerCode = value, error = null) }
    fun onPasswordChanged(value: String) = _state.update { it.copy(password = value, error = null) }

    fun login() = viewModelScope.launch {
        val s = _state.value
        Validators.required(s.customerCode, "کد مشتری")?.let { message ->
            _state.update { it.copy(error = message) }
            return@launch
        }
        Validators.required(s.password, "رمز عبور")?.let { message ->
            _state.update { it.copy(error = message) }
            return@launch
        }

        _state.update { it.copy(loading = true, error = null) }
        when (val result = authRepository.login(s.customerCode.trim(), s.password)) {
            is AppResult.Success -> _state.update { it.copy(loading = false, loggedIn = true, password = "") }
            is AppResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
        }
    }

    fun loginWithBiometric() = viewModelScope.launch {
        _state.update { it.copy(biometricInProgress = true, error = null) }
        when (val result = authRepository.authenticateWithBiometric()) {
            is AppResult.Success -> _state.update { it.copy(biometricInProgress = false, loggedIn = true) }
            is AppResult.Error -> _state.update { it.copy(biometricInProgress = false, error = result.message) }
        }
    }
}
