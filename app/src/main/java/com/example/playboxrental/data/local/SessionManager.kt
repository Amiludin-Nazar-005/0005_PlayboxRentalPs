package com.example.playboxrental.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        idUser: Int,
        nama: String,
        email: String,
        role: String,
        noTelepon: String? = null
    ) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putInt(KEY_USER_ID, idUser)
            .putString(KEY_USER_NAME, nama)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_ROLE, role)
            .putString(KEY_USER_PHONE, noTelepon ?: "")
            .apply()
    }

    fun updateProfile(nama: String, email: String, noTelepon: String?, role: String) {
        prefs.edit()
            .putString(KEY_USER_NAME, nama)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_PHONE, noTelepon ?: "")
            .putString(KEY_USER_ROLE, role)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    fun getUserRole(): String = prefs.getString(KEY_USER_ROLE, "pelanggan") ?: "pelanggan"

    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "playbox_rental_session"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_PHONE = "user_phone"
    }
}
