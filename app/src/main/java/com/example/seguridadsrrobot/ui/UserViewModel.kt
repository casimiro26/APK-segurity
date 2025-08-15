package com.example.seguridadsrrobot.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.seguridadsrrobot.data.ServiceLocator
import com.example.seguridadsrrobot.data.UserEntity
import com.example.seguridadsrrobot.prefs.UserPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UserUiState(
    val currentUserId: Long? = null,
    val displayName: String? = null,
    val isRegistered: Boolean = false,
    val welcomeMessage: String? = null
)

class UserViewModel(app: Application) : AndroidViewModel(app) {
    private val db = ServiceLocator.provideDatabase(app)
    private val prefs = UserPrefs.get(app)

    private val _manualWelcomeTrigger = MutableStateFlow(false)

    val uiState: StateFlow<UserUiState> =
        combine(
            prefs.currentUserId,
            db.userDao().observeUser(1) // placeholder; actual observe will use current id
        ) { userId, userFromDb ->
            val name = userFromDb?.displayName
            val registered = userId != null && name != null
            UserUiState(
                currentUserId = userId,
                displayName = name,
                isRegistered = registered,
                welcomeMessage = if (registered && _manualWelcomeTrigger.value) "¡Bienvenido, ${name}!" else null
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserUiState())

    fun register(username: String, displayName: String, email: String = "", password: String = "") {
        viewModelScope.launch {
            val id = db.userDao().upsert(UserEntity(
                username = username, 
                displayName = displayName,
                email = email,
                password = password
            ))
            prefs.setCurrentUserId(id)
            _manualWelcomeTrigger.value = true
        }
    }

    fun signOut() {
        viewModelScope.launch {
            prefs.clearCurrentUserId()
        }
    }
}


