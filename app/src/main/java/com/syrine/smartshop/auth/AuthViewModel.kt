package com.syrine.smartshop.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val uid: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repo: AuthRepository = AuthRepository(FirebaseAuth.getInstance())
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun signIn(email: String, password: String) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            val res = repo.signInWithEmail(email, password)
            if (res.isSuccess) {
                _state.value = AuthState.Success(res.getOrThrow())
            } else {
                _state.value = AuthState.Error(res.exceptionOrNull()?.localizedMessage ?: "Unknown error")
            }
        }
    }
}
