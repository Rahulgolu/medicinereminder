package com.rkg.medicinereminder.feature_family.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rkg.medicinereminder.feature_family.domain.model.FamilyRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyHomeScreen(
    onBack: () -> Unit,
    onOpenDashboard: (String) -> Unit,
    viewModel: FamilyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val contentModifier = Modifier.fillMaxSize().padding(padding)
        val session = uiState.session
        when {
            uiState.isLoading -> Box(contentModifier) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            session == null -> ConsentContent(
                modifier = contentModifier,
                isBusy = uiState.isBusy,
                onContinue = viewModel::onRegister
            )
            session.role == FamilyRole.PATIENT -> PatientContent(
                modifier = contentModifier,
                uiState = uiState,
                onCreateInvite = viewModel::onCreateInvite,
                onUnlink = viewModel::onUnlink,
                onDeleteAccount = viewModel::onDeleteAccount
            )
            else -> CaregiverContent(
                modifier = contentModifier,
                uiState = uiState,
                onAcceptInvite = viewModel::onAcceptInvite,
                onRefresh = viewModel::refreshLinks,
                onOpenDashboard = onOpenDashboard,
                onUnlink = viewModel::onUnlink,
                onDeleteAccount = viewModel::onDeleteAccount
            )
        }
    }
}