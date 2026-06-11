package com.example.message.repository

import com.example.message.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun login(email: String, password: String): Result<Unit>
    suspend fun signup(username: String, email: String, password: String): Result<Unit>
    suspend fun logout()
}
