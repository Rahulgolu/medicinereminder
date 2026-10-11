package com.rkg.medicinereminder.feature_reminder.data.alarm

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.rkg.medicinereminder.core.util.VibrationHelper
import com.rkg.medicinereminder.feature_reminder.presentation.ReminderFullScreenActivity
import com.rkg.medicinereminder.feature_settings.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ReminderNotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val vibrationHelper: VibrationHelper
) {
    companion object {
        const val CHANNEL_ID = "medicine_reminders_v2"
        private val VIBRATION_PATTERN = longArrayOf(0, 600, 400, 600, 400)
    }

    fun createNotificationChannel(vibrationEnabled: Boolean = true) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Medicine Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when it's time to take your medicine"
            enableVibration(vibrationEnabled)
            if (vibrationEnabled) {
                vibrationPattern = VIBRATION_PATTERN
            }
            setBypassDnd(true)

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()
            setSound(alarmSound, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("FullScreenIntentPolicy")
    suspend fun showReminderNotification(reminderId: Long, medicineName: String, dosage: String) {
        val settings = settingsRepository.getSettings().first()
        val vibrationEnabled = settings.vibrationEnabled

        createNotificationChannel(vibrationEnabled)

        val fullScreenIntent = Intent(context, ReminderFullScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY
            putExtra(AlarmReceiver.EXTRA_REMINDER_ID, reminderId)
            putExtra(AlarmReceiver.EXTRA_MEDICINE_NAME, medicineName)
            putExtra(AlarmReceiver.EXTRA_DOSAGE, dosage)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            reminderId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Time to take $medicineName")
            .setContentText(dosage)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setAutoCancel(true)
            .setOngoing(true)
            .setSound(alarmSound)

        if (vibrationEnabled) {
            builder.setVibrate(VIBRATION_PATTERN)
            vibrationHelper.startAlarmVibration()
        } else {
            builder.setVibrate(longArrayOf(0))
            vibrationHelper.stopVibration()
        }

        val notification = builder.build()
        notification.flags = notification.flags or Notification.FLAG_INSISTENT

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(reminderId.toInt(), notification)
    }
}
