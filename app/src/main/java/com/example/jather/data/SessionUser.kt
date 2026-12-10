package com.example.jather.data

import android.content.Context
import com.example.jather.navigation.SessionRole

object SessionManager {
    private const val PREF_NAME = "jather_session"
    private const val KEY_USER_ID = "current_user_id"
    private const val KEY_USER_ROLE = "current_user_role"

    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun saveSession(userId: String, role: String) {
        val prefs = appContext?.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs?.edit()
            ?.putString(KEY_USER_ID, userId)
            ?.putString(KEY_USER_ROLE, role)
            ?.apply()
    }

    fun getUserId(): String? {
        val prefs = appContext?.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs?.getString(KEY_USER_ID, null)
    }

    fun clear() {
        val prefs = appContext?.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs?.edit()?.clear()?.apply()
    }
}

/**
 * The id of the signed-in user. In local Room-only mode, returns the stored local user id,
 * or demo ids when in Demo Mode.
 */
fun currentUserId(): String {
    val localId = SessionManager.getUserId()
    if (!localId.isNullOrBlank()) return localId
    return if (SessionRole.isSpecialist) "demo_specialist_uid" else "demo_client_uid"
}
