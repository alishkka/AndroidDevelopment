package com.example.capitallog.presentation.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capitallog.domain.repository.AuthRepository
import com.example.capitallog.domain.model.AuthError
import com.example.capitallog.domain.model.AuthException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    // Текст ошибки экран берёт из strings.xml по типу ошибки.
    val error: AuthError? = null,
    // true сразу после успешного входа/регистрации — экран уходит на главный.
    val isSignedIn: Boolean = false,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    // Нужен навигации, чтобы выбрать первый экран.
    val isSignedIn: Boolean get() = repository.currentUserId != null

    init {
        // Сессия восстановлена после перезапуска — обновим токен на всякий случай.
        if (isSignedIn) saveMessagingToken()
    }

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }

    fun signIn() = submit { email, password -> repository.signIn(email, password) }
    fun signUp() = submit { email, password -> repository.signUp(email, password) }

    private fun submit(action: suspend (String, String) -> Unit) {
        val email = _state.value.email.trim()
        val password = _state.value.password
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = AuthError.EmptyFields) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                action(email, password)
                _state.update { it.copy(isLoading = false, isSignedIn = true, password = "") }
                // SIS7 Step 6: сразу после входа сохраняем FCM-токен в users/{uid}.
                saveMessagingToken()
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthException) {
                _state.update { it.copy(isLoading = false, error = e.error) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = AuthError.Unknown) }
            }
        }
    }

    // Ошибка токена не мешает пользоваться приложением, поэтому только пишем в лог.
    private fun saveMessagingToken() {
        viewModelScope.launch {
            try {
                repository.saveMessagingToken()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("AuthViewModel", "Could not save FCM token", e)
            }
        }
    }

    fun signOut() {
        repository.signOut()
        _state.value = AuthUiState()
    }
}
