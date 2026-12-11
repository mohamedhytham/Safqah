package com.safqah.app.domain.repository

import com.safqah.app.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val user: StateFlow<UserProfile?>
    fun saveUser(user: UserProfile)
    fun signOut()
}
