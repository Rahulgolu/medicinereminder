package com.rkg.medicinereminder.feature_family.domain.repository

import android.util.Log
import com.rkg.medicinereminder.core.di.ApplicationScope
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseReminder
import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Fire-and-forget: returns instantly, so the alarm/save flow never waits on the network. */
class FamilyDoseSyncGateway @Inject constructor(
    private val repository: FamilyRepository,
    @ApplicationScope private val appScope: CoroutineScope
) : DoseSyncGateway {

    override fun onDoseChanged(reminder: DoseReminder) {
        appScope.launch {
            repository.reportDose(reminder)
                .onFailure { Log.w("FamilySync", "reportDose failed: ${it.message}") }
        }
    }

    override fun onDosesRemoved(reminderIds: List<Long>) {
        if (reminderIds.isEmpty()) return
        appScope.launch {
            repository.cancelDoses(reminderIds)
                .onFailure { Log.w("FamilySync", "cancelDoses failed: ${it.message}") }
        }
    }
}