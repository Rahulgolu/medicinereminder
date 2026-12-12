package com.rkg.medicinereminder.feature_medicine.presentation

import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.rkg.medicinereminder.ui.theme.MedicinereminderTheme
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import com.rkg.medicinereminder.feature_refill.presentation.PillStockSection
import com.rkg.medicinereminder.feature_refill.presentation.StockFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineScreen(
    onSaved: () -> Unit,
    viewModel: AddEditMedicineViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stockForm by viewModel.stockForm.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val persistedUri = copyImageToAppStorage(context, it)
            viewModel.onImageChange(persistedUri?.toString())
        }
    }

    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempImageUri?.let { viewModel.onImageChange(it.toString()) }
        }
    }

    fun launchCamera() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        tempImageUri = uri
        cameraLauncher.launch(uri)
    }

    AddEditMedicineContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onDosageChange = viewModel::onDosageChange,
        onAddDoseTime = viewModel::onAddDoseTime,
        onRemoveDoseTime = viewModel::onRemoveDoseTime,
        onStartDateChange = viewModel::onStartDateChange,
        onWithFoodChange = viewModel::onWithFoodChange,
        onImageClick = { galleryLauncher.launch("image/*") },
        onCameraClick = { launchCamera() },
        onSave = viewModel::onSave,
        stockForm = stockForm,
        onPillCountChange = viewModel::onPillCountChange,
        onThresholdChange = viewModel::onThresholdChange,
        onTrackingChange = viewModel::onTrackingChange,
    )
}

/**
 * Gallery/content:// URIs only grant temporary read permission.
 * Copy the image into app-private storage immediately so it survives
 * process death, permission expiry, and the user deleting the original.
 */
private fun copyImageToAppStorage(context: android.content.Context, sourceUri: Uri): Uri? {
    return try {
        val imagesDir = File(context.filesDir, "medicine_images").apply { mkdirs() }
        val destFile = File(imagesDir, "medicine_${System.currentTimeMillis()}.jpg")

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output -> input.copyTo(output) }
        } ?: return null

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destFile)
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineContent(
    uiState: AddEditMedicineUiState,
    onNameChange: (String) -> Unit,
    onDosageChange: (String) -> Unit,
    onAddDoseTime: (LocalTime) -> Unit,
    onRemoveDoseTime: (LocalTime) -> Unit,
    onStartDateChange: (Long) -> Unit,
    onWithFoodChange: (Boolean) -> Unit,
    onImageClick: () -> Unit,
    onCameraClick: () -> Unit,
    onSave: () -> Unit,
    stockForm: StockFormState = StockFormState(),
    onPillCountChange: (String) -> Unit = {},
    onThresholdChange: (String) -> Unit = {},
    onTrackingChange: (Boolean) -> Unit = {},
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (uiState.id == 0L) androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.add_medicine)
                else "Edit Medicine",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Start)
            )

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onImageClick() },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.imageUri != null) {
                    AsyncImage(
                        model = uiState.imageUri,
                        contentDescription = "Medicine image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = android.R.drawable.ic_menu_gallery), // fallback icon, swap for your own asset
                        onError = { /* optional: log for debugging */ }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = "Add image",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onImageClick) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.choose_from_gallery))
                }
                TextButton(onClick = onCameraClick) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.take_photo))
                }
            }

            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.medicine_name)) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.dosage,
                onValueChange = onDosageChange,
                label = { Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.dosage)) },
                modifier = Modifier.fillMaxWidth()
            )

            // Date Picker Field
            OutlinedTextField(
                value = dateFormatter.format(Date(uiState.startDate)),
                onValueChange = {},
                label = { Text("Start Date") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true },
                readOnly = true,
                enabled = false,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Select date")
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            // Dose Times Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.dose_times), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                
                uiState.doseTimes.forEach { time ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            if (timeFormatter != null) {
                                Text(time.format(timeFormatter))
                            }
                        }
                        IconButton(onClick = { onRemoveDoseTime(time) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove time", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Button(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.filledTonalButtonColors()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.add_time))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(checked = uiState.withFood, onCheckedChange = onWithFoodChange)
                Text("Take with food")
            }   // <- the Row ends here

            PillStockSection(                      // <- outside the Row, so it gets the full width
                form = stockForm,
                onTrackingChange = onTrackingChange,
                onPillCountChange = onPillCountChange,
                onThresholdChange = onThresholdChange
            )

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = onSave,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uiState.isSaving) "Saving..." else androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.save_medicine))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.startDate
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onStartDateChange(it) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState()
        MedicineTimePickerDialog(   // renamed call site
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    onAddDoseTime(LocalTime.of(timePickerState.hour, timePickerState.minute))
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }

    @Composable
    fun MedicineTimePickerDialog(   // renamed from TimePickerDialog
        onDismissRequest: () -> Unit,
        confirmButton: @Composable () -> Unit,
        dismissButton: @Composable () -> Unit,
        content: @Composable () -> Unit,
    ) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
            text = content
        )
    }
}

@Composable
fun MedicineTimePickerDialog(   // renamed from TimePickerDialog
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        text = content
    )
}

@Preview(showBackground = true)
@Composable
fun AddEditMedicineScreenPreview() {
    MedicinereminderTheme {
        AddEditMedicineContent(
            uiState = AddEditMedicineUiState(
                name = "Paracetamol",
                dosage = "500mg",
                doseTimes = listOf(LocalTime.of(8, 0), LocalTime.of(20, 0)),
                withFood = true
            ),
            onNameChange = {},
            onDosageChange = {},
            onAddDoseTime = {},
            onRemoveDoseTime = {},
            onStartDateChange = {},
            onWithFoodChange = {},
            onImageClick = {},
            onCameraClick = {},
            onSave = {}
        )
    }
}
