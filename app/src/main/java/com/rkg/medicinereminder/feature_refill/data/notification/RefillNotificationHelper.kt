package com.rkg.medicinereminder.feature_refill.data.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RefillNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) : RefillNotifier {

    override fun notifyLow(medicineId: Long, medicineName: String, pillsLeft: Int) {
        val left = if (pillsLeft == 1) "Only 1 pill left." else "Only $pillsLeft pills left."
        post(medicineId, "Refill soon: $medicineName", left)
    }

    override fun notifyEmpty(medicineId: Long, medicineName: String) {
        post(medicineId, "Out of pills: $medicineName", "Time to get a refill.")
    }

    override fun clear(medicineId: Long) {
        NotificationManagerCompat.from(context).cancel(TAG, medicineId.toInt())
    }

    @SuppressLint("MissingPermission") // guarded by canPost()
    private fun post(medicineId: Long, title: String, text: String) {
        if (!canPost()) return
        ensureChannel()

        val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val tapIntent = openApp?.let {
            PendingIntent.getActivity(
                context, medicineId.toInt(), it,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // swap for your own icon asset later
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .build()

        // A tag keeps these ids separate from the dose-reminder notifications, which use plain ids.
        NotificationManagerCompat.from(context).notify(TAG, medicineId.toInt(), notification)
    }

    private fun canPost(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

    /** Safe to call every time: creating an existing channel changes nothing. */
    private fun ensureChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Refill alerts", NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = "Tells you when a medicine is running low" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "refill_alerts"
        const val TAG = "refill"
    }
}