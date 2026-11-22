package com.rkg.medicinereminder.feature_family.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rkg.medicinereminder.feature_family.domain.model.FamilyLink
import com.rkg.medicinereminder.feature_family.domain.model.LinkStatus

@Composable
fun LinkRow(link: FamilyLink, onClick: (() -> Unit)?, onRemove: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(link.otherName, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (link.status == LinkStatus.ACCEPTED) "Connected" else "Waiting for acceptance",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onRemove) { Text("Remove") }
        }
    }
}

@Composable
fun DangerZone(onDeleteAccount: () -> Unit, isBusy: Boolean) {
    var showConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Stop sharing & delete my data", style = MaterialTheme.typography.titleMedium)
            Text(
                "Removes your account and all shared dose history from our server and unlinks everyone. " +
                        "Medicines stored on this phone are not affected.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { showConfirm = true },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete my family data")
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete family data?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showConfirm = false; onDeleteAccount() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
            }
        )
    }
}