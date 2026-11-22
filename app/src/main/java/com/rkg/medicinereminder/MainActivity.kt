package com.rkg.medicinereminder

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rkg.medicinereminder.core.permission.ReminderPermissionHelper
import com.rkg.medicinereminder.feature_family.presentation.FamilyDashboardScreen
import com.rkg.medicinereminder.feature_family.presentation.FamilyHomeScreen
import com.rkg.medicinereminder.feature_medicine.presentation.AddEditMedicineScreen
import com.rkg.medicinereminder.feature_medicine.presentation.MedicineListScreen
import com.rkg.medicinereminder.feature_reminder.presentation.AdherenceHistoryScreen
import com.rkg.medicinereminder.feature_scan.presentation.ConfirmExtractedMedsScreen
import com.rkg.medicinereminder.feature_scan.presentation.ScanScreen
import com.rkg.medicinereminder.feature_settings.domain.usecase.GetSettingsUseCase
import com.rkg.medicinereminder.feature_settings.presentation.SettingsScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var getSettingsUseCase: GetSettingsUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                getSettingsUseCase().collect { settings ->
                    val locales = AppCompatDelegate.getApplicationLocales()
                    val target = settings.language.code
                    if (locales.isEmpty || (locales.toLanguageTags() != target)) {
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(target),
                        )
                    }
                }
            }
        }

        setContent {
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { /* no-op: Android shows its own denial UI if declined */ }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !ReminderPermissionHelper.hasNotificationPermission(this@MainActivity)
                ) {
                    notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                if (!ReminderPermissionHelper.canScheduleExactAlarms(this@MainActivity)) {
                    ReminderPermissionHelper.openExactAlarmSettings(this@MainActivity)
                }
            }

            Surface(modifier = Modifier.fillMaxSize()) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "medicine_list") {
                    composable("medicine_list") {
                        MedicineListScreen(
                            onAddClick = { navController.navigate("add_edit_medicine") },
                            onMedicineClick = { id -> navController.navigate("add_edit_medicine?medicineId=$id") },
                            onScanClick = { navController.navigate("scan") },
                            onHistoryClick = { navController.navigate("adherence_history") },
                            onSettingsClick = { navController.navigate("settings") },
                            onFamilyClick = { navController.navigate("family") }
                        )
                    }
                    composable(
                        route = "add_edit_medicine?medicineId={medicineId}",
                        arguments = listOf(
                            androidx.navigation.navArgument("medicineId") {
                                type = androidx.navigation.NavType.LongType
                                defaultValue = 0L
                            }
                        )
                    ) {
                        AddEditMedicineScreen(onSaved = { navController.popBackStack() })
                    }
                    composable("adherence_history") {
                        AdherenceHistoryScreen()
                    }

                    composable("scan") {
                        ScanScreen(
                            onScanComplete = { navController.navigate("confirm_scan") },
                            onManualEntryClick = { navController.navigate("add_edit_medicine") }
                        )
                    }
                    composable("confirm_scan") {
                        ConfirmExtractedMedsScreen(onAllSaved = { navController.popBackStack("medicine_list", inclusive = false) })
                    }

                    // MainActivity.kt
                    composable("settings") {
                        SettingsScreen(onBackClick = { navController.popBackStack() })
                    }

                    composable("family") {
                        FamilyHomeScreen(
                            onBack = { navController.popBackStack() },
                            onOpenDashboard = { id ->
                                navController.navigate("family_dashboard/${android.net.Uri.encode(id)}")
                            }
                        )
                    }
                    composable(
                        route = "family_dashboard/{patientId}",
                        arguments = listOf(
                            androidx.navigation.navArgument("patientId") { type = androidx.navigation.NavType.StringType }
                        )
                    ) {
                        FamilyDashboardScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}