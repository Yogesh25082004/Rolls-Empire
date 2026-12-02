package com.rollsempire.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.rollsempire.app.data.local.dao.UserDao
import com.rollsempire.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val isLoggedIn: Boolean = false,
    val name: String = "",
    val phoneNumber: String = ""
)

class UserRepository(
    private val context: Context,
    private val userDao: UserDao
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("rolls_user_prefs", Context.MODE_PRIVATE)

    private val _userSession = MutableStateFlow(
        UserSession(
            isLoggedIn = prefs.getBoolean("is_logged_in", false),
            name = prefs.getString("user_name", "") ?: "",
            phoneNumber = prefs.getString("user_phone", "") ?: ""
        )
    )
    val userSession: StateFlow<UserSession> = _userSession.asStateFlow()

    suspend fun login(phone: String, passwordHash: String): Boolean {
        val user = userDao.getUserByPhone(phone)
        if (user != null && user.passwordHash == passwordHash) {
            saveSession(user.name, user.phoneNumber)
            return true
        }
        return false
    }

    suspend fun register(name: String, phone: String, passwordHash: String): Boolean {
        val existing = userDao.getUserByPhone(phone)
        if (existing != null) return false
        
        val newUser = UserEntity(phoneNumber = phone, name = name, passwordHash = passwordHash)
        userDao.insertUser(newUser)
        saveSession(name, phone)
        return true
    }

    private fun saveSession(name: String, phone: String) {
        prefs.edit()
            .putBoolean("is_logged_in", true)
            .putString("user_name", name)
            .putString("user_phone", phone)
            .apply()
        _userSession.value = UserSession(true, name, phone)
    }

    fun logout() {
        prefs.edit().clear().apply()
        _userSession.value = UserSession()
    }
}
