package com.example.miprimerfirebase.model.service

import kotlinx.coroutines.flow.Flow

data class User(val id: String = "", val isAnonymous: Boolean = true)

interface AccountService {
    val currentUser: Flow<User>
    val hasUser: Boolean
    val currentUserId: String

    suspend fun authenticate(email: String, password: String): Unit
    suspend fun signUp(email: String, password: String): Unit
    suspend fun sendRecoveryEmail(email: String): Unit
    suspend fun createAnonymousAccount(): Unit
    suspend fun linkAccount(email: String, password: String): Unit
    suspend fun deleteAccount(): Unit
    suspend fun signOut(): Unit
}
