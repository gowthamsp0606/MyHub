package com.gowth.myhub.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gowth.myhub.ui.notes.QuickCaptureNotificationManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gowth.myhub.data.preferences.ThemeMode
import com.gowth.myhub.data.preferences.UserPreferencesRepository
import com.gowth.myhub.reminder.AlarmScheduler
import com.gowth.myhub.ui.components.AppTopBar
import com.gowth.myhub.ui.components.PillChip
import com.gowth.myhub.ui.components.SectionCard
import com.gowth.myhub.ui.components.TonalIconButton
import com.gowth.myhub.ui.theme.hubColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    userPreferencesRepository: UserPreferencesRepository,
    currentThemeMode: ThemeMode,
    isAmoledBlack: Boolean,
    isDynamicColor: Boolean,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val isQuickCaptureEnabled by userPreferencesRepository.isQuickCaptureEnabled.collectAsStateWithLifecycle(initialValue = false)

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = "Settings",
            subtitle = "Preferences & Diagnostics",
            navigationIcon = {
                TonalIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onNavigateBack
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Appearance Section
            item {
                SectionCard(title = "Appearance") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Theme Mode",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Segmented control: Light | Dark | System
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PillChip(
                                selected = currentThemeMode == ThemeMode.SYSTEM,
                                onClick = {
                                    coroutineScope.launch {
                                        userPreferencesRepository.setThemeMode(ThemeMode.SYSTEM)
                                    }
                                },
                                label = "System",
                                modifier = Modifier.weight(1f)
                            )
                            PillChip(
                                selected = currentThemeMode == ThemeMode.LIGHT,
                                onClick = {
                                    coroutineScope.launch {
                                        userPreferencesRepository.setThemeMode(ThemeMode.LIGHT)
                                    }
                                },
                                label = "Light",
                                modifier = Modifier.weight(1f)
                            )
                            PillChip(
                                selected = currentThemeMode == ThemeMode.DARK,
                                onClick = {
                                    coroutineScope.launch {
                                        userPreferencesRepository.setThemeMode(ThemeMode.DARK)
                                    }
                                },
                                label = "Dark",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // AMOLED Black switch
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    coroutineScope.launch {
                                        userPreferencesRepository.setAmoledBlack(!isAmoledBlack)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AMOLED True Black",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Pure #000000 background to save battery on OLED screens",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isAmoledBlack,
                                onCheckedChange = { checked ->
                                    coroutineScope.launch {
                                        userPreferencesRepository.setAmoledBlack(checked)
                                    }
                                }
                            )
                        }

                        // Dynamic Color (Material You on Android 12+)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.hubColors.cardBorder
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        coroutineScope.launch {
                                            userPreferencesRepository.setDynamicColor(!isDynamicColor)
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Dynamic Color (Material You)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Derive tones from your system wallpaper (Android 12+)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = isDynamicColor,
                                    onCheckedChange = { checked ->
                                        coroutineScope.launch {
                                            userPreferencesRepository.setDynamicColor(checked)
                                        }
                                    }
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.hubColors.cardBorder
                        )

                        // Quick Capture persistent notification toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    coroutineScope.launch {
                                        val next = !isQuickCaptureEnabled
                                        userPreferencesRepository.setQuickCaptureEnabled(next)
                                        QuickCaptureNotificationManager.updateNotification(context, next)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Quick Capture Notification",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Show ongoing notification bar to capture notes anytime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isQuickCaptureEnabled,
                                onCheckedChange = { checked ->
                                    coroutineScope.launch {
                                        userPreferencesRepository.setQuickCaptureEnabled(checked)
                                        QuickCaptureNotificationManager.updateNotification(context, checked)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Reminder Reliability Section (Xiaomi/MIUI/HyperOS focus)
            item {
                SectionCard(title = "Reminder Reliability") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.hubColors.warningContainer.copy(alpha = 0.5f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.hubColors.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.hubColors.warning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Xiaomi / HyperOS / MIUI Setup",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.hubColors.onWarning
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Xiaomi and HyperOS aggressively close background apps. To guarantee alarms ring while the screen is locked:\n" +
                                            "1. Autostart: Turn ON in App Info.\n" +
                                            "2. Battery Saver: Set to 'No restrictions'.\n" +
                                            "3. Exact Alarms: Ensure permitted in Settings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.hubColors.onWarning
                                )
                            }
                        }

                        // Button: Open App Info / Battery Settings
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open App Details & Battery Settings")
                        }

                        // Button: Test reminder in 10 seconds
                        FilledTonalButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                AlarmScheduler.scheduleTestReminder(context, delaySeconds = 10L)
                                Toast.makeText(
                                    context,
                                    "Test reminder scheduled for 10 seconds! Lock your phone now to test.",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Test Reminder in 10 Seconds")
                        }
                    }
                }
            }

            // About Section
            item {
                SectionCard(title = "About MyHub") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MyHub v1.0 • Stage 1B",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Private offline life management system built with Jetpack Compose, Material 3, and Room. Zero internet permissions required.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
