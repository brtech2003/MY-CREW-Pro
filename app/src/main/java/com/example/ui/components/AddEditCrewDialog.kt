package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.data.local.CrewEntity
import com.example.data.local.PhotoStorage
import com.example.domain.DateUtils
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.MyCrewColors
import kotlinx.coroutines.launch
import java.io.File

private fun normalizePickedPhone(raw: String): String {
    return raw.filter { ch -> ch.isDigit() || ch == '+' || ch == '-' || ch == ' ' }.trim().take(15)
}

private fun queryPhoneNumbersForContact(context: android.content.Context, contactUri: Uri): List<String> {
    val numbers = mutableListOf<String>()
    val idCursor = context.contentResolver.query(
        contactUri,
        arrayOf(ContactsContract.Contacts._ID),
        null,
        null,
        null
    )
    idCursor?.use { cur ->
        if (cur.moveToFirst()) {
            val idIdx = cur.getColumnIndex(ContactsContract.Contacts._ID)
            if (idIdx >= 0) {
                val contactId = cur.getString(idIdx)
                if (!contactId.isNullOrBlank()) {
                    val phoneCursor = context.contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null
                    )
                    phoneCursor?.use { pCur ->
                        val numIdx = pCur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        while (pCur.moveToNext()) {
                            if (numIdx >= 0) {
                                val cleaned = normalizePickedPhone(pCur.getString(numIdx).orEmpty())
                                if (cleaned.any { it.isDigit() } && cleaned !in numbers) {
                                    numbers.add(cleaned)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    return numbers
}

private fun querySinglePhoneFromPhoneUri(context: android.content.Context, phoneUri: Uri): String? {
    return runCatching {
        context.contentResolver.query(
            phoneUri,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            null,
            null,
            null
        )?.use { cur ->
            if (cur.moveToFirst()) {
                val idx = cur.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                if (idx >= 0) normalizePickedPhone(cur.getString(idx).orEmpty()).takeIf { it.isNotBlank() } else null
            } else null
        }
    }.getOrNull()
}

@Composable
fun AddEditCrewDialog(
    existingCrew: CrewEntity? = null,
    isSaving: Boolean = false,
    onSave: (
        crewId: Long?,
        fullName: String,
        mobileNumber: String?,
        photoPath: String?,
        onDuplicate: (String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val semantics = MyCrewColors.semantic

    var fullName by remember(existingCrew) { mutableStateOf(existingCrew?.fullName.orEmpty()) }
    var mobile by remember(existingCrew) { mutableStateOf(existingCrew?.mobileNumber.orEmpty()) }
    var photoPath by remember(existingCrew) { mutableStateOf(existingCrew?.profilePhoto) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    // Loading / duplicate-tap guards for Camera, Gallery, and Contacts
    var isPhotoBusy by remember { mutableStateOf(false) }
    var isContactPickerLaunching by remember { mutableStateOf(false) }

    // Camera permission guidance state
    var showCameraDeniedMessage by remember { mutableStateOf<String?>(null) }
    var cameraPermanentlyDenied by remember { mutableStateOf(false) }

    // Contacts permission guidance & multi-number selection state
    var showContactsDeniedMessage by remember { mutableStateOf<String?>(null) }
    var multiPhoneChoices by remember { mutableStateOf<List<String>?>(null) }

    // Photo editor source bitmap
    var editableBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        isPhotoBusy = false
        if (uri != null) {
            scope.launch {
                val bmp = PhotoStorage.loadEditableBitmapFromUri(context, uri)
                if (bmp != null) {
                    editableBitmap = bmp
                } else {
                    PhotoStorage.saveCompressedPhotoFromUri(context, uri)?.let { photoPath = it }
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        isPhotoBusy = false
        val file = pendingCameraFile
        if (success && file != null) {
            scope.launch {
                val bmp = PhotoStorage.loadEditableBitmapFromFile(file)
                if (bmp != null) editableBitmap = bmp
            }
        }
    }

    val launchCamera: () -> Unit = {
        runCatching {
            showCameraDeniedMessage = null
            isPhotoBusy = true
            val (file, uri) = PhotoStorage.createCameraCaptureFile(context)
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        }.onFailure {
            isPhotoBusy = false
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermanentlyDenied = false
            showCameraDeniedMessage = null
            launchCamera()
        } else {
            val canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: true
            cameraPermanentlyDenied = !canAskAgain
            showCameraDeniedMessage = if (cameraPermanentlyDenied) {
                s.cameraPermissionPermanent
            } else {
                s.cameraPermissionDenied
            }
        }
    }

    // Contact picker with READ_CONTACTS (supports choosing among multiple numbers on one contact)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isContactPickerLaunching = false
        val contactUri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && contactUri != null) {
            val numbers = runCatching { queryPhoneNumbersForContact(context, contactUri) }.getOrDefault(emptyList())
            when {
                numbers.size == 1 -> {
                    mobile = numbers.first()
                    mobileError = null
                    showContactsDeniedMessage = null
                }
                numbers.size > 1 -> {
                    multiPhoneChoices = numbers
                    showContactsDeniedMessage = null
                }
                else -> {
                    showContactsDeniedMessage = s.contactsPickerFallbackHint
                }
            }
        }
    }

    // Fallback zero-permission system single phone picker if READ_CONTACTS is denied
    val singlePhoneFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isContactPickerLaunching = false
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            val number = querySinglePhoneFromPhoneUri(context, uri)
            if (number != null) {
                mobile = number
                mobileError = null
                showContactsDeniedMessage = null
            }
        }
    }

    val launchContactPicker: () -> Unit = {
        if (!isContactPickerLaunching) {
            isContactPickerLaunching = true
            runCatching {
                val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
                contactPickerLauncher.launch(intent)
            }.onFailure {
                isContactPickerLaunching = false
                showContactsDeniedMessage = s.contactsPermissionDenied
            }
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showContactsDeniedMessage = null
            launchContactPicker()
        } else {
            showContactsDeniedMessage = s.contactsPermissionDenied
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        title = {
            Text(
                text = if (existingCrew == null) s.addCrewMember else s.editCrewProfile,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CrewAvatar(
                    fullName = fullName.ifBlank { "MC" },
                    photoPath = photoPath,
                    size = 76.dp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        enabled = !isPhotoBusy && !isSaving,
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) launchCamera()
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("crew_dialog_camera_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                    ) {
                        if (isPhotoBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Outlined.PhotoCamera,
                                contentDescription = s.camera,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.camera, maxLines = 1)
                    }
                    OutlinedButton(
                        enabled = !isPhotoBusy && !isSaving,
                        onClick = {
                            showCameraDeniedMessage = null
                            isPhotoBusy = true
                            runCatching {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }.onFailure { isPhotoBusy = false }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("crew_dialog_gallery_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            Icons.Outlined.PhotoLibrary,
                            contentDescription = s.gallery,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.gallery, maxLines = 1)
                    }
                }

                showCameraDeniedMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (cameraPermanentlyDenied) {
                                    TextButton(onClick = { openAppSettings(context) }) {
                                        Text(s.openSettings)
                                    }
                                } else {
                                    TextButton(onClick = {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }) {
                                        Text(s.retry)
                                    }
                                }
                            }
                        }
                    }
                }

                if (photoPath != null) {
                    TextButton(onClick = { photoPath = null }) {
                        Text(s.removePhoto, color = MaterialTheme.colorScheme.error)
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        nameError = null
                    },
                    label = { Text(s.fullNameReq) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crew_dialog_name_input")
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = {
                            mobile = normalizePickedPhone(it)
                            mobileError = null
                        },
                        label = { Text(s.mobileOptional) },
                        singleLine = true,
                        isError = mobileError != null,
                        supportingText = mobileError?.let { err -> { Text(err) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crew_dialog_mobile_input")
                    )

                    OutlinedButton(
                        enabled = !isContactPickerLaunching && !isSaving,
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.READ_CONTACTS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                launchContactPicker()
                            } else {
                                contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, semantics.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("crew_dialog_pick_contacts_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.pickFromContacts,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    showContactsDeniedMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = semantics.warningContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantics.onWarningContainer
                                )
                                TextButton(
                                    onClick = {
                                        if (!isContactPickerLaunching) {
                                            isContactPickerLaunching = true
                                            runCatching {
                                                singlePhoneFallbackLauncher.launch(
                                                    Intent(
                                                        Intent.ACTION_PICK,
                                                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI
                                                    )
                                                )
                                            }.onFailure { isContactPickerLaunching = false }
                                        }
                                    }
                                ) {
                                    Text(s.pickFromContacts)
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.offlinePhotoNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val cleanName = fullName.trim()
                    var valid = true
                    if (cleanName.isEmpty()) {
                        nameError = "Please enter Full Name."
                        valid = false
                    }
                    if (!DateUtils.isValidOptionalPhone(mobile)) {
                        mobileError = "Enter a valid 10-digit mobile number."
                        valid = false
                    }
                    if (!valid) return@Button
                    onSave(
                        existingCrew?.crewId,
                        cleanName,
                        mobile.trim().takeIf { it.isNotEmpty() },
                        photoPath
                    ) { dupName ->
                        nameError = "\"$dupName\" is already registered."
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("crew_dialog_save_button")
            ) {
                Text(s.save)
            }
        }
    )

    multiPhoneChoices?.let { choices ->
        AlertDialog(
            onDismissRequest = { multiPhoneChoices = null },
            shape = RoundedCornerShape(18.dp),
            title = { Text(s.selectPhoneNumberTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    choices.forEachIndexed { idx, num ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    mobile = num
                                    mobileError = null
                                    multiPhoneChoices = null
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < choices.lastIndex) {
                            HorizontalDivider(color = semantics.cardBorder)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { multiPhoneChoices = null }) {
                    Text(s.cancel)
                }
            }
        )
    }

    editableBitmap?.let { bmp ->
        ProfilePhotoEditorDialog(
            sourceBitmap = bmp,
            onSaved = { savedPath ->
                photoPath = savedPath
                editableBitmap = null
            },
            onCancel = { editableBitmap = null }
        )
    }
}
