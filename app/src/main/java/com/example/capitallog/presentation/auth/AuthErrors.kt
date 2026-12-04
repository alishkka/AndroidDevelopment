package com.example.capitallog.presentation.auth

import androidx.annotation.StringRes
import com.example.capitallog.R
import com.example.capitallog.domain.model.AuthError

// Доменная ошибка → текст на языке интерфейса. Пользователь никогда не видит сырой e.message.
@StringRes
fun AuthError.messageRes(): Int = when (this) {
    AuthError.EmptyFields -> R.string.auth_error_empty
    AuthError.WeakPassword -> R.string.auth_error_weak_password
    AuthError.InvalidCredentials -> R.string.auth_error_invalid
    AuthError.EmailTaken -> R.string.auth_error_email_taken
    AuthError.Network -> R.string.auth_error_network
    AuthError.Unknown -> R.string.auth_error_unknown
}
