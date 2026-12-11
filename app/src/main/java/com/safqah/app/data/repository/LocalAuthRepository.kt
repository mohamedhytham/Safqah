package com.safqah.app.data.repository

import android.content.SharedPreferences
import com.safqah.app.domain.model.UserProfile
import com.safqah.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LocalAuthRepository(private val prefs: SharedPreferences) : AuthRepository {

    private val state = MutableStateFlow(load())
    override val user: StateFlow<UserProfile?> = state

    override fun saveUser(user: UserProfile) {
        prefs.edit()
            .putString("user_name", user.name)
            .putString("user_email", user.email)
            .putString("user_photo", user.photoUrl)
            .apply()
        state.value = user
    }

    override fun signOut() {
        prefs.edit().remove("user_name").remove("user_email").remove("user_photo").apply()
        state.value = null
    }

    private fun load(): UserProfile? {
        val email = prefs.getString("user_email", null) ?: return null
        return UserProfile(
            name = prefs.getString("user_name", null) ?: email.substringBefore("@"),
            email = email,
            photoUrl = prefs.getString("user_photo", null),
        )
    }
}
