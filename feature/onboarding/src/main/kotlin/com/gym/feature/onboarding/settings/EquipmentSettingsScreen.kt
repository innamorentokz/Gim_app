package com.gym.feature.onboarding.settings

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gym.core.model.EquipmentWeightProfile
import com.gym.core.ui.theme.GymAccentGreen
import com.gym.core.ui.theme.GymDarkBackground
import com.gym.core.ui.theme.GymTextPrimary
import com.gym.core.ui.theme.GymTextSecondary
import com.gym.feature.onboarding.settings.components.AccountAuthSectionCard
import com.gym.feature.onboarding.settings.components.BackupRestoreSectionCard
import com.gym.feature.onboarding.settings.components.BarbellConfigCard
import com.gym.feature.onboarding.settings.components.CableConfigCard
import com.gym.feature.onboarding.settings.components.DumbbellConfigCard
import com.gym.feature.onboarding.settings.components.LegalInfoSectionCard
import com.gym.feature.onboarding.settings.components.PrivacyPolicyDialog
import com.gym.feature.onboarding.settings.components.RestoreJsonDialog
import com.gym.feature.onboarding.settings.components.TermsOfServiceDialog
import org.koin.androidx.compose.koinViewModel

// [START:TASK-024] Decomposed EquipmentSettingsScreen (<140 lines) driven by SettingsViewModel MVI
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentSettingsScreen(
    onBackClick: () -> Unit,
    onNavigateToAuth: () -> Unit = {},
    onSaveClick: (EquipmentWeightProfile) -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.ShareContent -> {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, effect.chooserTitle))
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Настройки и профиль",
                        fontWeight = FontWeight.Bold,
                        color = GymTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = GymTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Сохранить",
                            tint = GymAccentGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GymDarkBackground)
            )
        },
        containerColor = GymDarkBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Настройте реальную дискретность снарядов вашего зала для точной автопрогрессии весов.",
                    fontSize = 14.sp,
                    color = GymTextSecondary
                )
            }

            item {
                DumbbellConfigCard(
                    dumbbellThreshold = state.dumbbellThreshold,
                    dumbbellSmallStep = state.dumbbellSmallStep,
                    dumbbellHeavyStep = state.dumbbellHeavyStep,
                    onThresholdChange = { viewModel.handleIntent(SettingsIntent.SetDumbbellThreshold(it)) }
                )
            }

            item {
                CableConfigCard(
                    cableStep = state.cableStep,
                    onStepSelect = { viewModel.handleIntent(SettingsIntent.SetCableStep(it)) }
                )
            }

            item {
                BarbellConfigCard(
                    barWeight = state.barWeight,
                    minPlatesPair = state.minPlatesPair,
                    onBarWeightSelect = { viewModel.handleIntent(SettingsIntent.SetBarWeight(it)) },
                    onPlatesPairSelect = { viewModel.handleIntent(SettingsIntent.SetMinPlatesPair(it)) }
                )
            }

            item(key = "backup_restore_card") {
                BackupRestoreSectionCard(
                    onExportJsonClick = { viewModel.handleIntent(SettingsIntent.ExportBackupJson) },
                    onExportCsvClick = { viewModel.handleIntent(SettingsIntent.ExportWorkoutsCsv) },
                    onOpenRestoreDialogClick = { viewModel.handleIntent(SettingsIntent.SetShowRestoreDialog(true)) },
                    onExportTelemetryClick = { viewModel.handleIntent(SettingsIntent.ExportTelemetryLogs) }
                )
            }

            item(key = "account_auth_card") {
                AccountAuthSectionCard(
                    userProfile = state.userProfile,
                    onNavigateToAuth = onNavigateToAuth,
                    onSignOutClick = { viewModel.handleIntent(SettingsIntent.SignOutToGuest) },
                    onSwitchRole = { viewModel.handleIntent(SettingsIntent.SwitchRole(it)) }
                )
            }

            item(key = "legal_info_card") {
                LegalInfoSectionCard(
                    onOpenPrivacyClick = { viewModel.handleIntent(SettingsIntent.SetShowPrivacyDialog(true)) },
                    onOpenTermsClick = { viewModel.handleIntent(SettingsIntent.SetShowTermsDialog(true)) }
                )
            }
        }
    }

    if (state.showRestoreDialog) {
        RestoreJsonDialog(
            restoreJsonInput = state.restoreJsonInput,
            importStatusMessage = state.importStatusMessage,
            onInputChange = { viewModel.handleIntent(SettingsIntent.SetRestoreJsonInput(it)) },
            onConfirmRestore = { viewModel.handleIntent(SettingsIntent.ConfirmRestoreJson) },
            onDismiss = { viewModel.handleIntent(SettingsIntent.SetShowRestoreDialog(false)) }
        )
    }

    if (state.showPrivacyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { viewModel.handleIntent(SettingsIntent.SetShowPrivacyDialog(false)) }
        )
    }

    if (state.showTermsDialog) {
        TermsOfServiceDialog(
            onDismiss = { viewModel.handleIntent(SettingsIntent.SetShowTermsDialog(false)) }
        )
    }
}
// [END:TASK-024]
