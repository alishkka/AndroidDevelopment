package com.example.capitallog.domain.notification

// Абстракция над уведомлениями: ViewModel не знает про Android API,
// а в тестах её можно подменить фейком.
interface ReminderNotifier {
    // Бросает SecurityException, если уведомления запрещены пользователем.
    fun show(title: String, text: String)
}
