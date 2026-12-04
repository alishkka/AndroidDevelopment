package com.example.capitallog.presentation.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.R
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

// Route: создаёт ViewModel, запрашивает разрешение и передаёт события в карточку.
@Composable
fun InvestmentReminderRoute(viewModelStoreOwner: ViewModelStoreOwner) {
    val context = LocalContext.current
    // ViewModel привязана к Activity, а не к экрану: таймер продолжает идти,
    // даже если пользователь вышел из калькулятора, и уведомление всё равно придёт.
    val viewModel: InvestmentReminderViewModel = koinViewModel(
        viewModelStoreOwner = viewModelStoreOwner,
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val title = stringResource(R.string.reminder_notification_title)
    val text = stringResource(R.string.reminder_notification_text)

    // Системный диалог «Разрешить уведомления?» и обработка ответа.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.onStart(title, text) else viewModel.onPermissionDenied()
    }

    InvestmentReminderCard(
        uiState = state,
        onMinutesChange = viewModel::onMinutesChange,
        onStart = {
            if (needsNotificationPermission(context)) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onStart(title, text)
            }
        },
        onStop = viewModel::onStop,
        onOpenSettings = { openNotificationSettings(context) },
    )
}

@Composable
fun InvestmentReminderCard(
    uiState: ReminderUiState,
    onMinutesChange: (String) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.small),
        ) {
            Text(
                stringResource(R.string.reminder_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                stringResource(R.string.reminder_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (uiState.isRunning) {
                Text(
                    formatTime(uiState.secondsLeft),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
                ) { Text(stringResource(R.string.reminder_stop)) }
            } else {
                OutlinedTextField(
                    value = uiState.minutes,
                    onValueChange = onMinutesChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.reminder_minutes)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(Spacing.touchTarget),
                ) { Text(stringResource(R.string.reminder_start)) }
            }

            if (uiState.isFinished && uiState.error == null) {
                Text(
                    stringResource(R.string.reminder_done),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            uiState.error?.let { error ->
                Text(
                    stringResource(
                        when (error) {
                            ReminderError.InvalidMinutes -> R.string.reminder_error_minutes
                            ReminderError.PermissionDenied -> R.string.reminder_error_permission
                            ReminderError.NotificationFailed -> R.string.reminder_error_failed
                        },
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
                if (error == ReminderError.PermissionDenied) {
                    Row {
                        TextButton(onClick = onOpenSettings) {
                            Text(stringResource(R.string.reminder_open_settings))
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String =
    String.format(Locale.US, "%02d:%02d", totalSeconds / 60, totalSeconds % 60)

private fun needsNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED

// После «Не разрешать» система больше не показывает диалог — ведём в настройки.
private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
    }
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

@Preview(showBackground = true)
@Composable
private fun InvestmentReminderCardPreview() {
    CapitalLogTheme {
        InvestmentReminderCard(ReminderUiState(isRunning = true, secondsLeft = 75), {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun InvestmentReminderCardErrorPreview() {
    CapitalLogTheme {
        InvestmentReminderCard(ReminderUiState(error = ReminderError.PermissionDenied), {}, {}, {}, {})
    }
}
