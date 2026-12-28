package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.data.local.CrewEntity
import com.example.data.local.PhotoStorage
import com.example.domain.DateUtils
import com.example.ui.i18n.LocalAppStrings
import kotlinx.coroutines.launch
import java.io.File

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

    var fullName by remember(existingCrew) { mutableStateOf(existingCrew?.fullName.orEmpty()) }
    var mobile by remember(existingCrew) { mutableStateOf(existingCrew?.mobileNumber.orEmpty()) }
    var photoPath by remember(existingCrew) { mutableStateOf(existingCrew?.profilePhoto) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var mobileError by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    // Camera permission guidance state
    var showCameraDeniedMessage by remember { mutableStateOf<String?>(null) }
    var cameraPermanentlyDenied by remember { mutableStateOf(false) }

    // Photo editor source bitmap
    var editableBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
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
            val (file, uri) = PhotoStorage.createCameraCaptureFile(context)
            pendingCameraFile = file
            cameraLauncher.launch(uri)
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
                modifier = Modifier.fillMaxWidth(),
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
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) launchCamera()
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        modifier = Modifier.testTag("crew_dialog_camera_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.PhotoCamera,
                            contentDescription = s.camera,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.camera)
                    }
                    OutlinedButton(
                        onClick = {
                            showCameraDeniedMessage = null
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("crew_dialog_gallery_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.PhotoLibrary,
                            contentDescription = s.gallery,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.gallery)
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

                OutlinedTextField(
                    value = mobile,
                    onValueChange = {
                        mobile = it.filter { ch -> ch.isDigit() || ch == '+' || ch == '-' || ch == ' ' }.take(15)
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
