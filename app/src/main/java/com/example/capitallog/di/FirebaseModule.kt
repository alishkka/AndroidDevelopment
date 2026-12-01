package com.example.capitallog.di

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.messaging
import org.koin.dsl.module

// Единственное место, где мы обращаемся к Firebase.* напрямую.
// Репозитории получают эти объекты через конструктор.
val firebaseModule = module {
    single { Firebase.auth }
    single { Firebase.firestore }
    single { Firebase.analytics }
    single { Firebase.messaging }
}
