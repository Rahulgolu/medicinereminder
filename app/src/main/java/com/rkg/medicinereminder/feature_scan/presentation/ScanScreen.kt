package com.rkg.medicinereminder.feature_scan.presentation

import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScanScreen(
    onScanComplete: () -> Unit,
    onManualEntryClick: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var pendingImageFile by remember { mutableStateOf<File?>(null) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(uiState.scanComplete) {
        if (uiState.scanComplete) onScanComplete()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            coroutineScope.launch { snackbarHostState.showSnackbar(it) }
            viewModel.onErrorShown()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingImageFile?.let { viewModel.onImageCaptured(it) }
        }
    }

    fun launchCamera() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("PRESCRIPTION_${timeStamp}_", ".jpg", storageDir)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingImageFile = file
        tempImageUri = uri
        cameraLauncher.launch(uri)
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (uiState.isScanning) {
                CircularProgressIndicator()
                androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
                Text("Reading prescription…", style = MaterialTheme.typography.bodyLarge)
            } else {
                Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.scan_prescription_title), style = MaterialTheme.typography.titleLarge)
                androidx.compose.foundation.layout.Spacer(Modifier.padding(12.dp))
                Text(
                    androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.capture_or_pick_prescription),
                    style = MaterialTheme.typography.bodyMedium
                )
                androidx.compose.foundation.layout.Spacer(Modifier.padding(16.dp))
                Button(onClick = { launchCamera() }, modifier = Modifier.fillMaxWidth()) {
                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.take_photo))
                }
                androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
                TextButton(onClick = onManualEntryClick) {
                    Text(androidx.compose.ui.res.stringResource(com.rkg.medicinereminder.R.string.manual_entry))
                }
            }
        }
    }
}