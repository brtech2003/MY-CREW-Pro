package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MyCrewRepository
import com.example.data.local.CrewEntity
import com.example.data.local.MyCrewDatabase
import com.example.ui.ActiveRoute
import com.example.ui.CrewSummaryListMode
import com.example.ui.LocalBeepPlayer
import com.example.ui.MainTab
import com.example.ui.MyCrewViewModel
import com.example.ui.SoundManager
import com.example.ui.UiMessage
import com.example.ui.components.AddEditCrewDialog
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStringsFor
import com.example.ui.screens.AdvanceFormScreen
import com.example.ui.screens.CrewDetailScreen
import com.example.ui.screens.CrewManagementScreen
import com.example.ui.screens.CrewSummaryListScreen
import com.example.ui.screens.DashboardReportScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RecordCalculatorScreen
import com.example.ui.screens.RecordDetailScreen
import com.example.ui.screens.RecordFormScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyCrewColors
import com.example.ui.theme.MyCrewTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: MainTab,
    val label: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val Destinations = listOf(
    NavDestination(
        tab = MainTab.DASHBOARD,
        label = { it.navDashboard },
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    NavDestination(
        tab = MainTab.RECORDS,
        label = { it.navRecords },
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
        testTag = "nav_records"
    ),
    NavDestination(
        tab = MainTab.CREW,
        label = { it.navCrew },
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_crew"
    ),
    NavDestination(
        tab = MainTab.SETTINGS,
        label = { it.navSettings },
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = MyCrewDatabase.getInstance(applicationContext)
        val repository = MyCrewRepository(db)

        setContent {
            MyCrewTheme {
                val vm: MyCrewViewModel = viewModel(factory = MyCrewViewModel.Factory(repository))
                MyCrewApp(viewModel = vm)
            }
        }
    }
}

@Composable
fun MyCrewApp(viewModel: MyCrewViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showSplash by rememberSaveable { mutableStateOf(true) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeRoute by viewModel.activeRoute.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastMessageIsError by remember { mutableStateOf(false) }
    var showQuickAddCrewDialog by remember { mutableStateOf(false) }
    var editingCrewFromSummary by remember { mutableStateOf<CrewEntity?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val soundManager = remember(context.applicationContext) {
        SoundManager(context.applicationContext)
    }
    DisposableEffect(soundManager) {
        onDispose { soundManager.release() }
    }
    LaunchedEffect(uiState.settings.beepSoundEnabled) {
        soundManager.isEnabled = uiState.settings.beepSoundEnabled
    }

    val appStrings = remember(uiState.settings.appLanguage) {
        appStringsFor(uiState.settings.appLanguage)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collectLatest { msg ->
            lastMessageIsError = msg is UiMessage.Error
            val text = when (msg) {
                is UiMessage.Info -> msg.text
                is UiMessage.Error -> msg.text
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        LocalBeepPlayer provides { soundManager.playClick() }
    ) {
        Crossfade(targetState = showSplash, label = "splash_transition") { splash ->
            if (splash) {
                SplashScreen(onFinished = { showSplash = false })
            } else {
                // Handle back navigation at the MainTabs root (modals -> non-Dashboard tab -> double-back exit dialog)
                BackHandler(enabled = activeRoute is ActiveRoute.MainTabs) {
                    when {
                        showQuickAddCrewDialog -> showQuickAddCrewDialog = false
                        showExitDialog -> showExitDialog = false
                        selectedTab != MainTab.DASHBOARD -> {
                            lastBackPressTime = 0L
                            viewModel.selectTab(MainTab.DASHBOARD)
                        }
                        else -> {
                            val now = System.currentTimeMillis()
                            if (now - lastBackPressTime <= 2000L) {
                                lastBackPressTime = 0L
                                showExitDialog = true
                            } else {
                                lastBackPressTime = now
                                lastMessageIsError = false
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(appStrings.pressBackAgainToExit)
                                }
                            }
                        }
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = if (lastMessageIsError) {
                                    MyCrewColors.semantic.danger
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    bottomBar = {
                        if (activeRoute is ActiveRoute.MainTabs) {
                            BoxWithConstraints {
                                if (maxWidth < 600.dp) {
                                    Column {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MyCrewColors.semantic.cardBorder
                                        )
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 0.dp
                                        ) {
                                            Destinations.forEach { dest ->
                                                val isSelected = selectedTab == dest.tab
                                                val labelText = dest.label(appStrings)
                                                NavigationBarItem(
                                                    selected = isSelected,
                                                    onClick = {
                                                        if (!isSelected) soundManager.playClick()
                                                        lastBackPressTime = 0L
                                                        viewModel.selectTab(dest.tab)
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                                        indicatorColor = MyCrewColors.semantic.primaryTint,
                                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                            contentDescription = labelText
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = labelText,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    modifier = Modifier.testTag(dest.testTag)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    when (val route = activeRoute) {
                        is ActiveRoute.MainTabs -> {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                val useRail = maxWidth >= 600.dp
                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (useRail) {
                                        NavigationRail(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            Destinations.forEach { dest ->
                                                val isSelected = selectedTab == dest.tab
                                                val labelText = dest.label(appStrings)
                                                NavigationRailItem(
                                                    selected = isSelected,
                                                    onClick = {
                                                        if (!isSelected) soundManager.playClick()
                                                        lastBackPressTime = 0L
                                                        viewModel.selectTab(dest.tab)
                                                    },
                                                    colors = NavigationRailItemDefaults.colors(
                                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                                        indicatorColor = MyCrewColors.semantic.primaryTint,
                                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    icon = {
                                                        Icon(
                                                            imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                            contentDescription = labelText
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = labelText,
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                    },
                                                    modifier = Modifier.testTag(dest.testTag)
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    ) {
                                        when (selectedTab) {
                                            MainTab.DASHBOARD -> DashboardScreen(
                                                uiState = uiState,
                                                onNewRecord = { viewModel.openRoute(ActiveRoute.RecordForm()) },
                                                onRecordAdvance = { viewModel.openRoute(ActiveRoute.AdvanceForm()) },
                                                onAddCrew = { showQuickAddCrewDialog = true },
                                                onOpenRecords = { viewModel.selectTab(MainTab.RECORDS) },
                                                onOpenReport = { type -> viewModel.openRoute(ActiveRoute.DashboardReport(type)) }
                                            )
                                            MainTab.RECORDS -> RecordsScreen(
                                                uiState = uiState,
                                                onNewRecord = { viewModel.openRoute(ActiveRoute.RecordForm()) },
                                                onOpenCalculator = { viewModel.openRoute(ActiveRoute.RecordCalculator) },
                                                onOpenRecordDetail = { id -> viewModel.openRoute(ActiveRoute.RecordDetail(id)) },
                                                onResumeDraft = { id -> viewModel.openRoute(ActiveRoute.RecordForm(id)) }
                                            )
                                            MainTab.CREW -> CrewManagementScreen(
                                                uiState = uiState,
                                                isSaving = isSaving,
                                                onSaveCrew = { crewId, name, mobile, photo, onSuccess, onDup ->
                                                    viewModel.saveCrew(crewId, name, mobile, photo, onSuccess, onDup)
                                                },
                                                onAttemptDeleteCrew = { crewId, onHasHistory, onDeleted ->
                                                    viewModel.attemptDeleteCrew(crewId, onHasHistory, onDeleted)
                                                },
                                                onArchiveCrew = { crewId, archived ->
                                                    viewModel.archiveCrew(crewId, archived)
                                                },
                                                onOpenCrewDetail = { id -> viewModel.openRoute(ActiveRoute.CrewDetail(id)) },
                                                onRecordAdvance = { crewId ->
                                                    viewModel.openRoute(ActiveRoute.AdvanceForm(preselectedCrewId = crewId))
                                                },
                                                onOpenAllCrewList = {
                                                    viewModel.openRoute(ActiveRoute.CrewSummaryList(CrewSummaryListMode.ALL_CREW))
                                                },
                                                onOpenAdvanceCrewList = {
                                                    viewModel.openRoute(ActiveRoute.CrewSummaryList(CrewSummaryListMode.WITH_ADVANCE))
                                                }
                                            )
                                            MainTab.SETTINGS -> SettingsScreen(
                                                uiState = uiState,
                                                onInWordsToggle = viewModel::setInWordsEnabled,
                                                onLanguageChange = viewModel::setInWordsLanguage,
                                                onOwnerSahukariToggle = viewModel::setOwnerSahukariEnabled,
                                                onSahukariPercentSave = viewModel::setSahukariPercent,
                                                onMicToggle = viewModel::setMicrophoneEnabled,
                                                onBeepToggle = { enabled ->
                                                    soundManager.isEnabled = enabled
                                                    viewModel.setBeepSoundEnabled(enabled)
                                                    if (enabled) soundManager.playClick()
                                                },
                                                onAppLanguageChange = viewModel::setAppLanguage,
                                                onClearAllData = viewModel::clearAllFinancialData,
                                                onChangePin = viewModel::changePin,
                                                onExportBackup = { uri -> viewModel.exportBackup(context, uri) },
                                                onImportBackup = { uri -> viewModel.importBackup(context, uri) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        is ActiveRoute.RecordForm -> Box(modifier = Modifier.padding(innerPadding)) {
                            RecordFormScreen(
                                uiState = uiState,
                                editingRecordId = route.editingRecordId,
                                prefill = route.prefill,
                                isSaving = isSaving,
                                onSaveFinal = { editingId, date, full, owner, each, sav, rem, exp, crewIds ->
                                    viewModel.saveFinalRecord(
                                        editingId, date, full, owner, each, sav, rem, exp, crewIds
                                    ) { _ ->
                                        viewModel.navigateBackToTabs(MainTab.RECORDS)
                                    }
                                },
                                onSaveDraft = { editingId, date, full, owner, each, sav, rem, exp, crewIds ->
                                    viewModel.saveDraftRecord(
                                        editingId, date, full, owner, each, sav, rem, exp, crewIds
                                    ) {
                                        viewModel.navigateBackToTabs(MainTab.RECORDS)
                                    }
                                },
                                onAddCrew = { crewId, name, mobile, photo, onCreated, onDup ->
                                    viewModel.saveCrew(crewId, name, mobile, photo, onCreated, onDup)
                                },
                                onShowMessage = viewModel::emitError,
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.RECORDS) }
                            )
                        }

                        is ActiveRoute.RecordCalculator -> Box(modifier = Modifier.padding(innerPadding)) {
                            RecordCalculatorScreen(
                                savedSahukariPercent = uiState.settings.sahukariPercent,
                                onConvertToRecord = { prefill ->
                                    viewModel.openRoute(
                                        ActiveRoute.RecordForm(
                                            editingRecordId = null,
                                            prefill = prefill
                                        )
                                    )
                                },
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.RECORDS) }
                            )
                        }

                        is ActiveRoute.RecordDetail -> Box(modifier = Modifier.padding(innerPadding)) {
                            RecordDetailScreen(
                                uiState = uiState,
                                recordId = route.recordId,
                                onEdit = { id -> viewModel.openRoute(ActiveRoute.RecordForm(id)) },
                                onDeleteConfirmed = { id ->
                                    viewModel.deleteRecord(id) {
                                        viewModel.navigateBackToTabs(MainTab.RECORDS)
                                    }
                                },
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.RECORDS) }
                            )
                        }

                        is ActiveRoute.CrewDetail -> Box(modifier = Modifier.padding(innerPadding)) {
                            CrewDetailScreen(
                                uiState = uiState,
                                crewId = route.crewId,
                                isSaving = isSaving,
                                onSaveCrew = { crewId, name, mobile, photo, onSuccess, onDup ->
                                    viewModel.saveCrew(crewId, name, mobile, photo, onSuccess, onDup)
                                },
                                onOpenRecord = { recId -> viewModel.openRoute(ActiveRoute.RecordDetail(recId)) },
                                onAddAdvance = { cId ->
                                    viewModel.openRoute(ActiveRoute.AdvanceForm(preselectedCrewId = cId))
                                },
                                onEditAdvance = { cId, advId ->
                                    viewModel.openRoute(
                                        ActiveRoute.AdvanceForm(preselectedCrewId = cId, editingAdvanceId = advId)
                                    )
                                },
                                onDeleteAdvance = viewModel::deleteAdvance,
                                onSavePayment = { txId, cId, payDate, upi, cash, bank, notes, onSaved, onError ->
                                    viewModel.saveCrewPayment(
                                        txId, cId, payDate, upi, cash, bank, notes, onSaved, onError
                                    )
                                },
                                onDeletePayment = viewModel::deleteCrewPayment,
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.CREW) }
                            )
                        }

                        is ActiveRoute.CrewSummaryList -> Box(modifier = Modifier.padding(innerPadding)) {
                            CrewSummaryListScreen(
                                uiState = uiState,
                                mode = route.mode,
                                onEditCrew = { crewId ->
                                    editingCrewFromSummary = uiState.crew.firstOrNull { it.crewId == crewId }
                                },
                                onOpenCrewDetail = { crewId -> viewModel.openRoute(ActiveRoute.CrewDetail(crewId)) },
                                onShowMessage = viewModel::emitError,
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.CREW) }
                            )
                        }

                        is ActiveRoute.DashboardReport -> Box(modifier = Modifier.padding(innerPadding)) {
                            DashboardReportScreen(
                                uiState = uiState,
                                reportType = route.type,
                                onNavigateBack = { viewModel.navigateBackToTabs(MainTab.DASHBOARD) }
                            )
                        }

                        is ActiveRoute.AdvanceForm -> Box(modifier = Modifier.padding(innerPadding)) {
                            AdvanceFormScreen(
                                uiState = uiState,
                                preselectedCrewId = route.preselectedCrewId,
                                editingAdvanceId = route.editingAdvanceId,
                                isSaving = isSaving,
                                onSaveAdvance = { advId, cId, amount, date, notes ->
                                    viewModel.saveAdvance(advId, cId, amount, date, notes) {
                                        if (route.editingAdvanceId != null) {
                                            viewModel.openRoute(ActiveRoute.CrewDetail(cId))
                                        } else {
                                            viewModel.navigateBackToTabs(MainTab.CREW)
                                        }
                                    }
                                },
                                onNavigateBack = {
                                    if (route.editingAdvanceId != null && route.preselectedCrewId != null) {
                                        viewModel.openRoute(ActiveRoute.CrewDetail(route.preselectedCrewId))
                                    } else {
                                        viewModel.navigateBackToTabs(MainTab.CREW)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showQuickAddCrewDialog) {
            AddEditCrewDialog(
                isSaving = isSaving,
                onSave = { crewId, fullName, mobile, photo, onDuplicate ->
                    viewModel.saveCrew(
                        crewId = crewId,
                        fullName = fullName,
                        mobileNumber = mobile,
                        photoPath = photo,
                        onSuccess = { showQuickAddCrewDialog = false },
                        onDuplicate = onDuplicate
                    )
                },
                onDismiss = { showQuickAddCrewDialog = false }
            )
        }

        editingCrewFromSummary?.let { targetCrew ->
            AddEditCrewDialog(
                existingCrew = targetCrew,
                isSaving = isSaving,
                onSave = { crewId, fullName, mobile, photo, onDuplicate ->
                    viewModel.saveCrew(
                        crewId = crewId,
                        fullName = fullName,
                        mobileNumber = mobile,
                        photoPath = photo,
                        onSuccess = { editingCrewFromSummary = null },
                        onDuplicate = onDuplicate
                    )
                },
                onDismiss = { editingCrewFromSummary = null }
            )
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = { Text(appStrings.exitAppTitle) },
                text = { Text(appStrings.exitAppMessage) },
                dismissButton = {
                    TextButton(
                        onClick = {
                            soundManager.playClick()
                            showExitDialog = false
                        },
                        modifier = Modifier.testTag("exit_cancel_button")
                    ) {
                        Text(appStrings.cancel)
                    }
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MyCrewColors.semantic.danger),
                        onClick = {
                            soundManager.playClick()
                            showExitDialog = false
                            (context as? Activity)?.finish()
                        },
                        modifier = Modifier.testTag("exit_confirm_button")
                    ) {
                        Text(appStrings.exit)
                    }
                }
            )
        }
    }
}
