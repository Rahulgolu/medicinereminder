package com.rkg.medicinereminder.feature_family.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rkg.medicinereminder.feature_family.domain.model.FamilyRole

private const val CONSENT_TEXT =
    "If you continue, this app sends the following to our server so your family can see it: " +
            "medicine names, dosages, scheduled dose times, and whether each dose was taken, snoozed or missed. " +
            "Only people you invite with a code can see this. You can stop sharing and delete " +
            "everything from this screen at any time."

@Composable
fun ConsentContent(
    modifier: Modifier,
    isBusy: Boolean,
    onContinue: (FamilyRole, String) -> Unit
) {
    var role by rememberSaveable { mutableStateOf<FamilyRole?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var consent by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Share doses with family", style = MaterialTheme.typography.titleLarge)
        Text(
            "Let a caregiver see whether your medicines were taken on time.",
            style = MaterialTheme.typography.bodyLarge
        )

        RoleOption("I take medicines (Patient)", role == FamilyRole.PATIENT) { role = FamilyRole.PATIENT }
        RoleOption("I look after someone (Caregiver)", role == FamilyRole.CAREGIVER) { role = FamilyRole.CAREGIVER }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name (shown to family)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("What is shared", style = MaterialTheme.typography.titleSmall)
                Text(CONSENT_TEXT, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().clickable { consent = !consent },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = consent, onCheckedChange = { consent = it })
            Text("I understand and agree", style = MaterialTheme.typography.bodyLarge)
        }

        Button(
            onClick = { role?.let { onContinue(it, name) } },
            enabled = role != null && name.isNotBlank() && consent && !isBusy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isBusy) "Please wait…" else "Continue")
        }
    }
}

@Composable
private fun RoleOption(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}