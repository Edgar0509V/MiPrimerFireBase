package com.example.miprimerfirebase.model.service.impl

import com.example.miprimerfirebase.model.service.AccountService
import com.example.miprimerfirebase.model.service.User
import com.example.miprimerfirebase.model.service.module.trace
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AccountServiceImpl : AccountService {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    override val currentUser: Flow<User>
        get() = callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                trySend(User(auth.currentUser?.uid ?: "", auth.currentUser?.isAnonymous ?: true))
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }

    override val hasUser: Boolean
        get() = auth.currentUser != null

    override val currentUserId: String
        get() = auth.currentUser?.uid.orEmpty()

    override suspend fun authenticate(email: String, password: String) {
        trace(AUTH_TRACE) {
            auth.signInWithEmailAndPassword(email, password).await()
        }
    }

    override suspend fun signUp(email: String, password: String) {
        trace(SIGN_UP_TRACE) {
            auth.createUserWithEmailAndPassword(email, password).await()
        }
    }

    override suspend fun sendRecoveryEmail(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun createAnonymousAccount() {
        trace(ANON_TRACE) {
            auth.signInAnonymously().await()
        }
    }

    override suspend fun linkAccount(email: String, password: String) {
        trace(LINK_TRACE) {
            val credential = EmailAuthProvider.getCredential(email, password)
            auth.currentUser?.linkWithCredential(credential)?.await()
        }
    }

    override suspend fun deleteAccount() {
        auth.currentUser?.delete()?.await()
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    companion object {
        private const val AUTH_TRACE = "authenticateTrace"
        private const val ANON_TRACE = "anonymousTrace"
        private const val LINK_TRACE = "linkAccountTrace"
        private const val SIGN_UP_TRACE = "signUpTrace"
    }
}
