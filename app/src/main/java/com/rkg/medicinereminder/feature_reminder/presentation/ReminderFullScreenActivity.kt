package com.rkg.medicinereminder.feature_reminder.presentation

import android.app.KeyguardManager
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.rkg.medicinereminder.core.util.VibrationHelper
import com.rkg.medicinereminder.feature_reminder.data.alarm.AlarmReceiver
import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import com.rkg.medicinereminder.ui.theme.BackgroundSoft
import com.rkg.medicinereminder.ui.theme.MedicinereminderTheme
import com.rkg.medicinereminder.ui.theme.OnTealPrimary
import com.rkg.medicinereminder.ui.theme.SurfaceCard
import com.rkg.medicinereminder.ui.theme.SurfaceCardBorder
import com.rkg.medicinereminder.ui.theme.TealPrimary
import com.rkg.medicinereminder.ui.theme.TealPrimaryLight
import com.rkg.medicinereminder.ui.theme.TextPrimary
import com.rkg.medicinereminder.ui.theme.TextSecondary
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderFullScreenActivity : ComponentActivity() {

    @Inject
    lateinit var vibrationHelper: VibrationHelper

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Makes the screen appear over the lock screen and wakes the device.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        lifecycleScope.launch {
            val settings = settingsRepository.getSettings().first()
            if (settings.vibrationEnabled) {
                vibrationHelper.startAlarmVibration()
            }
        }

        val reminderId = intent.getLongExtra(AlarmReceiver.EXTRA_REMINDER_ID, -1)
        val medicineName = intent.getStringExtra(AlarmReceiver.EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent.getStringExtra(AlarmReceiver.EXTRA_DOSAGE) ?: ""

        setContent {
            MedicinereminderTheme(dynamicColor = false) {
                ReminderAlertScreen(
                    reminderId = reminderId,
                    medicineName = medicineName,
                    dosage = dosage,
                    onFinish = {
                        vibrationHelper.stopVibration()
                        finish()
                    }
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vibrationHelper.stopVibration()
    }

    override fun onDestroy() {
        super.onDestroy()
        vibrationHelper.stopVibration()
        if (isFinishing) {
            val reminderId = intent.getLongExtra(AlarmReceiver.EXTRA_REMINDER_ID, -1)
            if (reminderId != -1L) {
                val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                manager.cancel(reminderId.toInt())
            }
        }
    }
}

@Composable
private fun ReminderAlertScreen(
    reminderId: Long,
    medicineName: String,
    dosage: String,
    onFinish: () -> Unit,
    viewModel: ReminderViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isActionComplete) {
        onFinish()
        return
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(24.dp))
            Text("Time to take", style = MaterialTheme.typography.titleMedium)
            Text(medicineName, style = MaterialTheme.typography.headlineLarge)
            Text(dosage, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(48.dp))

            Button(
                onClick = { viewModel.onMarkTaken(reminderId) },
                modifier = Modifier.fillMaxWidth().height(64.dp)
            ) {
                Text("Taken", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { viewModel.onSnooze(reminderId) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Snooze 10 min", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            // A quieter button on purpose: skipping should be a deliberate choice, not a mis-tap.
            TextButton(
                onClick = { viewModel.onSkip(reminderId) },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Skip this dose", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun ReminderAlertContent(
    medicineName: String,
    dosage: String,
    onTakeMedicine: () -> Unit,
    onSnooze: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Scaffold(containerColor = BackgroundSoft) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                // Header badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TealPrimaryLight,
                    contentColor = TealPrimary,
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "MEDICINE REMINDER",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Pulsing Hero Graphic
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(150.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(135.dp * pulseScale)
                            .clip(CircleShape)
                            .background(TealPrimary.copy(alpha = pulseAlpha * 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(TealPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Medication,
                            contentDescription = null,
                            modifier = Modifier.size(52.dp),
                            tint = OnTealPrimary
                        )
                    }
                }

                // Medicine Details Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, SurfaceCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Time to take your dose",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = medicineName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        if (dosage.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = TealPrimaryLight,
                                contentColor = TealPrimary
                            ) {
                                Text(
                                    text = dosage,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Button(
                    onClick = onTakeMedicine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealPrimary,
                        contentColor = OnTealPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Take Medicine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, TealPrimary),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TealPrimary
                    )
                ) {
                    Icon(
                        Icons.Default.Snooze,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Snooze 10 Minutes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReminderAlertScreenPreview() {
    MedicinereminderTheme(dynamicColor = false) {
        ReminderAlertContent(
            medicineName = "Aspirin",
            dosage = "100mg • Take with food",
            onTakeMedicine = {},
            onSnooze = {}
        )
    }
}
