package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CrewDeleteResult
import com.example.data.CrewSaveResult
import com.example.data.MyCrewRepository
import com.example.data.PaymentSaveResult
import com.example.data.local.AdvanceTransactionEntity
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CrewEntity
import com.example.data.local.CrewPaymentTransactionEntity
import com.example.data.local.RecordCrewAttendanceEntity
import com.example.data.local.RecordEntity
import com.example.data.local.RecordStatus
import com.example.domain.CrewFinancialSummary
import com.example.domain.CrewIncomeHistoryItem
import com.example.domain.DashboardReportType
import com.example.domain.DashboardSummary
import com.example.domain.FinancialCalculator
import com.example.domain.RecordFormPrefill
import com.example.domain.RecordWithAttendance
import com.example.domain.parseDraftCrewIds
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    DASHBOARD,
    RECORDS,
    CREW,
    SETTINGS
}

enum class CrewSummaryListMode {
    ALL_CREW,
    WITH_ADVANCE
}

sealed class ActiveRoute {
    data object MainTabs : ActiveRoute()
    data class RecordForm(
        val editingRecordId: Long? = null,
        val prefill: RecordFormPrefill? = null
    ) : ActiveRoute()
    data object RecordCalculator : ActiveRoute()
    data class RecordDetail(val recordId: Long) : ActiveRoute()
    data class CrewDetail(val crewId: Long) : ActiveRoute()
    data class CrewSummaryList(val mode: CrewSummaryListMode) : ActiveRoute()
    data class DashboardReport(val type: DashboardReportType) : ActiveRoute()
    data class AdvanceForm(val preselectedCrewId: Long? = null, val editingAdvanceId: Long? = null) : ActiveRoute()
}

data class MyCrewUiState(
    val isLoading: Boolean = true,
    val crew: List<CrewEntity> = emptyList(),
    val records: List<RecordEntity> = emptyList(),
    val attendance: List<RecordCrewAttendanceEntity> = emptyList(),
    val advances: List<AdvanceTransactionEntity> = emptyList(),
    val payments: List<CrewPaymentTransactionEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val dashboard: DashboardSummary = DashboardSummary(),
    val crewSummaries: List<CrewFinancialSummary> = emptyList(),
    val recordsWithAttendance: List<RecordWithAttendance> = emptyList()
) {
    val activeCrewSummaries: List<CrewFinancialSummary>
        get() = crewSummaries.filter { !it.crew.isArchived }

    val archivedCrewSummaries: List<CrewFinancialSummary>
        get() = crewSummaries.filter { it.crew.isArchived }

    val savedRecords: List<RecordWithAttendance>
        get() = recordsWithAttendance.filter { it.record.status == RecordStatus.SAVED }

    val draftRecords: List<RecordWithAttendance>
        get() = recordsWithAttendance.filter { it.record.status == RecordStatus.DRAFT }

    fun recordById(recordId: Long): RecordWithAttendance? =
        recordsWithAttendance.firstOrNull { it.record.recordId == recordId }

    fun crewSummaryById(crewId: Long): CrewFinancialSummary? =
        crewSummaries.firstOrNull { it.crew.crewId == crewId }

    fun initialCrewSelectionForRecord(recordId: Long?): List<Long> {
        val rec = recordId?.let { recordById(it) } ?: return emptyList()
        return if (rec.record.status == RecordStatus.SAVED) {
            rec.attendance.sortedBy { it.serialNumber }.map { it.crewId }
        } else {
            val existingIds = crew.map { it.crewId }.toSet()
            parseDraftCrewIds(rec.record.draftCrewIds).filter { it in existingIds }
        }
    }

    fun incomeHistoryForCrew(crewId: Long): List<CrewIncomeHistoryItem> {
        val savedRecMap = records
            .filter { it.status == RecordStatus.SAVED }
            .associateBy { it.recordId }
        return attendance
            .filter { it.crewId == crewId && it.recordId in savedRecMap }
            .mapNotNull { att ->
                val rec = savedRecMap[att.recordId] ?: return@mapNotNull null
                CrewIncomeHistoryItem(
                    attendanceId = att.attendanceId,
                    recordId = rec.recordId,
                    recordNumber = rec.recordNumber,
                    recordDate = rec.date,
                    serialNumber = att.serialNumber,
                    allocatedIncome = att.allocatedIncome
                )
            }
            .sortedWith(compareByDescending<CrewIncomeHistoryItem> { it.recordNumber }.thenByDescending { it.recordId })
    }

    fun advanceHistoryForCrew(crewId: Long): List<AdvanceTransactionEntity> {
        return advances.filter { it.crewId == crewId }
    }

    fun paymentHistoryForCrew(crewId: Long): List<CrewPaymentTransactionEntity> {
        return payments.filter { it.crewId == crewId }
    }
}

sealed class UiMessage {
    data class Info(val text: String) : UiMessage()
    data class Error(val text: String) : UiMessage()
}

private data class CoreDataBundle(
    val crew: List<CrewEntity>,
    val records: List<RecordEntity>,
    val attendance: List<RecordCrewAttendanceEntity>,
    val advances: List<AdvanceTransactionEntity>,
    val payments: List<CrewPaymentTransactionEntity>
)

class MyCrewViewModel(private val repository: MyCrewRepository) : ViewModel() {

    private val coreBundleFlow = combine(
        repository.crewFlow,
        repository.recordsFlow,
        repository.attendanceFlow,
        repository.advancesFlow,
        repository.paymentsFlow
    ) { crew, records, attendance, advances, payments ->
        CoreDataBundle(crew, records, attendance, advances, payments)
    }

    val uiState: StateFlow<MyCrewUiState> = combine(
        coreBundleFlow,
        repository.settingsFlow
    ) { bundle, settings ->
        MyCrewUiState(
            isLoading = false,
            crew = bundle.crew,
            records = bundle.records,
            attendance = bundle.attendance,
            advances = bundle.advances,
            payments = bundle.payments,
            settings = settings,
            dashboard = FinancialCalculator.computeDashboardSummary(
                bundle.crew, bundle.records, bundle.attendance, bundle.advances, bundle.payments
            ),
            crewSummaries = FinancialCalculator.computeCrewSummaries(
                bundle.crew, bundle.records, bundle.attendance, bundle.advances, bundle.payments
            ),
            recordsWithAttendance = FinancialCalculator.computeRecordsWithAttendance(
                bundle.records, bundle.attendance
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MyCrewUiState()
    )

    private val _selectedTab = MutableStateFlow(MainTab.DASHBOARD)
    val selectedTab: StateFlow<MainTab> = _selectedTab

    private val _activeRoute = MutableStateFlow<ActiveRoute>(ActiveRoute.MainTabs)
    val activeRoute: StateFlow<ActiveRoute> = _activeRoute

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultSettings()
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _activeRoute.value = ActiveRoute.MainTabs
    }

    fun openRoute(route: ActiveRoute) {
        _activeRoute.value = route
    }

    fun navigateBackToTabs(targetTab: MainTab? = null) {
        if (targetTab != null) _selectedTab.value = targetTab
        _activeRoute.value = ActiveRoute.MainTabs
    }

    fun emitInfo(text: String) {
        _messages.tryEmit(UiMessage.Info(text))
    }

    fun emitError(text: String) {
        _messages.tryEmit(UiMessage.Error(text))
    }

    fun saveCrew(
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?,
        onSuccess: (Long) -> Unit = {},
        onDuplicate: (String) -> Unit = {}
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                when (val result = repository.addOrUpdateCrew(crewId, fullName, mobileNumber, photoPath)) {
                    is CrewSaveResult.Success -> {
                        val msg = if (crewId == null) "Crew member added successfully." else "Crew profile updated."
                        _messages.tryEmit(UiMessage.Info(msg))
                        onSuccess(result.crewId)
                    }
                    is CrewSaveResult.DuplicateName -> onDuplicate(result.existingName)
                    is CrewSaveResult.Error -> _messages.tryEmit(UiMessage.Error(result.message))
                }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun attemptDeleteCrew(
        crewId: Long,
        onHasHistory: (attendanceCount: Int, advanceCount: Int, paymentCount: Int) -> Unit,
        onDeleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val res = repository.attemptDeleteCrew(crewId)) {
                is CrewDeleteResult.Deleted -> {
                    _messages.tryEmit(UiMessage.Info("Crew profile deleted."))
                    onDeleted()
                }
                is CrewDeleteResult.HasHistory -> {
                    onHasHistory(res.attendanceCount, res.advanceCount, res.paymentCount)
                }
            }
        }
    }

    fun archiveCrew(crewId: Long, archived: Boolean) {
        viewModelScope.launch {
            repository.setCrewArchived(crewId, archived)
            _messages.tryEmit(
                UiMessage.Info(if (archived) "Crew member archived." else "Crew member restored.")
            )
        }
    }

    fun saveFinalRecord(
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIdsInOrder: List<Long>,
        onSaved: (Long) -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val id = repository.saveFinalRecord(
                    editingRecordId = editingRecordId,
                    date = date,
                    fullAmount = fullAmount,
                    ownerAmount = ownerAmount,
                    eachCrewAmount = eachCrewAmount,
                    savukariLabham = savukariLabham,
                    remainingMigli = remainingMigli,
                    expansionKharchu = expansionKharchu,
                    selectedCrewIdsInOrder = selectedCrewIdsInOrder
                )
                _messages.tryEmit(UiMessage.Info("Record saved successfully."))
                onSaved(id)
            } catch (e: Exception) {
                _messages.tryEmit(UiMessage.Error(e.message ?: "Failed to save record."))
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun saveDraftRecord(
        editingRecordId: Long?,
        date: String?,
        fullAmount: Long,
        ownerAmount: Long,
        eachCrewAmount: Long,
        savukariLabham: Long,
        remainingMigli: Long?,
        expansionKharchu: Long?,
        selectedCrewIdsInOrder: List<Long>,
        onSaved: () -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.saveDraftRecord(
                    editingRecordId = editingRecordId,
                    date = date,
                    fullAmount = fullAmount,
                    ownerAmount = ownerAmount,
                    eachCrewAmount = eachCrewAmount,
                    savukariLabham = savukariLabham,
                    remainingMigli = remainingMigli,
                    expansionKharchu = expansionKharchu,
                    selectedCrewIdsInOrder = selectedCrewIdsInOrder
                )
                _messages.tryEmit(UiMessage.Info("Draft saved."))
                onSaved()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteRecord(recordId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteRecord(recordId)
            _messages.tryEmit(UiMessage.Info("Record deleted."))
            onDeleted()
        }
    }

    fun saveAdvance(
        advanceId: Long?,
        crewId: Long,
        amount: Long,
        date: String,
        notes: String?,
        onSaved: () -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.saveAdvance(advanceId, crewId, amount, date, notes)
                val msg = if (advanceId == null) "Advance recorded successfully." else "Advance updated."
                _messages.tryEmit(UiMessage.Info(msg))
                onSaved()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteAdvance(advanceId: Long) {
        viewModelScope.launch {
            repository.deleteAdvance(advanceId)
            _messages.tryEmit(UiMessage.Info("Advance entry deleted."))
        }
    }

    fun saveCrewPayment(
        transactionId: Long?,
        crewId: Long,
        paymentDate: String,
        upiAmount: Long,
        cashAmount: Long,
        bankTransferAmount: Long,
        notes: String?,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            try {
                when (
                    val res = repository.saveCrewPayment(
                        transactionId, crewId, paymentDate, upiAmount, cashAmount, bankTransferAmount, notes
                    )
                ) {
                    is PaymentSaveResult.Success -> {
                        val msg = if (transactionId == null) "Payment settled successfully." else "Payment updated."
                        _messages.tryEmit(UiMessage.Info(msg))
                        onSaved()
                    }
                    is PaymentSaveResult.Invalid -> onError(res.message)
                }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteCrewPayment(transactionId: Long) {
        viewModelScope.launch {
            repository.deleteCrewPayment(transactionId)
            _messages.tryEmit(UiMessage.Info("Payment transaction deleted."))
        }
    }

    fun setInWordsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(inWordsEnabled = enabled) }
        }
    }

    fun setInWordsLanguage(language: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(inWordsLanguage = language) }
        }
    }

    fun setOwnerSahukariEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(ownerSahukariTotalEnabled = enabled) }
        }
    }

    fun setMicrophoneEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(microphoneEnabled = enabled) }
        }
    }

    fun setBeepSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(beepSoundEnabled = enabled) }
        }
    }

    fun setAppLanguage(language: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(appLanguage = language) }
        }
    }

    fun setSahukariPercent(percent: Double) {
        val clamped = percent.coerceIn(0.0, 100.0)
        viewModelScope.launch {
            repository.updateSettings { it.copy(sahukariPercent = clamped) }
        }
    }

    fun clearAllFinancialData(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val valid = repository.verifyDataClearPin(pin)
            if (valid) {
                repository.clearAllFinancialDataPreservingCrew()
                _messages.tryEmit(UiMessage.Info("All financial records, advances, and payments cleared. Crew profiles preserved."))
                onResult(true)
            } else {
                _messages.tryEmit(UiMessage.Error("Incorrect PIN. Please try again."))
                onResult(false)
            }
        }
    }

    fun changePin(currentPin: String, newPin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val changed = repository.changeDataClearPin(currentPin, newPin)
            if (changed) {
                _messages.tryEmit(UiMessage.Info("Data-clear PIN updated."))
            } else {
                _messages.tryEmit(UiMessage.Error("Current PIN is incorrect or new PIN is invalid."))
            }
            onResult(changed)
        }
    }

    fun exportBackup(context: Context, destinationUri: Uri) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                _messages.tryEmit(UiMessage.Info("Offline backup saved successfully."))
            } catch (e: Exception) {
                _messages.tryEmit(UiMessage.Error("Backup failed: ${e.message ?: "Unknown error"}"))
            }
        }
    }

    fun importBackup(context: Context, sourceUri: Uri) {
        viewModelScope.launch {
            try {
                val text = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: throw IllegalStateException("Could not read file.")
                repository.restoreBackupJson(context, text)
                _messages.tryEmit(UiMessage.Info("Backup restored successfully."))
            } catch (e: Exception) {
                _messages.tryEmit(UiMessage.Error("Restore failed: ${e.message ?: "Invalid backup file"}"))
            }
        }
    }

    class Factory(private val repository: MyCrewRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MyCrewViewModel(repository) as T
        }
    }
}
