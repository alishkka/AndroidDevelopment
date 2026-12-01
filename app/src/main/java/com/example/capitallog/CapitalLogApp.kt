package com.example.capitallog

import android.app.Application
import com.example.capitallog.data.notification.createNotificationChannel
import com.example.capitallog.di.appModule
import com.example.capitallog.di.databaseModule
import com.example.capitallog.di.firebaseModule
import com.example.capitallog.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class CapitalLogApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@CapitalLogApp)
            modules(firebaseModule, networkModule, databaseModule, appModule)
        }
        // Канал нужен заранее: push в фоне FCM показывает сам, в этом канале.
        createNotificationChannel(this)
    }
}