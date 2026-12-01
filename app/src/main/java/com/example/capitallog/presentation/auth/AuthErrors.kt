package com.example.capitallog.presentation.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Переводим исключения Firebase в понятный текст — пользователь никогда не видит сырой e.message.
fun Throwable.toUserMessage(): String = when (this) {
    // WeakPassword наследует InvalidCredentials, поэтому проверяем его первым.
    is FirebaseAuthWeakPasswordException -> "Use at least 6 characters."
    is FirebaseAuthInvalidCredentialsException -> "Wrong email or password."
    is FirebaseAuthInvalidUserException -> "Wrong email or password."
    is FirebaseAuthUserCollisionException -> "This email already has an account."
    is FirebaseNetworkException -> "No connection. Try again."
    else -> "Something went wrong. Try again."
}
