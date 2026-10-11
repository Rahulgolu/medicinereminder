package com.rkg.medicinereminder.feature_scan.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmExtractedMedsScreen(
    onAllSaved: () -> Unit,
    viewModel: ConfirmExtractedMedsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.allSaved) {
        if (uiState.allSaved) onAllSaved()
    }

    Scaffold(topBar = { TopAppBar(title = { Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.extracted_medicines)) }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.medicines.isEmpty()) {
                Text(
                    "No medicines detected. Try scanning again or enter manually.",
                    modifier = Modifier.padding(24.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f).padding(16.dp)) {
                    items(uiState.medicines.size) { index ->
                        val medicine = uiState.medicines[index]
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Medicine ${index + 1}", style = MaterialTheme.typography.labelLarge)
                                    IconButton(onClick = { viewModel.onRemove(index) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                                    }
                                }
                                OutlinedTextField(
                                    value = medicine.name,
                                    onValueChange = { viewModel.onNameChange(index, it) },
                                    label = { Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.medicine_name)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = medicine.dosage,
                                    onValueChange = { viewModel.onDosageChange(index, it) },
                                    label = { Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.dosage)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "${androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.dose_times)}: ${medicine.doseTimes.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row {
                                    Checkbox(
                                        checked = medicine.withFood,
                                        onCheckedChange = { viewModel.onWithFoodChange(index, it) }
                                    )
                                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.take_with_food), modifier = Modifier.padding(top = 12.dp))
                                }
                            }
                        }
                    }
                }

                uiState.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                }

                Button(
                    onClick = viewModel::onSaveAll,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Text(if (uiState.isSaving) "Saving..." else androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.confirm_and_save_all))
                }
            }
        }
    }
}