package com.rkg.medicinereminder

import android.app.Application
import com.rkg.medicinereminder.feature_reminder.data.alarm.ReminderNotificationHelper
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MedicineApplication : Application() {

    @Inject
    lateinit var reminderNotificationHelper: ReminderNotificationHelper

    override fun onCreate() {
        super.onCreate()
        reminderNotificationHelper.createNotificationChannel()
    }
}