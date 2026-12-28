package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.WordsLanguage

@Immutable
interface AppStrings {

    val languageCode: String
    // Navigation
    val navDashboard: String
    val navRecords: String
    val navCrew: String
    val navSettings: String
    // Brand & Splash
    val appTitle: String
    val appDeveloperLabel: String
    val appTagline: String
    val offlineReady: String
    // Common Actions
    val save: String
    val saving: String
    val clear: String
    val edit: String
    val delete: String
    val archive: String
    val restore: String
    val cancel: String
    val confirm: String
    val discard: String
    val saveAsDraft: String
    val retry: String
    val openSettings: String
    val exit: String
    // Dashboard
    val fullAmountTotal: String
    val ownerAmountTotal: String
    val eachCrewAmountTotal: String
    val savukariLabhamTotal: String
    val remainingMigliTotal: String
    val expansionKharchuTotal: String
    val totalCrew: String
    val totalAdvance: String
    val totalPaid: String
    val ownerSahukariTotal: String
    val allTimeSummary: String
    val newRecord: String
    val advance: String
    val crewShort: String
    val tripsLabel: String
    val draftsExcludedNote: String
    // Records
    val recordsTitle: String
    val recordsSubtitle: String
    val totalRecords: String
    val totalCrewMembers: String
    val draftsSection: String
    val savedRecordsSection: String
    val noRecordsTitle: String
    val noRecordsSubtitle: String
    val createFirstRecord: String
    val noDate: String
    val crewCountLabel: String
    val eachLabel: String
    val crewPoolLabel: String
    // Record Form & Detail
    val newFishingRecord: String
    val resumeDraft: String
    val editRecordPrefix: String
    val dateOptional: String
    val dateRequired: String
    val fullAmountReq: String
    val ownerAmountReq: String
    val eachCrewAmountReq: String
    val savukariLabhamReq: String
    val remainingMigliOpt: String
    val expansionKharchuOpt: String
    val selectedCrewLabel: String
    val totalCrewAllocation: String
    val crewAttendanceTitle: String
    val crewAttendanceSubtitle: String
    val noCrewRegisteredYet: String
    val addCrew: String
    val clearFormTitle: String
    val clearFormMessage: String
    val attendingCrewMembers: String
    val deleteRecordTitle: String
    val deleteRecordMessage: String
    val recordNotFound: String
    // Unsaved & Back / Exit Dialogs
    val unsavedChangesTitle: String
    val unsavedChangesMessage: String
    val pressBackAgainToExit: String
    val exitAppTitle: String
    val exitAppMessage: String
    // Crew Management & Details
    val crewManagementTitle: String
    val activeLabel: String
    val archivedLabel: String
    val noArchivedCrewTitle: String
    val noActiveCrewTitle: String
    val noActiveCrewSubtitle: String
    val noArchivedCrewSubtitle: String
    val earnedLabel: String
    val advanceLabel: String
    val paidLabel: String
    val payableLabel: String
    val remainingPayable: String
    val balanceLabel: String
    val excessAdvanceLabel: String
    val statusPending: String
    val statusPartiallyPaid: String
    val statusFullyPaid: String
    val statusSettled: String
    val statusExcessAdvance: String
    val statusArchived: String
    val recordAdvance: String
    val settlePayment: String
    val tripIncomeHistory: String
    val advanceHistory: String
    val paymentHistory: String
    val noIncomeHistory: String
    val noAdvanceHistory: String
    val noPaymentHistory: String
    val deleteCrewTitle: String
    val historyProtectedTitle: String
    val archiveProfile: String
    // Add/Edit Crew & Photo Editor
    val addCrewMember: String
    val editCrewProfile: String
    val fullNameReq: String
    val mobileOptional: String
    val camera: String
    val gallery: String
    val removePhoto: String
    val offlinePhotoNote: String
    val editProfilePhoto: String
    val rotateLeft: String
    val rotateRight: String
    val zoomIn: String
    val zoomOut: String
    val savePhoto: String
    val photoEditorHint: String
    // Advance Form
    val editAdvanceTitle: String
    val selectCrewForAdvance: String
    val tapCrewReceivingAdvance: String
    val advanceAmountReq: String
    val advanceZeroIncomeHint: String
    val notesOptional: String
    val saveAdvance: String
    val updateAdvance: String
    val deleteAdvanceTitle: String
    val change: String
    // Settlement Sheet
    val settlePaymentTitle: String
    val editPaymentTitle: String
    val totalEarnedIncome: String
    val previouslyPaid: String
    val upiAmount: String
    val cashAmount: String
    val bankTransferAmount: String
    val totalPaidNow: String
    val stillRemaining: String
    val paymentExceedsError: String
    val paymentZeroError: String
    val paymentNotesLabel: String
    val paymentNotesPlaceholder: String
    val paymentDateLabel: String
    val confirmPayment: String
    val updatePayment: String
    val deletePaymentTitle: String
    val deletePaymentMessage: String
    val paymentPrefix: String
    // Voice & Camera Permissions
    val voiceInputTitle: String
    val speakingNow: String
    val speakAgain: String
    val stopListening: String
    val useAmount: String
    val recognizedAmountLabel: String
    val micPermissionReason: String
    val micPermissionDenied: String
    val micPermissionPermanent: String
    val cameraPermissionReason: String
    val cameraPermissionDenied: String
    val cameraPermissionPermanent: String
    val allowPermission: String
    val voiceOfflineUnavailable: String
    val voiceTeluguUnsupported: String
    val voiceInternetRequired: String
    val voiceServiceUnavailable: String
    val voiceRecognitionFailed: String
    val voiceEnglishUnsupported: String
    val voiceOnlineNote: String
    val voiceUseSystemInput: String
    // Settings & Support
    val settingsTitle: String
    val settingsSubtitle: String
    val displayPreferences: String
    val inputPreferences: String
    val soundPreferences: String
    val languagePreferences: String
    val dataManagementSection: String
    val appInfoSection: String
    val inWordsTitle: String
    val inWordsSubtitle: String
    val ownerSahukariSettingTitle: String
    val ownerSahukariSettingSubtitle: String
    val micSettingTitle: String
    val micSettingSubtitle: String
    val beepSoundTitle: String
    val beepSoundSubtitle: String
    val appLanguageTitle: String
    val appLanguageSubtitle: String
    val inWordsLanguageTitle: String
    val inWordsLanguageSubtitle: String
    val backupRestoreTitle: String
    val backupRestoreSubtitle: String
    val exportBackup: String
    val restoreBackup: String
    val clearAllData: String
    val clearAllDataSubtitle: String
    val changePin: String
    val clearAllDataDialogTitle: String
    val clearAllDataDialogMessage: String
    val enterPinLabel: String
    val defaultPinHint: String
    val confirmClear: String
    val incorrectPin: String
    val changePinTitle: String
    val currentPinLabel: String
    val newPinLabel: String
    val updatePin: String
    val customerSupportTitle: String
    val supportMessageEn: String
    val supportMessageTe: String
    val mobileNumberLabel: String
    val emailLabel: String
    val appVersionLabel: String
    // v1.2 Record Calculator & Sorting
    val recordCalculator: String
    val recordCalculatorSubtitle: String
    val fullAmountInputLabel: String
    val totalCrewInputLabel: String
    val calculate: String
    val calculationResults: String
    val remainingAmountLabel: String
    val totalCrewShareLabel: String
    val eachCrewIncomeLabel: String
    val convertToRecord: String
    val sahukariPercentSettingTitle: String
    val sahukariPercentSettingSubtitle: String
    val sahukariPercentSave: String
    val sahukariPercentInvalid: String
    val sahukariPercentSavedMsg: String
    val calcErrorRequiredAmount: String
    val calcErrorInvalidAmount: String
    val calcErrorPositiveAmount: String
    val calcErrorRequiredCrew: String
    val calcErrorWholeCrew: String
    val calcErrorPositiveCrew: String
    val calcRoundingNote: String
    val calcExactValueNote: String
    val maxCrewLimitLabel: String
    val crewLimitExceededMsg: String
    val crewLimitExcessBeforeSaveMsg: String
    val sortByLabel: String
    val sortSerialAsc: String
    val sortLatestCreated: String
    val sortHighAmount: String
    val sortLowAmount: String
    // v1.2 Crew Summary Lists & Contacts
    val allCrewListTitle: String
    val allCrewListSubtitle: String
    val advanceCrewListTitle: String
    val advanceCrewListSubtitle: String
    val noCrewWithAdvanceTitle: String
    val noCrewWithAdvanceSubtitle: String
    val mobileUnavailableMsg: String
    val editCrewAction: String
    val pickFromContacts: String
    val selectPhoneNumberTitle: String
    val contactsPermissionReason: String
    val contactsPermissionDenied: String
    val contactsPickerFallbackHint: String
    val tripsUpperLabel: String
    // v1.2 Dashboard Financial Reports
    val viewReportHint: String
    val reportSahukariTitle: String
    val reportOwnerTitle: String
    val reportCrewIncomeTitle: String
    val reportRemainingTitle: String
    val reportEmptyTitle: String
    val reportEmptySubtitle: String
    val reportSahukariPercentLabel: String
    val reportAttendingCrewLabel: String
    val reportTotalPrefix: String
    val reportRecordsCountSuffix: String
    // v1.2 System Voice
    val voiceSystemDefault: String
    val voiceLaunchSystemBtn: String
    val voiceCancelled: String
}

object EnglishStrings : AppStrings {

    override val languageCode = WordsLanguage.ENGLISH
    override val navDashboard = "Dashboard"
    override val navRecords = "Records"
    override val navCrew = "Crew"
    override val navSettings = "Settings"
    override val appTitle = "MY CREW"
    override val appDeveloperLabel = "APP DEVELOPER"
    override val appTagline = "OFFLINE FISHING INCOME & CREW MANAGER"
    override val offlineReady = "Offline Ready"
    override val save = "Save"
    override val saving = "Saving..."
    override val clear = "Clear"
    override val edit = "Edit"
    override val delete = "Delete"
    override val archive = "Archive"
    override val restore = "Restore"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val discard = "Discard"
    override val saveAsDraft = "Save as Draft"
    override val retry = "Retry"
    override val openSettings = "Open Settings"
    override val exit = "Exit"
    override val fullAmountTotal = "FULL AMOUNT TOTAL"
    override val ownerAmountTotal = "OWNER AMOUNT TOTAL"
    override val eachCrewAmountTotal = "EACH CREW AMOUNT TOTAL"
    override val savukariLabhamTotal = "SAVUKARI LABHAM TOTAL"
    override val remainingMigliTotal = "REMAINING (MIGLI) TOTAL"
    override val expansionKharchuTotal = "EXPANSION (KHARCHU) TOTAL"
    override val totalCrew = "TOTAL CREW"
    override val totalAdvance = "TOTAL ADVANCE"
    override val totalPaid = "TOTAL PAID"
    override val ownerSahukariTotal = "OWNER + SAHUKARI LABHAM TOTAL"
    override val allTimeSummary = "All-Time Financial Summary"
    override val newRecord = "New Record"
    override val advance = "Advance"
    override val crewShort = "Crew"
    override val tripsLabel = "Trips"
    override val draftsExcludedNote = "draft(s) excluded from totals"
    override val recordsTitle = "Records"
    override val recordsSubtitle = "Fishing income & crew allocations"
    override val totalRecords = "TOTAL RECORDS"
    override val totalCrewMembers = "TOTAL CREW MEMBERS"
    override val draftsSection = "DRAFTS — Excluded from Totals"
    override val savedRecordsSection = "SAVED FISHING RECORDS"
    override val noRecordsTitle = "No records available"
    override val noRecordsSubtitle = "Tap New Record after a fishing trip to record full income, owner share, crew earnings, and expenses."
    override val createFirstRecord = "Create First Record"
    override val noDate = "No date"
    override val crewCountLabel = "crew"
    override val eachLabel = "Each"
    override val crewPoolLabel = "Crew Pool"
    override val newFishingRecord = "New Fishing Record"
    override val resumeDraft = "Resume Draft"
    override val editRecordPrefix = "Edit Record #"
    override val dateOptional = "DATE (Optional)"
    override val dateRequired = "DATE *"
    override val fullAmountReq = "FULL AMOUNT *"
    override val ownerAmountReq = "OWNER AMOUNT *"
    override val eachCrewAmountReq = "EACH CREW AMOUNT *"
    override val savukariLabhamReq = "SAVUKARI LABHAM *"
    override val remainingMigliOpt = "REMAINING (MIGLI) (Optional)"
    override val expansionKharchuOpt = "EXPANSION (KHARCHU) (Optional)"
    override val selectedCrewLabel = "Selected Crew"
    override val totalCrewAllocation = "Total Crew Allocation"
    override val crewAttendanceTitle = "Crew Attendance *"
    override val crewAttendanceSubtitle = "Tap crew members in order to assign serial numbers"
    override val noCrewRegisteredYet = "No crew members registered yet. Tap ADD CREW below to add your fishing crew."
    override val addCrew = "Add Crew"
    override val clearFormTitle = "Clear Form?"
    override val clearFormMessage = "This will clear all entered amounts, date, and crew selections from this unsaved form."
    override val attendingCrewMembers = "ATTENDING CREW MEMBERS"
    override val deleteRecordTitle = "Delete Record?"
    override val deleteRecordMessage = "Are you sure you want to delete this record? Its income allocation will be removed from every attending crew member and dashboard totals will update immediately."
    override val recordNotFound = "Record not found."
    override val unsavedChangesTitle = "UNSAVED CHANGES"
    override val unsavedChangesMessage = "You have unsaved changes. What would you like to do?"
    override val pressBackAgainToExit = "Press back again to exit."
    override val exitAppTitle = "EXIT APPLICATION?"
    override val exitAppMessage = "Are you sure you want to exit MY CREW?"
    override val crewManagementTitle = "Crew Management"
    override val activeLabel = "Active"
    override val archivedLabel = "Archived"
    override val noArchivedCrewTitle = "No archived crew members"
    override val noActiveCrewTitle = "No crew members yet"
    override val noActiveCrewSubtitle = "Tap Add Crew below to register your crew members. You can also record advances anytime."
    override val noArchivedCrewSubtitle = "Archived profiles keep their full historical income, advances, and payment records."
    override val earnedLabel = "EARNED"
    override val advanceLabel = "ADVANCE"
    override val paidLabel = "PAID"
    override val payableLabel = "PAYABLE"
    override val remainingPayable = "REMAINING PAYABLE"
    override val balanceLabel = "BALANCE"
    override val excessAdvanceLabel = "EXCESS ADVANCE"
    override val statusPending = "PENDING PAYMENT"
    override val statusPartiallyPaid = "PARTIALLY PAID"
    override val statusFullyPaid = "FULLY PAID"
    override val statusSettled = "SETTLED"
    override val statusExcessAdvance = "EXCESS ADVANCE"
    override val statusArchived = "ARCHIVED"
    override val recordAdvance = "Record Advance"
    override val settlePayment = "Settle Payment"
    override val tripIncomeHistory = "TRIP INCOME HISTORY"
    override val advanceHistory = "ADVANCE HISTORY"
    override val paymentHistory = "PAYMENT HISTORY"
    override val noIncomeHistory = "No fishing trip income recorded yet."
    override val noAdvanceHistory = "No advance transactions recorded yet."
    override val noPaymentHistory = "No settlement payments recorded yet."
    override val deleteCrewTitle = "Delete Crew Member?"
    override val historyProtectedTitle = "Financial History Protected"
    override val archiveProfile = "Archive Profile"
    override val addCrewMember = "Add Crew Member"
    override val editCrewProfile = "Edit Crew Profile"
    override val fullNameReq = "Full Name *"
    override val mobileOptional = "Mobile Number (Optional)"
    override val camera = "Capture Photo"
    override val gallery = "Gallery"
    override val removePhoto = "Remove photo"
    override val offlinePhotoNote = "Photos and profiles are stored securely on this device for offline use."
    override val editProfilePhoto = "EDIT PROFILE PHOTO"
    override val rotateLeft = "Rotate Left"
    override val rotateRight = "Rotate Right"
    override val zoomIn = "Zoom In"
    override val zoomOut = "Zoom Out"
    override val savePhoto = "SAVE PHOTO"
    override val photoEditorHint = "Drag or pinch to center the face inside the circle"
    override val editAdvanceTitle = "Edit Advance"
    override val selectCrewForAdvance = "Select Crew for Advance"
    override val tapCrewReceivingAdvance = "Tap the crew member receiving the advance:"
    override val advanceAmountReq = "ADVANCE AMOUNT *"
    override val advanceZeroIncomeHint = "Advances can be recorded even if earned income is ₹0."
    override val notesOptional = "NOTES (Optional)"
    override val saveAdvance = "SAVE ADVANCE"
    override val updateAdvance = "UPDATE ADVANCE"
    override val deleteAdvanceTitle = "Delete Advance Entry?"
    override val change = "Change"
    override val settlePaymentTitle = "Settle Payment"
    override val editPaymentTitle = "Edit Payment"
    override val totalEarnedIncome = "TOTAL EARNED INCOME"
    override val previouslyPaid = "PREVIOUSLY PAID"
    override val upiAmount = "UPI"
    override val cashAmount = "CASH"
    override val bankTransferAmount = "BANK TRANSFER"
    override val totalPaidNow = "TOTAL PAID"
    override val stillRemaining = "STILL REMAINING"
    override val paymentExceedsError = "Total payment cannot exceed the remaining payable amount."
    override val paymentZeroError = "Enter an amount greater than zero in at least one payment method."
    override val paymentNotesLabel = "PAYMENT NOTES (Optional)"
    override val paymentNotesPlaceholder = "Enter payment details or additional notes..."
    override val paymentDateLabel = "SETTLEMENT DATE *"
    override val confirmPayment = "CONFIRM PAYMENT"
    override val updatePayment = "UPDATE PAYMENT"
    override val deletePaymentTitle = "Delete Payment?"
    override val deletePaymentMessage = "Delete this settlement payment? The crew member's remaining payable balance and status will update automatically."
    override val paymentPrefix = "PAYMENT #"
    override val voiceInputTitle = "Voice Input"
    override val speakingNow = "Speak amount now..."
    override val speakAgain = "Speak Again"
    override val stopListening = "Stop"
    override val useAmount = "Use Amount"
    override val recognizedAmountLabel = "Recognized Amount (review before applying)"
    override val micPermissionReason = "Microphone permission is needed to speak amounts in Telugu or English into numeric fields."
    override val micPermissionDenied = "Microphone permission denied. Tap Retry to allow, or enter digits manually."
    override val micPermissionPermanent = "Microphone permission is turned off in Android settings. Open Settings to enable it, or enter digits manually."
    override val cameraPermissionReason = "Camera permission is needed to capture a crew member's profile photo."
    override val cameraPermissionDenied = "Camera permission denied. Tap Retry to try again or choose a photo from Gallery."
    override val cameraPermissionPermanent = "Camera permission is turned off in Android settings. Open Settings to enable it or choose from Gallery."
    override val allowPermission = "Allow Permission"
    override val voiceOfflineUnavailable = "Speech recognition service is unavailable on this device. Manual numeric entry works fully offline."
    override val voiceTeluguUnsupported = "Telugu voice recognition is not available on this device. Please install a Speech Service or Language Pack with Telugu support."
    override val voiceInternetRequired = "Internet connection is required for Telugu voice recognition."
    override val voiceServiceUnavailable = "Voice recognition service is unavailable. Please check the Speech Recognition Service on your device."
    override val voiceRecognitionFailed = "Could not recognize your speech clearly. Please try again."
    override val voiceEnglishUnsupported = "English (India) voice recognition is not available on this device. Please check your Speech Service or Language Pack."
    override val voiceOnlineNote = "Telugu voice may require internet unless an offline Telugu pack is installed."
    override val voiceUseSystemInput = "Try System Voice Input"
    override val settingsTitle = "Settings & Support"
    override val settingsSubtitle = "Preferences are saved locally on this device"
    override val displayPreferences = "DISPLAY PREFERENCES"
    override val inputPreferences = "INPUT PREFERENCES"
    override val soundPreferences = "SOUND PREFERENCES"
    override val languagePreferences = "LANGUAGE PREFERENCES"
    override val dataManagementSection = "DATA MANAGEMENT"
    override val appInfoSection = "APP INFORMATION"
    override val inWordsTitle = "IN WORDS"
    override val inWordsSubtitle = "Show financial amounts in words on Main Dashboard"
    override val ownerSahukariSettingTitle = "OWNER + SAHUKARI LABHAM TOTAL"
    override val ownerSahukariSettingSubtitle = "Show combined Owner + Savukari card on Dashboard"
    override val micSettingTitle = "MIC"
    override val micSettingSubtitle = "Show voice input icons beside record amount fields"
    override val beepSoundTitle = "BEEP SOUND"
    override val beepSoundSubtitle = "Play a subtle click sound for important actions"
    override val appLanguageTitle = "APP LANGUAGE"
    override val appLanguageSubtitle = "Change the entire app interface language"
    override val inWordsLanguageTitle = "IN WORDS LANGUAGE"
    override val inWordsLanguageSubtitle = "Choose English or Telugu for dashboard words"
    override val backupRestoreTitle = "OFFLINE BACKUP & RESTORE"
    override val backupRestoreSubtitle = "Save a local JSON copy of all records, crew profiles, photos, advances, and settlements."
    override val exportBackup = "Export"
    override val restoreBackup = "Restore"
    override val clearAllData = "CLEAR ALL DATA"
    override val clearAllDataSubtitle = "Permanently removes records, drafts, advances, and settlements. Crew profiles and settings stay safe."
    override val changePin = "Change PIN"
    override val clearAllDataDialogTitle = "Clear All Financial Data?"
    override val clearAllDataDialogMessage = "Warning: This permanently deletes ALL saved fishing records, drafts, attendance, advances, and payment settlements. Crew profiles (names, photos, mobiles) and settings will NOT be deleted."
    override val enterPinLabel = "Enter Data-Clear PIN"
    override val defaultPinHint = "Default PIN is 1234 or 0000"
    override val confirmClear = "Confirm Clear"
    override val incorrectPin = "Incorrect PIN. Please try again."
    override val changePinTitle = "Change Data-Clear PIN"
    override val currentPinLabel = "Current PIN (default 1234 / 0000)"
    override val newPinLabel = "New PIN (4–6 digits)"
    override val updatePin = "Update PIN"
    override val customerSupportTitle = "CUSTOMER SUPPORT"
    override val supportMessageEn = "Have any questions or need assistance? Please contact us using the phone number or email address provided below."
    override val supportMessageTe = "మీకు ఏవైనా సందేహాలు ఉన్నా లేదా సహాయం కావాలన్నా, క్రింద ఇచ్చిన మొబైల్ నంబర్ లేదా ఈమెయిల్ ద్వారా మమ్మల్ని సంప్రదించండి."
    override val mobileNumberLabel = "Mobile Number"
    override val emailLabel = "Email"
    override val appVersionLabel = "MY CREW • Version 1.2 (Offline)"
    override val recordCalculator = "Record Calculator"
    override val recordCalculatorSubtitle = "Split fishing income using saved Sahukari Labham %"
    override val fullAmountInputLabel = "FULL AMOUNT"
    override val totalCrewInputLabel = "TOTAL CREW"
    override val calculate = "CALCULATE"
    override val calculationResults = "CALCULATION RESULTS"
    override val remainingAmountLabel = "Remaining Amount"
    override val totalCrewShareLabel = "Total Crew Share"
    override val eachCrewIncomeLabel = "Each Crew Income"
    override val convertToRecord = "CONVERT TO RECORD"
    override val sahukariPercentSettingTitle = "Sahukari Labham %"
    override val sahukariPercentSettingSubtitle = "Default percentage used by Record Calculator (does not alter old records)"
    override val sahukariPercentSave = "Save %"
    override val sahukariPercentInvalid = "Enter a valid percentage between 0 and 100."
    override val sahukariPercentSavedMsg = "Sahukari Labham percentage saved."
    override val calcErrorRequiredAmount = "Please enter Full Amount."
    override val calcErrorInvalidAmount = "Enter a valid numeric amount."
    override val calcErrorPositiveAmount = "Full Amount must be greater than zero."
    override val calcErrorRequiredCrew = "Please enter Total Crew."
    override val calcErrorWholeCrew = "Total Crew must be a whole number."
    override val calcErrorPositiveCrew = "Total Crew must be at least 1."
    override val calcRoundingNote = "Rounding difference kept traceable (no money lost or created):"
    override val calcExactValueNote = "Exact share:"
    override val maxCrewLimitLabel = "MAX CREW LIMIT (from Calculator)"
    override val crewLimitExceededMsg = "You can select only %d crew members for this record."
    override val crewLimitExcessBeforeSaveMsg = "Selected crew (%1\$d) exceeds limit (%2\$d). Deselect extra crew or increase the limit before saving."
    override val sortByLabel = "SORT BY"
    override val sortSerialAsc = "Serial Record Number"
    override val sortLatestCreated = "Latest Record Number"
    override val sortHighAmount = "High Amount"
    override val sortLowAmount = "Low Amount"
    override val allCrewListTitle = "All Crew Members"
    override val allCrewListSubtitle = "Tap a crew profile to open the phone dialer"
    override val advanceCrewListTitle = "Crew Advances"
    override val advanceCrewListSubtitle = "Only crew with non-zero advance balance"
    override val noCrewWithAdvanceTitle = "No outstanding advances"
    override val noCrewWithAdvanceSubtitle = "No crew members currently have recorded advances."
    override val mobileUnavailableMsg = "Mobile number not available. Please add a mobile number to this crew profile."
    override val editCrewAction = "Edit Crew"
    override val pickFromContacts = "PICK FROM CONTACTS"
    override val selectPhoneNumberTitle = "Select Phone Number"
    override val contactsPermissionReason = "Contacts access is needed only to pick the selected crew member's phone number. Contacts are never uploaded."
    override val contactsPermissionDenied = "Contacts permission denied. You can continue entering the mobile number manually or use the system picker."
    override val contactsPickerFallbackHint = "Manual entry remains fully available."
    override val tripsUpperLabel = "TRIPS"
    override val viewReportHint = "Tap for record-wise report"
    override val reportSahukariTitle = "Sahukari Labham Report"
    override val reportOwnerTitle = "Owner Amount Report"
    override val reportCrewIncomeTitle = "Total Crew Income Report"
    override val reportRemainingTitle = "Remaining (Migli) Report"
    override val reportEmptyTitle = "No contributing records"
    override val reportEmptySubtitle = "Saved records contributing to this category will appear here."
    override val reportSahukariPercentLabel = "Sahukari %"
    override val reportAttendingCrewLabel = "Attending Crew"
    override val reportTotalPrefix = "TOTAL"
    override val reportRecordsCountSuffix = "records"
    override val voiceSystemDefault = "System"
    override val voiceLaunchSystemBtn = "Speak with System Voice Input"
    override val voiceCancelled = "Voice input cancelled. Manual entry is still available."
}

object TeluguStrings : AppStrings {

    override val languageCode = WordsLanguage.TELUGU
    override val navDashboard = "డాష్‌బోర్డ్"
    override val navRecords = "రికార్డులు"
    override val navCrew = "సిబ్బంది"
    override val navSettings = "సెట్టింగ్స్"
    override val appTitle = "MY CREW"
    override val appDeveloperLabel = "యాప్ డెవలపర్"
    override val appTagline = "ఆఫ్‌లైన్ చేపల ఆదాయం & సిబ్బంది నిర్వహణ"
    override val offlineReady = "ఆఫ్‌లైన్ సిద్ధం"
    override val save = "సేవ్ చేయండి"
    override val saving = "సేవ్ అవుతోంది..."
    override val clear = "క్లియర్ చేయండి"
    override val edit = "ఎడిట్ చేయండి"
    override val delete = "డిలీట్ చేయండి"
    override val archive = "ఆర్కైవ్ చేయండి"
    override val restore = "తిరిగి పొందండి"
    override val cancel = "రద్దు చేయండి"
    override val confirm = "నిర్ధారించండి"
    override val discard = "వదిలేయండి"
    override val saveAsDraft = "డ్రాఫ్ట్‌గా సేవ్ చేయండి"
    override val retry = "మళ్లీ ప్రయత్నించండి"
    override val openSettings = "సెట్టింగ్స్ తెరవండి"
    override val exit = "బయటకు వెళ్లండి"
    override val fullAmountTotal = "మొత్తం ఆదాయం"
    override val ownerAmountTotal = "యజమాని వాటా మొత్తం"
    override val eachCrewAmountTotal = "సిబ్బంది ఆదాయం మొత్తం"
    override val savukariLabhamTotal = "సావుకారి లాభం మొత్తం"
    override val remainingMigliTotal = "మిగిలిన మొత్తం (మిగిలి)"
    override val expansionKharchuTotal = "ఖర్చు మొత్తం (ఖర్చు)"
    override val totalCrew = "మొత్తం సిబ్బంది"
    override val totalAdvance = "మొత్తం అడ్వాన్స్"
    override val totalPaid = "మొత్తం చెల్లించినది"
    override val ownerSahukariTotal = "యజమాని + సావుకారి లాభం"
    override val allTimeSummary = "మొత్తం ఆర్థిక సారాంశం"
    override val newRecord = "కొత్త రికార్డు"
    override val advance = "అడ్వాన్స్"
    override val crewShort = "సిబ్బంది"
    override val tripsLabel = "ట్రిప్పులు"
    override val draftsExcludedNote = "డ్రాఫ్ట్‌లు మొత్తంలో కలపబడలేదు"
    override val recordsTitle = "రికార్డులు"
    override val recordsSubtitle = "చేపల ఆదాయం & సిబ్బంది కేటాయింపులు"
    override val totalRecords = "మొత్తం రికార్డులు"
    override val totalCrewMembers = "మొత్తం సిబ్బంది"
    override val draftsSection = "డ్రాఫ్ట్‌లు — మొత్తంలో కలవవు"
    override val savedRecordsSection = "సేవ్ చేసిన రికార్డులు"
    override val noRecordsTitle = "రికార్డులు లేవు"
    override val noRecordsSubtitle = "ట్రిప్ తర్వాత ఆదాయం, యజమాని వాటా, సిబ్బంది వాటా మరియు ఖర్చులు నమోదు చేయడానికి కొత్త రికార్డు నొక్కండి."
    override val createFirstRecord = "మొదటి రికార్డు సృష్టించండి"
    override val noDate = "తేదీ లేదు"
    override val crewCountLabel = "మంది"
    override val eachLabel = "ఒక్కొక్కరికి"
    override val crewPoolLabel = "సిబ్బంది మొత్తం"
    override val newFishingRecord = "కొత్త చేపల రికార్డు"
    override val resumeDraft = "డ్రాఫ్ట్ కొనసాగించండి"
    override val editRecordPrefix = "రికార్డు ఎడిట్ #"
    override val dateOptional = "తేదీ (ఐచ్ఛికం)"
    override val dateRequired = "తేదీ *"
    override val fullAmountReq = "మొత్తం ఆదాయం *"
    override val ownerAmountReq = "యజమాని వాటా *"
    override val eachCrewAmountReq = "ఒక్కొక్క సిబ్బంది వాటా *"
    override val savukariLabhamReq = "సావుకారి లాభం *"
    override val remainingMigliOpt = "మిగిలిన మొత్తం (మిగిలి) (ఐచ్ఛికం)"
    override val expansionKharchuOpt = "ఖర్చు (ఖర్చు) (ఐచ్ఛికం)"
    override val selectedCrewLabel = "ఎంచుకున్న సిబ్బంది"
    override val totalCrewAllocation = "మొత్తం సిబ్బంది వాటా"
    override val crewAttendanceTitle = "సిబ్బంది హాజరు *"
    override val crewAttendanceSubtitle = "వరుస సంఖ్య కోసం సిబ్బందిని క్రమంగా ఎంచుకోండి"
    override val noCrewRegisteredYet = "ఇంకా సిబ్బంది నమోదు కాలేదు. క్రింద ఉన్న సిబ్బందిని జోడించండి బటన్ నొక్కండి."
    override val addCrew = "సిబ్బందిని జోడించండి"
    override val clearFormTitle = "ఫారమ్ క్లియర్ చేయాలా?"
    override val clearFormMessage = "నమోదు చేసిన మొత్తాలు, తేదీ మరియు సిబ్బంది ఎంపికలు అన్నీ తొలగించబడతాయి."
    override val attendingCrewMembers = "హాజరైన సిబ్బంది"
    override val deleteRecordTitle = "రికార్డు డిలీట్ చేయాలా?"
    override val deleteRecordMessage = "ఈ రికార్డును డిలీట్ చేయాలా? సిబ్బంది ఆదాయం మరియు డాష్‌బోర్డ్ మొత్తాలు వెంటనే మారుతాయి."
    override val recordNotFound = "రికార్డు కనిపించలేదు."
    override val unsavedChangesTitle = "సేవ్ చేయని మార్పులు"
    override val unsavedChangesMessage = "మీరు సేవ్ చేయని మార్పులు ఉన్నాయి. మీరు ఏమి చేయాలనుకుంటున్నారు?"
    override val pressBackAgainToExit = "బయటకు వెళ్లడానికి మళ్లీ బ్యాక్ నొక్కండి."
    override val exitAppTitle = "యాప్ నుండి బయటకు వెళ్లాలా?"
    override val exitAppMessage = "మీరు MY CREW నుండి బయటకు వెళ్లాలనుకుంటున్నారా?"
    override val crewManagementTitle = "సిబ్బంది నిర్వహణ"
    override val activeLabel = "సక్రియం"
    override val archivedLabel = "ఆర్కైవ్"
    override val noArchivedCrewTitle = "ఆర్కైవ్ చేసిన సిబ్బంది లేరు"
    override val noActiveCrewTitle = "ఇంకా సిబ్బంది లేరు"
    override val noActiveCrewSubtitle = "సిబ్బందిని నమోదు చేయడానికి క్రింద ఉన్న సిబ్బందిని జోడించండి బటన్ నొక్కండి."
    override val noArchivedCrewSubtitle = "ఆర్కైవ్ చేసిన ప్రొఫైళ్ల పాత ఆదాయం, అడ్వాన్స్ మరియు చెల్లింపు వివరాలు సురక్షితంగా ఉంటాయి."
    override val earnedLabel = "సంపాదన"
    override val advanceLabel = "అడ్వాన్స్"
    override val paidLabel = "చెల్లించినది"
    override val payableLabel = "ఇవ్వాల్సినది"
    override val remainingPayable = "ఇంకా చెల్లించాల్సిన మొత్తం"
    override val balanceLabel = "మిగులు"
    override val excessAdvanceLabel = "అదనపు అడ్వాన్స్"
    override val statusPending = "పెండింగ్‌లో ఉంది"
    override val statusPartiallyPaid = "పాక్షికంగా చెల్లించబడింది"
    override val statusFullyPaid = "చెల్లించబడింది"
    override val statusSettled = "సరిపోయింది"
    override val statusExcessAdvance = "అదనపు అడ్వాన్స్"
    override val statusArchived = "ఆర్కైవ్ చేయబడింది"
    override val recordAdvance = "అడ్వాన్స్ నమోదు చేయండి"
    override val settlePayment = "చెల్లింపు చేయండి"
    override val tripIncomeHistory = "ట్రిప్ ఆదాయ వివరాలు"
    override val advanceHistory = "అడ్వాన్స్ వివరాలు"
    override val paymentHistory = "చెల్లింపుల వివరాలు"
    override val noIncomeHistory = "ఇంకా ట్రిప్ ఆదాయం నమోదు కాలేదు."
    override val noAdvanceHistory = "ఇంకా అడ్వాన్స్ నమోదు కాలేదు."
    override val noPaymentHistory = "ఇంకా చెల్లింపులు నమోదు కాలేదు."
    override val deleteCrewTitle = "సిబ్బందిని డిలీట్ చేయాలా?"
    override val historyProtectedTitle = "ఆర్థిక వివరాలు సురక్షితం"
    override val archiveProfile = "ప్రొఫైల్ ఆర్కైవ్ చేయండి"
    override val addCrewMember = "సిబ్బందిని జోడించండి"
    override val editCrewProfile = "ప్రొఫైల్ ఎడిట్ చేయండి"
    override val fullNameReq = "పూర్తి పేరు *"
    override val mobileOptional = "మొబైల్ నంబర్ (ఐచ్ఛికం)"
    override val camera = "ఫోటో తీయండి"
    override val gallery = "గ్యాలరీ"
    override val removePhoto = "ఫోటో తొలగించండి"
    override val offlinePhotoNote = "ఫోటోలు మరియు ప్రొఫైళ్లు ఆఫ్‌లైన్ కోసం మీ ఫోన్‌లోనే సురక్షితంగా ఉంటాయి."
    override val editProfilePhoto = "ప్రొఫైల్ ఫోటో ఎడిట్ చేయండి"
    override val rotateLeft = "ఎడమ తిప్పండి"
    override val rotateRight = "కుడి తిప్పండి"
    override val zoomIn = "జూమ్ ఇన్"
    override val zoomOut = "జూమ్ అవుట్"
    override val savePhoto = "ఫోటో సేవ్ చేయండి"
    override val photoEditorHint = "వృత్తంలో ముఖం కనిపించేలా ఫోటోను లాగండి లేదా జూమ్ చేయండి"
    override val editAdvanceTitle = "అడ్వాన్స్ ఎడిట్ చేయండి"
    override val selectCrewForAdvance = "అడ్వాన్స్ కోసం సిబ్బందిని ఎంచుకోండి"
    override val tapCrewReceivingAdvance = "అడ్వాన్స్ తీసుకునే సిబ్బందిని ఎంచుకోండి:"
    override val advanceAmountReq = "అడ్వాన్స్ మొత్తం *"
    override val advanceZeroIncomeHint = "ఆదాయం ₹0 ఉన్నా అడ్వాన్స్ నమోదు చేయవచ్చు."
    override val notesOptional = "గమనికలు (ఐచ్ఛికం)"
    override val saveAdvance = "అడ్వాన్స్ సేవ్ చేయండి"
    override val updateAdvance = "అడ్వాన్స్ అప్‌డేట్ చేయండి"
    override val deleteAdvanceTitle = "అడ్వాన్స్ డిలీట్ చేయాలా?"
    override val change = "మార్చండి"
    override val settlePaymentTitle = "చెల్లింపు చేయండి"
    override val editPaymentTitle = "చెల్లింపు ఎడిట్ చేయండి"
    override val totalEarnedIncome = "మొత్తం ఆదాయం"
    override val previouslyPaid = "ఇప్పటికే చెల్లించినది"
    override val upiAmount = "యూపీఐ (UPI)"
    override val cashAmount = "నగదు (CASH)"
    override val bankTransferAmount = "బ్యాంక్ ట్రాన్స్‌ఫర్"
    override val totalPaidNow = "మొత్తం చెల్లింపు"
    override val stillRemaining = "ఇంకా మిగిలింది"
    override val paymentExceedsError = "చెల్లింపు మొత్తం ఇంకా చెల్లించాల్సిన మొత్తాన్ని మించకూడదు."
    override val paymentZeroError = "కనీసం ఒక చెల్లింపు పద్ధతిలో సున్నా కంటే ఎక్కువ మొత్తం నమోదు చేయండి."
    override val paymentNotesLabel = "చెల్లింపు గమనికలు (ఐచ్ఛికం)"
    override val paymentNotesPlaceholder = "చెల్లింపు వివరాలు లేదా గమనికలు రాయండి..."
    override val paymentDateLabel = "చెల్లింపు తేదీ *"
    override val confirmPayment = "చెల్లింపు నిర్ధారించండి"
    override val updatePayment = "చెల్లింపు అప్‌డేట్ చేయండి"
    override val deletePaymentTitle = "చెల్లింపు డిలీట్ చేయాలా?"
    override val deletePaymentMessage = "ఈ చెల్లింపును డిలీట్ చేయాలా? చెల్లించాల్సిన మొత్తం మరియు స్థితి వెంటనే మారుతాయి."
    override val paymentPrefix = "చెల్లింపు #"
    override val voiceInputTitle = "వాయిస్ ఇన్‌పుట్"
    override val speakingNow = "ఇప్పుడు మొత్తం చెప్పండి..."
    override val speakAgain = "మళ్లీ చెప్పండి"
    override val stopListening = "ఆపండి"
    override val useAmount = "మొత్తం వాడండి"
    override val recognizedAmountLabel = "గుర్తించిన మొత్తం (సేవ్ చేసే ముందు చూసుకోండి)"
    override val micPermissionReason = "తెలుగు లేదా ఇంగ్లీష్‌లో మొత్తాన్ని చెప్పడానికి మైక్రోఫోన్ అనుమతి అవసరం."
    override val micPermissionDenied = "మైక్రోఫోన్ అనుమతి నిరాకరించబడింది. మళ్లీ ప్రయత్నించండి లేదా అంకెలు టైప్ చేయండి."
    override val micPermissionPermanent = "సెట్టింగ్స్‌లో మైక్రోఫోన్ అనుమతి ఆఫ్ చేయబడింది. సెట్టింగ్స్ తెరవండి లేదా అంకెలు టైప్ చేయండి."
    override val cameraPermissionReason = "సిబ్బంది ఫోటో తీయడానికి కెమెరా అనుమతి అవసరం."
    override val cameraPermissionDenied = "కెమెరా అనుమతి నిరాకరించబడింది. మళ్లీ ప్రయత్నించండి లేదా గ్యాలరీ నుండి ఎంచుకోండి."
    override val cameraPermissionPermanent = "సెట్టింగ్స్‌లో కెమెరా అనుమతి ఆఫ్ చేయబడింది. సెట్టింగ్స్ తెరవండి లేదా గ్యాలరీ నుండి ఎంచుకోండి."
    override val allowPermission = "అనుమతి ఇవ్వండి"
    override val voiceOfflineUnavailable = "వాయిస్ గుర్తింపు సేవ అందుబాటులో లేదు. దయచేసి మీ పరికరంలోని Speech Recognition Service ను తనిఖీ చేయండి."
    override val voiceTeluguUnsupported = "ఈ పరికరంలో తెలుగు వాయిస్ గుర్తింపు అందుబాటులో లేదు. దయచేసి తెలుగు వాయిస్ సపోర్ట్ ఉన్న Speech Service లేదా Language Pack ఇన్‌స్టాల్ చేయండి."
    override val voiceInternetRequired = "తెలుగు వాయిస్ గుర్తింపు కోసం ఇంటర్నెట్ కనెక్షన్ అవసరం."
    override val voiceServiceUnavailable = "వాయిస్ గుర్తింపు సేవ అందుబాటులో లేదు. దయచేసి మీ పరికరంలోని Speech Recognition Service ను తనిఖీ చేయండి."
    override val voiceRecognitionFailed = "మీ మాటలు సరిగ్గా గుర్తించలేకపోయాము. దయచేసి మళ్లీ ప్రయత్నించండి."
    override val voiceEnglishUnsupported = "ఈ పరికరంలో ఇంగ్లీష్ (India) వాయిస్ గుర్తింపు అందుబాటులో లేదు. దయచేసి Speech Service లేదా Language Pack తనిఖీ చేయండి."
    override val voiceOnlineNote = "ఆఫ్‌లైన్ తెలుగు ప్యాక్ లేకపోతే తెలుగు వాయిస్‌కు ఇంటర్నెట్ అవసరం."
    override val voiceUseSystemInput = "సిస్టమ్ వాయిస్ ఇన్‌పుట్ ప్రయత్నించండి"
    override val settingsTitle = "సెట్టింగ్స్ & సపోర్ట్"
    override val settingsSubtitle = "సెట్టింగ్స్ మీ ఫోన్‌లోనే సేవ్ అవుతాయి"
    override val displayPreferences = "డిస్‌ప్లే సెట్టింగ్స్"
    override val inputPreferences = "ఇన్‌పుట్ సెట్టింగ్స్"
    override val soundPreferences = "సౌండ్ సెట్టింగ్స్"
    override val languagePreferences = "భాషా సెట్టింగ్స్"
    override val dataManagementSection = "డేటా నిర్వహణ"
    override val appInfoSection = "యాప్ వివరాలు"
    override val inWordsTitle = "అక్షరాలలో మొత్తం"
    override val inWordsSubtitle = "డాష్‌బోర్డ్‌లో మొత్తాన్ని అక్షరాలలో చూపించు"
    override val ownerSahukariSettingTitle = "యజమాని + సావుకారి లాభం"
    override val ownerSahukariSettingSubtitle = "డాష్‌బోర్డ్‌లో కలిపిన కార్డు చూపించు"
    override val micSettingTitle = "మైక్ (MIC)"
    override val micSettingSubtitle = "రికార్డు ఫీల్డ్‌ల పక్కన వాయిస్ ఐకాన్ చూపించు"
    override val beepSoundTitle = "బీప్ సౌండ్"
    override val beepSoundSubtitle = "ముఖ్యమైన బటన్లకు చిన్న క్లిక్ సౌండ్ వినిపించు"
    override val appLanguageTitle = "యాప్ భాష"
    override val appLanguageSubtitle = "మొత్తం యాప్ భాషను మార్చండి"
    override val inWordsLanguageTitle = "అక్షరాల భాష"
    override val inWordsLanguageSubtitle = "డాష్‌బోర్డ్ అక్షరాలకు ఇంగ్లీష్ లేదా తెలుగు ఎంచుకోండి"
    override val backupRestoreTitle = "ఆఫ్‌లైన్ బ్యాకప్ & రీస్టోర్"
    override val backupRestoreSubtitle = "రికార్డులు, సిబ్బంది, ఫోటోలు, అడ్వాన్స్ మరియు చెల్లింపుల JSON బ్యాకప్ సేవ్ చేయండి."
    override val exportBackup = "ఎక్స్‌పోర్ట్"
    override val restoreBackup = "రీస్టోర్"
    override val clearAllData = "డేటా అంతా క్లియర్ చేయండి"
    override val clearAllDataSubtitle = "రికార్డులు, డ్రాఫ్ట్‌లు, అడ్వాన్స్ మరియు చెల్లింపులు మాత్రమే తొలగించబడతాయి. సిబ్బంది ప్రొఫైళ్లు భద్రంగా ఉంటాయి."
    override val changePin = "పిన్ మార్చండి"
    override val clearAllDataDialogTitle = "ఆర్థిక డేటా అంతా క్లియర్ చేయాలా?"
    override val clearAllDataDialogMessage = "హెచ్చరిక: అన్ని రికార్డులు, డ్రాఫ్ట్‌లు, అడ్వాన్స్ మరియు చెల్లింపులు శాశ్వతంగా తొలగించబడతాయి. సిబ్బంది ప్రొఫైళ్లు మరియు సెట్టింగ్స్ తొలగించబడవు."
    override val enterPinLabel = "డేటా-క్లియర్ పిన్ నమోదు చేయండి"
    override val defaultPinHint = "డిఫాల్ట్ పిన్: 1234 లేదా 0000"
    override val confirmClear = "క్లియర్ నిర్ధారించండి"
    override val incorrectPin = "తప్పు పిన్. మళ్లీ ప్రయత్నించండి."
    override val changePinTitle = "డేటా-క్లియర్ పిన్ మార్చండి"
    override val currentPinLabel = "ప్రస్తుత పిన్ (డిఫాల్ట్ 1234 / 0000)"
    override val newPinLabel = "కొత్త పిన్ (4–6 అంకెలు)"
    override val updatePin = "పిన్ అప్‌డేట్ చేయండి"
    override val customerSupportTitle = "కస్టమర్ సపోర్ట్"
    override val supportMessageEn = "Have any questions or need assistance? Please contact us using the phone number or email address provided below."
    override val supportMessageTe = "మీకు ఏవైనా సందేహాలు ఉన్నా లేదా సహాయం కావాలన్నా, క్రింద ఇచ్చిన మొబైల్ నంబర్ లేదా ఈమెయిల్ ద్వారా మమ్మల్ని సంప్రదించండి."
    override val mobileNumberLabel = "మొబైల్ నంబర్"
    override val emailLabel = "ఈమెయిల్"
    override val appVersionLabel = "MY CREW • వెర్షన్ 1.2 (ఆఫ్‌లైన్)"
    override val recordCalculator = "రికార్డు క్యాల్కులేటర్"
    override val recordCalculatorSubtitle = "సావుకారి లాభం % ఆధారంగా ఆదాయ విభజన లెక్కించండి"
    override val fullAmountInputLabel = "మొత్తం ఆదాయం"
    override val totalCrewInputLabel = "మొత్తం సిబ్బంది"
    override val calculate = "లెక్కించండి"
    override val calculationResults = "లెక్క ఫలితాలు"
    override val remainingAmountLabel = "మిగిలిన మొత్తం"
    override val totalCrewShareLabel = "మొత్తం సిబ్బంది వాటా"
    override val eachCrewIncomeLabel = "ఒక్కొక్క సిబ్బంది ఆదాయం"
    override val convertToRecord = "రికార్డులోకి మార్చండి"
    override val sahukariPercentSettingTitle = "సావుకారి లాభం %"
    override val sahukariPercentSettingSubtitle = "క్యాల్కులేటర్ కోసం ఉపయోగించే శాతం (పాత రికార్డులను మార్చదు)"
    override val sahukariPercentSave = "సేవ్ %"
    override val sahukariPercentInvalid = "0 నుండి 100 మధ్య సరైన శాతం నమోదు చేయండి."
    override val sahukariPercentSavedMsg = "సావుకారి లాభం శాతం సేవ్ చేయబడింది."
    override val calcErrorRequiredAmount = "దయచేసి మొత్తం ఆదాయం నమోదు చేయండి."
    override val calcErrorInvalidAmount = "సరైన సంఖ్యను నమోదు చేయండి."
    override val calcErrorPositiveAmount = "మొత్తం ఆదాయం సున్నా కంటే ఎక్కువ ఉండాలి."
    override val calcErrorRequiredCrew = "దయచేసి మొత్తం సిబ్బంది సంఖ్య నమోదు చేయండి."
    override val calcErrorWholeCrew = "సిబ్బంది సంఖ్య పూర్తి సంఖ్య అయి ఉండాలి."
    override val calcErrorPositiveCrew = "సిబ్బంది సంఖ్య కనీసం 1 ఉండాలి."
    override val calcRoundingNote = "రౌండింగ్ వ్యత్యాసం (డబ్బు నష్టం లేదా అదనపు సృష్టి లేదు):"
    override val calcExactValueNote = "ఖచ్చితమైన వాటా:"
    override val maxCrewLimitLabel = "గరిష్ట సిబ్బంది పరిమితి (క్యాల్కులేటర్ నుండి)"
    override val crewLimitExceededMsg = "ఈ రికార్డుకు మీరు %d మంది సిబ్బందిని మాత్రమే ఎంచుకోగలరు."
    override val crewLimitExcessBeforeSaveMsg = "ఎంచుకున్న సిబ్బంది (%1\$d) పరిమితిని (%2\$d) మించారు. సేవ్ చేసే ముందు సరిచేయండి."
    override val sortByLabel = "క్రమబద్ధీకరించు"
    override val sortSerialAsc = "క్రమ సంఖ్య ప్రకారం"
    override val sortLatestCreated = "తాజా రికార్డు ముందు"
    override val sortHighAmount = "ఎక్కువ మొత్తం"
    override val sortLowAmount = "తక్కువ మొత్తం"
    override val allCrewListTitle = "మొత్తం సిబ్బంది జాబితా"
    override val allCrewListSubtitle = "ఫోన్ డయలర్ తెరవడానికి సిబ్బంది కార్డును నొక్కండి"
    override val advanceCrewListTitle = "సిబ్బంది అడ్వాన్స్ జాబితా"
    override val advanceCrewListSubtitle = "అడ్వాన్స్ బాకీ ఉన్న సిబ్బంది మాత్రమే"
    override val noCrewWithAdvanceTitle = "అడ్వాన్స్‌లు లేవు"
    override val noCrewWithAdvanceSubtitle = "ప్రస్తుతం ఏ సిబ్బందికీ అడ్వాన్స్ నమోదు కాలేదు."
    override val mobileUnavailableMsg = "మొబైల్ నంబర్ అందుబాటులో లేదు. దయచేసి ఈ ప్రొఫైల్‌లో మొబైల్ నంబర్ జోడించండి."
    override val editCrewAction = "ఎడిట్ చేయండి"
    override val pickFromContacts = "కాంటాక్ట్స్ నుండి ఎంచుకోండి"
    override val selectPhoneNumberTitle = "మొబైల్ నంబర్ ఎంచుకోండి"
    override val contactsPermissionReason = "ఎంచుకున్న సిబ్బంది మొబైల్ నంబర్ తీసుకోవడానికి మాత్రమే కాంటాక్ట్స్ అనుమతి అవసరం."
    override val contactsPermissionDenied = "కాంటాక్ట్స్ అనుమతి నిరాకరించబడింది. మీరు మాన్యువల్‌గా నంబర్ టైప్ చేయవచ్చు."
    override val contactsPickerFallbackHint = "మాన్యువల్ ఎంట్రీ పూర్తిగా పని చేస్తుంది."
    override val tripsUpperLabel = "ట్రిప్పులు"
    override val viewReportHint = "వివరాల రిపోర్ట్ కోసం నొక్కండి"
    override val reportSahukariTitle = "సావుకారి లాభం రిపోర్ట్"
    override val reportOwnerTitle = "యజమాని వాటా రిపోర్ట్"
    override val reportCrewIncomeTitle = "సిబ్బంది ఆదాయం రిపోర్ట్"
    override val reportRemainingTitle = "మిగిలిన (మిగిలి) రిపోర్ట్"
    override val reportEmptyTitle = "రికార్డులు లేవు"
    override val reportEmptySubtitle = "ఈ విభాగానికి చెందిన సేవ్ చేసిన రికార్డులు ఇక్కడ కనిపిస్తాయి."
    override val reportSahukariPercentLabel = "సావుకారి %"
    override val reportAttendingCrewLabel = "హాజరైన సిబ్బంది"
    override val reportTotalPrefix = "మొత్తం"
    override val reportRecordsCountSuffix = "రికార్డులు"
    override val voiceSystemDefault = "సిస్టమ్"
    override val voiceLaunchSystemBtn = "సిస్టమ్ వాయిస్ ఇన్‌పుట్‌తో మాట్లాడండి"
    override val voiceCancelled = "వాయిస్ ఇన్‌పుట్ రద్దు చేయబడింది. మాన్యువల్ టైపింగ్ అందుబాటులో ఉంది."
}


fun appStringsFor(languageCode: String): AppStrings =
    if (languageCode == WordsLanguage.TELUGU) TeluguStrings else EnglishStrings

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
