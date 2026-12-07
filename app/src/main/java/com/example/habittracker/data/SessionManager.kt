package com.example.habittracker.data

import android.content.Context

/**
 * Хранит id и логин вошедшего пользователя в SharedPreferences,
 * чтобы не вводить логин и пароль заново при каждом запуске приложения.
 */
class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    /** id вошедшего пользователя или -1, если вход не выполнен */
    val userId: Long
        get() = preferences.getLong(KEY_USER_ID, NO_USER)

    val login: String
        get() = preferences.getString(KEY_LOGIN, "") ?: ""

    fun isLoggedIn(): Boolean = userId != NO_USER

    fun save(userId: Long, login: String) {
        preferences.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_LOGIN, login)
            .apply()
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    companion object {
        const val PREFERENCES_NAME = "habit_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_LOGIN = "login"
        const val NO_USER = -1L
    }
}
