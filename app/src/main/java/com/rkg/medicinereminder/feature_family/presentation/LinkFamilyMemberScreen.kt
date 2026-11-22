package com.rkg.medicinereminder.feature_family.presentation

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PatientContent(
    modifier: Modifier,
    uiState: FamilyUiState,
    onCreateInvite: () -> Unit,
    onUnlink: (String) -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val invite = uiState.invite

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Invite a family member", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Generate a code and send it to your caregiver. They enter it in their app to see your doses.",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (invite != null) {
                    Text(
                        invite.code,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Valid until ${formatter.format(Date(invite.expiresAtMillis))}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedButton(onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Join me on Medicine Reminder so you can see my doses. Invite code: ${invite.code}"
                            )
                        }
                        context.startActivity(Intent.createChooser(send, "Share invite code"))
                    }) { Text("Share code") }
                }
                Button(onClick = onCreateInvite, enabled = !uiState.isBusy) {
                    Text(if (invite == null) "Generate invite code" else "Generate new code")
                }
            }
        }

        Text("Family who can see your doses", style = MaterialTheme.typography.titleMedium)
        if (uiState.links.isEmpty()) {
            Text("No one yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            uiState.links.forEach { link ->
                LinkRow(link = link, onClick = null, onRemove = { onUnlink(link.linkId) })
            }
        }

        DangerZone(onDeleteAccount = onDeleteAccount, isBusy = uiState.isBusy)
    }
}