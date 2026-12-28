package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognitionService
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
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
import androidx.compose.material.icons.outlined.RecordVoiceOver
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
import androidx.compose.runtime.mutableIntStateOf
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

private fun localeTagForAppLanguage(appLanguage: String): String =
    if (appLanguage == WordsLanguage.TELUGU) "te-IN" else "en-IN"

private fun matchesLanguage(candidate: String, targetLocale: String): Boolean {
    val normCandidate = candidate.lowercase().replace('_', '-')
    val normTarget = targetLocale.lowercase().replace('_', '-')
    val targetPrefix = normTarget.substringBefore('-')
    return normCandidate == normTarget || normCandidate.startsWith("$targetPrefix-") || normCandidate == targetPrefix
}

/**
 * Discovers installed Speech RecognitionService providers, prioritizing Google's
 * speech engines (Speech Services by Google / Google App) which have the best
 * Telugu (te-IN) and English (en-IN) support in India.
 */
private fun findRecognitionServices(context: Context): List<ComponentName> {
    val pm = context.packageManager
    val intent = Intent(RecognitionService.SERVICE_INTERFACE)
    val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        pm.queryIntentServices(intent, 0)
    }

    val preferredPackages = listOf(
        "com.google.android.tts",
        "com.google.android.googlequicksearchbox"
    )
    return resolved
        .mapNotNull { it.serviceInfo }
        .map { ComponentName(it.packageName, it.name) }
        .distinct()
        .sortedBy { comp ->
            val idx = preferredPackages.indexOf(comp.packageName)
            if (idx >= 0) idx else preferredPackages.size
        }
}

private fun canLaunchSystemSpeechActivity(context: Context): Boolean {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    }
    return intent.resolveActivity(context.packageManager) != null
}

private fun buildSpeechIntent(
    localeTag: String,
    fieldLabel: String,
    preferOffline: Boolean
): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, preferOffline)
    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
    putExtra(RecognizerIntent.EXTRA_PROMPT, fieldLabel)
    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
}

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

    var selectedLang by remember { mutableStateOf(localeTagForAppLanguage(defaultLanguage)) }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var requestedOnce by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var recognizedRaw by remember { mutableStateOf("") }
    var editableDigits by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var showSystemFallbackButton by remember { mutableStateOf(false) }

    val installedServices = remember(context) { findRecognitionServices(context) }
    val defaultRecognizerAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    val hasAnyRecognizer = defaultRecognizerAvailable || installedServices.isNotEmpty()
    val systemActivityAvailable = remember(context) { canLaunchSystemSpeechActivity(context) }

    // Index -1 uses the system default recognizer; 0..n-1 binds explicitly to installedServices[i]
    var serviceAttemptIndex by remember { mutableIntStateOf(-1) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    // Track whether the current session already fell back from offline-preferred to online
    var triedOnlineFallback by remember { mutableStateOf(false) }
    var currentAttemptOffline by remember { mutableStateOf(false) }
    var sessionToken by remember { mutableIntStateOf(0) }

    fun destroyRecognizer() {
        runCatching {
            activeRecognizer?.cancel()
            activeRecognizer?.destroy()
        }
        activeRecognizer = null
    }

    fun getOrCreateRecognizer(index: Int): SpeechRecognizer? {
        // Reuse existing recognizer if same target index and valid
        activeRecognizer?.let { existing ->
            if (index == serviceAttemptIndex) return existing
        }
        destroyRecognizer()
        serviceAttemptIndex = index
        val created = runCatching {
            if (index < 0 && defaultRecognizerAvailable) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else if (index in installedServices.indices) {
                SpeechRecognizer.createSpeechRecognizer(context, installedServices[index])
            } else if (installedServices.isNotEmpty()) {
                serviceAttemptIndex = 0
                SpeechRecognizer.createSpeechRecognizer(context, installedServices[0])
            } else {
                null
            }
        }.getOrNull()
        activeRecognizer = created
        return created
    }

    fun stopListening() {
        sessionToken++
        runCatching { activeRecognizer?.stopListening() }
        runCatching { activeRecognizer?.cancel() }
        isListening = false
    }

    fun handleMatches(matches: List<String>) {
        val firstText = matches.firstOrNull().orEmpty()
        recognizedRaw = firstText
        val parsed = matches.firstNotNullOfOrNull { SpeechNumberParser.parseSpokenAmount(it) }
        if (parsed != null) {
            editableDigits = parsed.toString()
            isError = false
            showSystemFallbackButton = false
            statusMessage = "\"$firstText\" → $parsed"
        } else {
            // Do NOT clear editableDigits and do NOT insert raw text or 0 on uncertain recognition
            isError = true
            statusMessage = if (firstText.isBlank()) {
                s.voiceRecognitionFailed
            } else {
                "\"$firstText\" — ${s.voiceRecognitionFailed}"
            }
        }
    }

    fun unsupportedMessageFor(lang: String): String =
        if (lang == "te-IN") s.voiceTeluguUnsupported else s.voiceEnglishUnsupported

    fun startWithMode(
        lang: String,
        preferOffline: Boolean,
        targetServiceIndex: Int,
        token: Int
    ) {
        if (token != sessionToken) return
        val sr = getOrCreateRecognizer(targetServiceIndex)
        if (sr == null) {
            isListening = false
            isError = true
            showSystemFallbackButton = systemActivityAvailable
            statusMessage = s.voiceServiceUnavailable
            return
        }

        currentAttemptOffline = preferOffline
        statusMessage = s.speakingNow
        isError = false
        showSystemFallbackButton = false
        recognizedRaw = ""
        isListening = true

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                if (token == sessionToken) isListening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                if (token == sessionToken) isListening = false
            }

            override fun onError(error: Int) {
                if (token != sessionToken) return
                isListening = false

                // Step 1: If offline-preferred failed because the offline pack/language wasn't ready,
                // automatically retry ONCE with online recognition enabled (preferOffline = false).
                if (currentAttemptOffline && !triedOnlineFallback && (
                        error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                            error == SpeechRecognizer.ERROR_NETWORK ||
                            error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        )
                ) {
                    triedOnlineFallback = true
                    startWithMode(lang, preferOffline = false, targetServiceIndex = serviceAttemptIndex, token = token)
                    return
                }

                // Step 2: If this recognition engine doesn't support the requested locale,
                // try the next installed RecognitionService (preferring Google Speech Services).
                if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                ) {
                    val nextIndex = serviceAttemptIndex + 1
                    if (nextIndex in installedServices.indices) {
                        triedOnlineFallback = (lang == "te-IN")
                        startWithMode(
                            lang = lang,
                            preferOffline = (lang != "te-IN"),
                            targetServiceIndex = nextIndex,
                            token = token
                        )
                        return
                    }
                }

                // Step 3: Surface accurate, actionable error message matching the actual failure cause.
                isError = true
                when (error) {
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                        showSystemFallbackButton = systemActivityAvailable
                        statusMessage = unsupportedMessageFor(lang)
                    }
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                        showSystemFallbackButton = systemActivityAvailable
                        statusMessage = if (lang == "te-IN") {
                            s.voiceInternetRequired
                        } else {
                            "Internet connection is required for voice recognition when offline English pack is unavailable."
                        }
                    }
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        statusMessage = s.micPermissionDenied
                    }
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        statusMessage = s.voiceRecognitionFailed
                    }
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                        statusMessage = s.voiceRecognitionFailed
                    }
                    SpeechRecognizer.ERROR_SERVER,
                    SpeechRecognizer.ERROR_AUDIO,
                    SpeechRecognizer.ERROR_CLIENT -> {
                        showSystemFallbackButton = systemActivityAvailable && lang == "te-IN"
                        statusMessage = s.voiceRecognitionFailed
                    }
                    else -> {
                        showSystemFallbackButton = systemActivityAvailable
                        statusMessage = s.voiceRecognitionFailed
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                if (token != sessionToken) return
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                handleMatches(matches)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (token != sessionToken) return
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    recognizedRaw = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = buildSpeechIntent(localeTag = lang, fieldLabel = fieldLabel, preferOffline = preferOffline)
        runCatching { sr.startListening(intent) }.onFailure {
            isListening = false
            isError = true
            showSystemFallbackButton = systemActivityAvailable
            statusMessage = s.voiceServiceUnavailable
        }
    }

    fun startListening() {
        if (!hasAnyRecognizer) {
            isError = true
            showSystemFallbackButton = systemActivityAvailable
            statusMessage = s.voiceServiceUnavailable
            return
        }

        val lang = selectedLang
        val token = ++sessionToken
        triedOnlineFallback = false
        showSystemFallbackButton = false
        isError = false
        recognizedRaw = ""

        val initialServiceIndex = if (defaultRecognizerAvailable) -1 else 0

        // For English (en-IN), keep the working offline-preferred behavior (with automatic online fallback).
        if (lang != "te-IN") {
            startWithMode(lang = lang, preferOffline = true, targetServiceIndex = initialServiceIndex, token = token)
            return
        }

        // For Telugu (te-IN): DO NOT blindly force EXTRA_PREFER_OFFLINE = true!
        // On Android 13+, check whether te-IN is actually installed on-device first.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val sr = getOrCreateRecognizer(initialServiceIndex)
            if (sr != null) {
                statusMessage = s.speakingNow
                isListening = true
                val checkIntent = buildSpeechIntent(localeTag = lang, fieldLabel = fieldLabel, preferOffline = false)
                runCatching {
                    sr.checkRecognitionSupport(
                        checkIntent,
                        ContextCompat.getMainExecutor(context),
                        object : RecognitionSupportCallback {
                            override fun onSupportResult(support: RecognitionSupport) {
                                if (token != sessionToken) return
                                val hasOnDevice = support.installedOnDeviceLanguages.any { matchesLanguage(it, lang) }
                                val hasOnline = support.onlineLanguages.any { matchesLanguage(it, lang) }
                                val pendingOrSupported = support.pendingOnDeviceLanguages.any { matchesLanguage(it, lang) } ||
                                    support.supportedOnDeviceLanguages.any { matchesLanguage(it, lang) }

                                when {
                                    hasOnDevice -> {
                                        // Installed offline Telugu model exists — prefer offline (auto-retries online if needed)
                                        startWithMode(lang, preferOffline = true, targetServiceIndex = serviceAttemptIndex, token = token)
                                    }
                                    hasOnline || pendingOrSupported -> {
                                        // Telugu available online — do NOT force offline!
                                        triedOnlineFallback = true
                                        startWithMode(lang, preferOffline = false, targetServiceIndex = serviceAttemptIndex, token = token)
                                    }
                                    serviceAttemptIndex + 1 in installedServices.indices -> {
                                        // Current engine does not report Telugu support; try next installed engine
                                        triedOnlineFallback = true
                                        startWithMode(lang, preferOffline = false, targetServiceIndex = serviceAttemptIndex + 1, token = token)
                                    }
                                    else -> {
                                        // Let user know clearly, while keeping system fallback button ready
                                        isListening = false
                                        isError = true
                                        showSystemFallbackButton = systemActivityAvailable
                                        statusMessage = s.voiceTeluguUnsupported
                                    }
                                }
                            }

                            override fun onError(error: Int) {
                                if (token != sessionToken) return
                                // Some OEM engines don't implement checkRecognitionSupport; fall back to online te-IN directly.
                                triedOnlineFallback = true
                                startWithMode(lang, preferOffline = false, targetServiceIndex = serviceAttemptIndex, token = token)
                            }
                        }
                    )
                    return
                }
            }
        }

        // Android 7–12 (or if checkRecognitionSupport threw): request te-IN with preferOffline = false
        // so installed Google Speech Services handles Telugu reliably instead of rejecting with ERROR_LANGUAGE_UNAVAILABLE.
        triedOnlineFallback = true
        startWithMode(lang = lang, preferOffline = false, targetServiceIndex = initialServiceIndex, token = token)
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
            handleMatches(matches)
        } else {
            isListening = false
        }
    }

    fun launchSystemSpeechFallback() {
        stopListening()
        val intent = buildSpeechIntent(
            localeTag = selectedLang,
            fieldLabel = fieldLabel,
            preferOffline = false
        )
        runCatching { systemSpeechLauncher.launch(intent) }.onFailure {
            isError = true
            statusMessage = s.voiceServiceUnavailable
        }
    }

    // Safely stop listening & sync locale immediately if the app language setting changes mid-session
    LaunchedEffect(defaultLanguage) {
        val targetLocale = localeTagForAppLanguage(defaultLanguage)
        if (targetLocale != selectedLang) {
            if (isListening) stopListening()
            selectedLang = targetLocale
            statusMessage = null
            isError = false
            showSystemFallbackButton = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sessionToken++
            destroyRecognizer()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        requestedOnce = true
        hasAudioPermission = granted
        if (granted) {
            permanentlyDenied = false
            startListening()
        } else {
            val canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
            } ?: true
            permanentlyDenied = !canAskAgain
            isError = true
            statusMessage = if (permanentlyDenied) s.micPermissionPermanent else s.micPermissionDenied
        }
    }

    AlertDialog(
        onDismissRequest = {
            stopListening()
            onDismiss()
        },
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (hasAnyRecognizer || systemActivityAvailable) Icons.Filled.Mic else Icons.Outlined.MicOff,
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedLang == "en-IN",
                        onClick = {
                            if (isListening) stopListening()
                            selectedLang = "en-IN"
                            statusMessage = null
                            isError = false
                            showSystemFallbackButton = false
                        },
                        label = { Text("English") },
                        modifier = Modifier.testTag("voice_lang_en")
                    )
                    FilterChip(
                        selected = selectedLang == "te-IN",
                        onClick = {
                            if (isListening) stopListening()
                            selectedLang = "te-IN"
                            statusMessage = null
                            isError = false
                            showSystemFallbackButton = false
                        },
                        label = { Text("తెలుగు") },
                        modifier = Modifier.testTag("voice_lang_te")
                    )
                }

                if (selectedLang == "te-IN" && !isError && !isListening && statusMessage == null) {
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

                if (isListening) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = if (recognizedRaw.isNotBlank()) "\"$recognizedRaw\"" else s.speakingNow,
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
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_amount_preview_input")
                )

                editableDigits.toLongOrNull()?.let { amt ->
                    Text(
                        text = IndianCurrency.amountToWords(
                            amt,
                            if (selectedLang == "te-IN") WordsLanguage.TELUGU else WordsLanguage.ENGLISH
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                when {
                    permanentlyDenied -> OutlinedButton(
                        onClick = { openAppSettings(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_open_settings_button")
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.openSettings)
                    }
                    isListening -> OutlinedButton(
                        onClick = { stopListening() },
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_allow_permission_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (requestedOnce) s.retry else s.allowPermission)
                    }
                    else -> OutlinedButton(
                        onClick = { startListening() },
                        enabled = hasAnyRecognizer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_retry_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.speakAgain)
                    }
                }

                if (showSystemFallbackButton && systemActivityAvailable && hasAudioPermission && !isListening) {
                    OutlinedButton(
                        onClick = { launchSystemSpeechFallback() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_system_fallback_button")
                    ) {
                        Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.voiceUseSystemInput)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                stopListening()
                onDismiss()
            }) { Text(s.cancel) }
        },
        confirmButton = {
            Button(
                onClick = {
                    stopListening()
                    onApplyDigits(editableDigits)
                },
                enabled = editableDigits.isNotEmpty(),
                modifier = Modifier.testTag("voice_apply_button")
            ) {
                Text(s.useAmount)
            }
        }
    )
}
