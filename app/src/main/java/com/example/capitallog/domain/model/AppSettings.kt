package com.example.capitallog.domain.model

// Domain
// User settings. null means "not chosen yet": follow the system theme / device language.
data class AppSettings(
    val darkTheme: Boolean? = null,
    val languageCode: String? = null,
)
