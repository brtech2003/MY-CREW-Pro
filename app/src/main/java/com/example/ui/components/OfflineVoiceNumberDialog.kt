package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.data.local.WordsLanguage
import com.example.domain.DateUtils
import com.example.domain.IndianCurrency
import com.example.domain.SpeechNumberParser
import com.example.ui.i18n.LocalAppStrings
import java.util.Locale

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private const val LANG_SYSTEM = "SYSTEM"
private const val LANG_EN_IN = "en-IN"
private const val LANG_TE_IN = "te-IN"

private fun initialLangChoice(appLanguage: String): String =
    when (appLanguage) {
        WordsLanguage.TELUGU -> LANG_TE_IN
        WordsLanguage.ENGLISH -> LANG_EN_IN
        else -> LANG_SYSTEM
    }

private fun canLaunchSystemSpeechActivity(context: Context): Boolean {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    }
    return intent.resolveActivity(context.packageManager) != null
}

private fun buildSystemSpeechIntent(
    langChoice: String,
    fieldLabel: String
): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    if (langChoice != LANG_SYSTEM) {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, langChoice)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langChoice)
    } else {
        val sysTag = Locale.getDefault().toLanguageTag()
        if (sysTag.isNotBlank()) {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, sysTag)
        }
    }
    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
    putExtra(RecognizerIntent.EXTRA_PROMPT, fieldLabel)
}

/**
 * Uses Android's native system voice input (RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
 * as the primary recognition experience so Telugu and English work through the device's
 * configured speech service. Falls back cleanly to SpeechRecognizer only if the system
 * speech activity is unavailable, while preserving manual entry and existing numeric parsing.
 */
@Composable
fun OfflineVoiceNumberDialog(
    fieldLabel: String,
    defaultLanguage: String,
    onApplyDigits: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val activity = remember(context) { context.findActivity() }

    var selectedLang by remember { mutableStateOf(initialLangChoice(defaultLanguage)) }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var requestedOnce by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }
    var isSessionActive by remember { mutableStateOf(false) }
    var editableDigits by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val systemActivityAvailable = remember(context) { canLaunchSystemSpeechActivity(context) }
    val inlineRecognizerAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    val hasAnyVoiceService = systemActivityAvailable || inlineRecognizerAvailable

    var fallbackRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var autoLaunched by remember { mutableStateOf(false) }

    fun releaseFallback() {
        runCatching {
            fallbackRecognizer?.cancel()
            fallbackRecognizer?.destroy()
        }
        fallbackRecognizer = null
    }

    fun handleMatches(matches: List<String>) {
        val firstText = matches.firstOrNull().orEmpty()
        val parsed = matches.firstNotNullOfOrNull { SpeechNumberParser.parseSpokenAmount(it) }
        if (parsed != null) {
            editableDigits = parsed.toString()
            isError = false
            statusMessage = "\"$firstText\" → $parsed"
        } else {
            // Preserve any existing digits rather than overwriting with 0 or invalid text
            isError = true
            statusMessage = if (firstText.isBlank()) {
                s.voiceRecognitionFailed
            } else {
                "\"$firstText\" — ${s.voiceRecognitionFailed}"
            }
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isSessionActive = false
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
            handleMatches(matches)
        } else {
            isError = false
            statusMessage = s.voiceCancelled
        }
    }

    fun startFallbackSpeechRecognizer() {
        if (!inlineRecognizerAvailable) {
            isSessionActive = false
            isError = true
            statusMessage = s.voiceServiceUnavailable
            return
        }
        releaseFallback()
        val sr = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        if (sr == null) {
            isSessionActive = false
            isError = true
            statusMessage = s.voiceServiceUnavailable
            return
        }
        fallbackRecognizer = sr
        isSessionActive = true
        isError = false
        statusMessage = s.speakingNow

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isSessionActive = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isSessionActive = false }
            override fun onError(error: Int) {
                isSessionActive = false
                isError = true
                statusMessage = when (error) {
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> s.voiceInternetRequired
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                        if (selectedLang == LANG_TE_IN) s.voiceTeluguUnsupported else s.voiceEnglishUnsupported
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> s.micPermissionDenied
                    else -> s.voiceRecognitionFailed
                }
            }
            override fun onResults(results: Bundle?) {
                isSessionActive = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                handleMatches(matches)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = buildSystemSpeechIntent(selectedLang, fieldLabel)
        runCatching { sr.startListening(intent) }.onFailure {
            isSessionActive = false
            isError = true
            statusMessage = s.voiceServiceUnavailable
        }
    }

    fun launchNativeVoiceInput() {
        // Prevent duplicate simultaneous voice sessions
        if (isSessionActive) return
        if (!hasAnyVoiceService) {
            isError = true
            statusMessage = s.voiceServiceUnavailable
            return
        }
        if (systemActivityAvailable) {
            isSessionActive = true
            isError = false
            statusMessage = s.speakingNow
            val intent = buildSystemSpeechIntent(selectedLang, fieldLabel)
            runCatching { systemSpeechLauncher.launch(intent) }.onFailure {
                isSessionActive = false
                if (inlineRecognizerAvailable) {
                    startFallbackSpeechRecognizer()
                } else {
                    isError = true
                    statusMessage = s.voiceServiceUnavailable
                }
            }
        } else {
            startFallbackSpeechRecognizer()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        requestedOnce = true
        hasAudioPermission = granted
        if (granted) {
            permanentlyDenied = false
            launchNativeVoiceInput()
        } else {
            val canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
            } ?: true
            permanentlyDenied = !canAskAgain
            isError = true
            statusMessage = if (permanentlyDenied) s.micPermissionPermanent else s.micPermissionDenied
        }
    }

    // Automatically open native system voice recognition once when dialog opens with permission granted
    LaunchedEffect(Unit) {
        if (!autoLaunched && hasAudioPermission && hasAnyVoiceService) {
            autoLaunched = true
            launchNativeVoiceInput()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            releaseFallback()
        }
    }

    val previewWordsLang = when (selectedLang) {
        LANG_TE_IN -> WordsLanguage.TELUGU
        LANG_EN_IN -> WordsLanguage.ENGLISH
        else -> defaultLanguage
    }

    AlertDialog(
        onDismissRequest = {
            releaseFallback()
            isSessionActive = false
            onDismiss()
        },
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (hasAnyVoiceService) Icons.Filled.Mic else Icons.Outlined.MicOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${s.voiceInputTitle} • $fieldLabel",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedLang == LANG_SYSTEM,
                        onClick = {
                            releaseFallback()
                            isSessionActive = false
                            selectedLang = LANG_SYSTEM
                            statusMessage = null
                            isError = false
                        },
                        label = { Text(s.voiceSystemDefault) },
                        modifier = Modifier.testTag("voice_lang_system")
                    )
                    FilterChip(
                        selected = selectedLang == LANG_EN_IN,
                        onClick = {
                            releaseFallback()
                            isSessionActive = false
                            selectedLang = LANG_EN_IN
                            statusMessage = null
                            isError = false
                        },
                        label = { Text("English") },
                        modifier = Modifier.testTag("voice_lang_en")
                    )
                    FilterChip(
                        selected = selectedLang == LANG_TE_IN,
                        onClick = {
                            releaseFallback()
                            isSessionActive = false
                            selectedLang = LANG_TE_IN
                            statusMessage = null
                            isError = false
                        },
                        label = { Text("తెలుగు") },
                        modifier = Modifier.testTag("voice_lang_te")
                    )
                }

                if (selectedLang == LANG_TE_IN && !isError && !isSessionActive && statusMessage == null) {
                    Text(
                        text = s.voiceOnlineNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!hasAudioPermission && !requestedOnce) {
                    Text(
                        text = s.micPermissionReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isSessionActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = s.speakingNow,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else if (statusMessage != null) {
                    Text(
                        text = statusMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = editableDigits,
                    onValueChange = { editableDigits = DateUtils.sanitizeDigitsOnly(it) },
                    label = { Text(s.recognizedAmountLabel) },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_amount_preview_input")
                )

                editableDigits.toLongOrNull()?.let { amt ->
                    Text(
                        text = IndianCurrency.amountToWords(amt, previewWordsLang),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                when {
                    permanentlyDenied -> OutlinedButton(
                        onClick = { openAppSettings(context) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_open_settings_button")
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.openSettings)
                    }
                    isSessionActive && fallbackRecognizer != null -> OutlinedButton(
                        onClick = {
                            releaseFallback()
                            isSessionActive = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_stop_button")
                    ) {
                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.stopListening)
                    }
                    !hasAudioPermission -> Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_allow_permission_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (requestedOnce) s.retry else s.allowPermission)
                    }
                    else -> Button(
                        onClick = { launchNativeVoiceInput() },
                        enabled = hasAnyVoiceService && !isSessionActive,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_retry_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (statusMessage == null) s.voiceLaunchSystemBtn else s.speakAgain)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                releaseFallback()
                isSessionActive = false
                onDismiss()
            }) { Text(s.cancel) }
        },
        confirmButton = {
            Button(
                onClick = {
                    releaseFallback()
                    isSessionActive = false
                    onApplyDigits(editableDigits)
                },
                enabled = editableDigits.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("voice_apply_button")
            ) {
                Text(s.useAmount)
            }
        }
    )
}
