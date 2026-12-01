package com.example.capitallog.data.repository

import android.util.Log
import com.example.capitallog.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

// FirebaseAuth, FirebaseFirestore и FirebaseMessaging приходят из Koin (firebaseModule).
class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging,
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() = auth.signOut()

    override suspend fun saveMessagingToken() {
        val uid = auth.currentUser?.uid ?: return
        val token = messaging.token.await()
        // Токен из Logcat вставляем в консоль: Messaging › Send test message.
        Log.d("FCM", "token: $token")
        // merge() — не затираем другие поля документа пользователя.
        db.collection("users").document(uid)
            .set(mapOf("fcmToken" to token), SetOptions.merge())
            .await()
    }
}
