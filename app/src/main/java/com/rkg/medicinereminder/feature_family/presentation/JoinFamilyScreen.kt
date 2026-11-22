package com.rkg.medicinereminder.feature_family.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rkg.medicinereminder.feature_family.domain.model.LinkStatus

@Composable
fun CaregiverContent(
    modifier: Modifier,
    uiState: FamilyUiState,
    onAcceptInvite: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenDashboard: (String) -> Unit,
    onUnlink: (String) -> Unit,
    onDeleteAccount: () -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Link to a patient", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ask the patient to generate an invite code in their app, then enter it here.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Invite code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onAcceptInvite(code) },
                    enabled = code.isNotBlank() && !uiState.isBusy
                ) { Text("Link") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("People you care for", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onRefresh) { Text("Refresh") }
        }

        if (uiState.links.isEmpty()) {
            Text("No patients linked yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            uiState.links.forEach { link ->
                val open: (() -> Unit)? =
                    if (link.status == LinkStatus.ACCEPTED) ({ onOpenDashboard(link.otherUserId) }) else null
                LinkRow(link = link, onClick = open, onRemove = { onUnlink(link.linkId) })
            }
        }

        DangerZone(onDeleteAccount = onDeleteAccount, isBusy = uiState.isBusy)
    }
}