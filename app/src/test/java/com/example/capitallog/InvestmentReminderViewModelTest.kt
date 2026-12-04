package com.example.capitallog

import com.example.capitallog.domain.notification.ReminderNotifier
import com.example.capitallog.presentation.screens.InvestmentReminderViewModel
import com.example.capitallog.presentation.screens.ReminderError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class InvestmentReminderViewModelTest {
    private val fakeNotifier = object : ReminderNotifier {
        override fun show(title: String, text: String) = Unit
    }

    @Test fun invalidMinutesShowErrorAndDoNotStartTimer() {
        val vm = InvestmentReminderViewModel(fakeNotifier)
        listOf("", "abc", "0", "-5", "2000", "NaN").forEach { input ->
            vm.onMinutesChange(input)
            vm.onStart("title", "text")
            assertEquals(ReminderError.InvalidMinutes, vm.uiState.value.error)
            assertFalse(vm.uiState.value.isRunning)
        }
    }

    @Test fun editingMinutesClearsError() {
        val vm = InvestmentReminderViewModel(fakeNotifier)
        vm.onMinutesChange("0")
        vm.onStart("title", "text")
        vm.onMinutesChange("5")
        assertNull(vm.uiState.value.error)
    }

    @Test fun deniedPermissionIsReportedInState() {
        val vm = InvestmentReminderViewModel(fakeNotifier)
        vm.onPermissionDenied()
        assertEquals(ReminderError.PermissionDenied, vm.uiState.value.error)
    }
}
