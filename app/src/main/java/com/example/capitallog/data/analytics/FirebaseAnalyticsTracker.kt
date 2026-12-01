package com.example.capitallog.data.analytics

import com.example.capitallog.domain.analytics.AnalyticsTracker
import com.example.capitallog.domain.model.TransactionType
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

// FirebaseAnalytics приходит из Koin (firebaseModule) через конструктор.
class FirebaseAnalyticsTracker(private val analytics: FirebaseAnalytics) : AnalyticsTracker {

    override fun logScreenView(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    // Свои события: имя — буквы, цифры и "_", до 40 символов, без префиксов firebase_/google_/ga_.
    // Единственный параметр — тип операции ("income" / "expense").
    override fun logTransactionAdded(type: TransactionType) = log(EVENT_ADDED, type)
    override fun logTransactionUpdated(type: TransactionType) = log(EVENT_UPDATED, type)
    override fun logTransactionDeleted(type: TransactionType) = log(EVENT_DELETED, type)

    private fun log(event: String, type: TransactionType) {
        analytics.logEvent(event) {
            param(PARAM_TYPE, type.name.lowercase())
        }
    }

    private companion object {
        const val EVENT_ADDED = "transaction_added"
        const val EVENT_UPDATED = "transaction_updated"
        const val EVENT_DELETED = "transaction_deleted"
        const val PARAM_TYPE = "type"
    }
}
