package com.example.capitallog.domain.model

// Причины, по которым не удалось войти или зарегистрироваться.
// Domain не знает про исключения Firebase: data-слой переводит их в AuthError.
enum class AuthError {
    EmptyFields,
    WeakPassword,
    InvalidCredentials,
    EmailTaken,
    Network,
    Unknown,
}

class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(error.name, cause)
