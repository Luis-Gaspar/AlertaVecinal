package com.example.alertavecinal.data.repository

import com.example.alertavecinal.domain.model.UserSession
import com.example.alertavecinal.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth
) : AuthRepository {

    override val currentUser: Flow<UserSession?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            val session = firebaseUser?.let { user ->
                UserSession(
                    uid = user.uid,
                    email = user.email.orEmpty()
                )
            }
            trySend(session)
        }
        auth.addAuthStateListener(authStateListener)
        awaitClose { auth.removeAuthStateListener(authStateListener) }
    }

    override fun getCurrentUserSync(): UserSession? {
        return auth.currentUser?.let { user ->
            UserSession(
                uid = user.uid,
                email = user.email.orEmpty()
            )
        }
    }

    override suspend fun login(email: String, password: String): Result<UserSession> {
        return runCatching {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw IllegalStateException("Usuario no encontrado tras iniciar sesión.")
            UserSession(
                uid = user.uid,
                email = user.email.orEmpty()
            )
        }
    }

    override suspend fun register(email: String, password: String): Result<UserSession> {
        return runCatching {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw IllegalStateException("Usuario no encontrado tras el registro.")
            UserSession(
                uid = user.uid,
                email = user.email.orEmpty()
            )
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }
}
