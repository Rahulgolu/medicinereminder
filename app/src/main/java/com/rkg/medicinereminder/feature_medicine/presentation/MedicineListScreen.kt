package com.rkg.medicinereminder.feature_medicine.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.rkg.medicinereminder.R
import com.rkg.medicinereminder.feature_medicine.domain.model.Medicine
import com.rkg.medicinereminder.ui.theme.BackgroundSoft
import com.rkg.medicinereminder.ui.theme.ErrorSoft
import com.rkg.medicinereminder.ui.theme.OnTealPrimary
import com.rkg.medicinereminder.ui.theme.SurfaceCard
import com.rkg.medicinereminder.ui.theme.SurfaceCardBorder
import com.rkg.medicinereminder.ui.theme.TealPrimary
import com.rkg.medicinereminder.ui.theme.TealPrimaryLight
import com.rkg.medicinereminder.ui.theme.TextPrimary
import com.rkg.medicinereminder.ui.theme.TextSecondary
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.presentation.AddPillsDialog
import com.rkg.medicinereminder.feature_refill.presentation.StockStatusLine
import com.rkg.medicinereminder.feature_refill.presentation.StockViewModel

@Composable
fun MedicineListScreen(
    onAddClick: () -> Unit,
    onMedicineClick: (Long) -> Unit,
    onScanClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFamilyClick: () -> Unit,
    viewModel: MedicineListViewModel = hiltViewModel(),
    stockViewModel: StockViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val stock by stockViewModel.stock.collectAsStateWithLifecycle()
    MedicineListContent(
        uiState = uiState,
        onAddClick = onAddClick,
        onMedicineClick = onMedicineClick,
        onScanClick = onScanClick,
        onHistoryClick = onHistoryClick,
        onSettingsClick = onSettingsClick,
        onFamilyClick = onFamilyClick,
        onDeleteMedicine = viewModel::onDeleteMedicine,
        onErrorShown = viewModel::onErrorShown,
        stock = stock,
        onAddPills = stockViewModel::onAddPills
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineListContent(
    uiState: MedicineListUiState,
    onAddClick: () -> Unit,
    onMedicineClick: (Long) -> Unit,
    onScanClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFamilyClick: () -> Unit,
    onDeleteMedicine: (Long) -> Unit,
    onErrorShown: () -> Unit,
    stock: Map<Long, PillStock> = emptyMap(),
    onAddPills: (Long, Int) -> Unit = { _, _ -> }
) {
    var pillsTargetId by rememberSaveable { mutableStateOf<Long?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onErrorShown()
        }
    }

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.medicines),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onFamilyClick) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = "Family sharing",
                            tint = TextPrimary
                        )
                    }
                    IconButton(onClick = onHistoryClick) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = stringResource(R.string.adherence_history),
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundSoft,
                    titleContentColor = TextPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onScanClick,
                    containerColor = TealPrimaryLight,
                    contentColor = TealPrimary
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = stringResource(R.string.scan_prescription))
                }
                Spacer(Modifier.height(12.dp))
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    containerColor = TealPrimary,
                    contentColor = OnTealPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_medicine), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { padding ->
        when {
            uiState.isLoading -> Box(
                Modifier.fillMaxSize().background(BackgroundSoft).padding(padding)
            ) {
                CircularProgressIndicator(
                    color = TealPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            uiState.medicines.isEmpty() -> Box(
                Modifier.fillMaxSize().background(BackgroundSoft).padding(padding)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Medication,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = TealPrimary.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.no_medicines_added_yet),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        stringResource(R.string.tap_add_medicine_to_start),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                    )
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().background(BackgroundSoft).padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(uiState.medicines, key = { it.id }) { medicine ->
                    MedicineRow(
                        medicine = medicine,
                        stock = stock[medicine.id],
                        onClick = { onMedicineClick(medicine.id) },
                        onDelete = { onDeleteMedicine(medicine.id) },
                        onAddPills = { pillsTargetId = medicine.id }
                    )
                }
            }
        }
        pillsTargetId?.let { id ->
            uiState.medicines.firstOrNull { it.id == id }?.let { target ->
                AddPillsDialog(
                    medicineName = target.name,
                    onConfirm = { added ->
                        onAddPills(id, added)
                        pillsTargetId = null
                    },
                    onDismiss = { pillsTargetId = null }
                )
            }
        }
    }
}

@Composable
private fun MedicineRow(
    medicine: Medicine,
    stock: PillStock?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onAddPills: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(TealPrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Medication,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${medicine.dosage} • ${medicine.timesPerDay}x daily",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (stock != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    StockStatusLine(stock = stock, onAddPills = onAddPills)
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete ${medicine.name}",
                    tint = ErrorSoft.copy(alpha = 0.75f)
                )
            }
        }
    }
}