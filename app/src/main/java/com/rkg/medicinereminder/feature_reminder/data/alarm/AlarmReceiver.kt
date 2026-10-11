package com.rkg.medicinereminder.feature_reminder.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.usecase.ScheduleReminderUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class AlarmReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AlarmReceiverEntryPoint {
        fun scheduleReminderUseCase(): ScheduleReminderUseCase
        fun notificationHelper(): ReminderNotificationHelper
    }

    companion object {
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_MEDICINE_NAME = "medicine_name"
        const val EXTRA_DOSAGE = "dosage"
        const val EXTRA_MEDICINE_ID = "medicine_id"
        const val EXTRA_SCHEDULED_TIME = "scheduled_time"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(EXTRA_REMINDER_ID, -1)
        val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "Medicine"
        val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val medicineId = intent.getLongExtra(EXTRA_MEDICINE_ID, -1)
        val scheduledTime = intent.getLongExtra(EXTRA_SCHEDULED_TIME, -1)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val entryPoint = EntryPointAccessors.fromApplication(
                    context.applicationContext,
                    AlarmReceiverEntryPoint::class.java
                )

                // Show notification (with vibration preference respected)
                val notificationHelper = entryPoint.notificationHelper()
                notificationHelper.showReminderNotification(reminderId, medicineName, dosage)

                // Schedule next occurrence for tomorrow if medicineId is valid
                if (medicineId > 0) {
                    val scheduleReminderUseCase = entryPoint.scheduleReminderUseCase()
                    val baseTime = if (scheduledTime > 0) scheduledTime else System.currentTimeMillis()
                    val nextScheduledTime = Instant.ofEpochMilli(baseTime)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime()
                        .plusDays(1)
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

                    scheduleReminderUseCase(
                        DoseReminder(
                            medicineId = medicineId,
                            medicineName = medicineName,
                            dosage = dosage,
                            scheduledTimeMillis = nextScheduledTime
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
