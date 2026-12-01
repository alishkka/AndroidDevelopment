package com.example.capitallog.domain.repository

// Абстракция авторизации: UI и ViewModel не знают, что под капотом Firebase.
interface AuthRepository {
    // uid вошедшего пользователя или null. Firebase хранит сессию сам,
    // поэтому после перезапуска приложения uid уже на месте.
    val currentUserId: String?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()

    // SIS7 Step 6: сохраняет FCM-токен устройства в users/{uid} (поле fcmToken).
    suspend fun saveMessagingToken()
}
