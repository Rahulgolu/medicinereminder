package com.rkg.medicinereminder.feature_reminder.domain.sync

import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder

/** Reminder-owned contract. Whoever wants to mirror dose changes elsewhere implements it. */
interface DoseSyncGateway {
    fun onDoseChanged(reminder: DoseReminder)
    fun onDosesRemoved(reminderIds: List<Long>)
}