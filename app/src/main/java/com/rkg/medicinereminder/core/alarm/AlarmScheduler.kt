package com.rkg.medicinereminder.core.alarm

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder

interface AlarmScheduler {

    fun schedule(reminder: DoseReminder)
    fun cancel(reminder: DoseReminder)
}