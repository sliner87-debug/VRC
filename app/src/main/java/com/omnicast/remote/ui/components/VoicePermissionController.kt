package com.omnicast.remote.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

data class VoiceCommandControllerState(
    val hasMicPermission: Boolean,
    val permissionDenied: Boolean,
    val requestPermissionAndListen: () -> Unit,
    val requestPermissionOnly: () -> Unit
)

@Composable
fun rememberVoiceCommandController(
    onTranscriptResult: (String) -> Unit,
    onVoiceError: (String?) -> Unit
): VoiceCommandControllerState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkMicGranted(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    var hasMicPermission by remember { mutableStateOf(checkMicGranted()) }
    var permissionDenied by remember { mutableStateOf(false) }
    var listenAfterGrant by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMicPermission = checkMicGranted()
                if (hasMicPermission) permissionDenied = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            onVoiceError(null)
            onTranscriptResult(spoken)
        }
    }

    fun launchSpeechRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak TV command (e.g. Channel 24, Volume up)")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            onVoiceError("Device speech service unavailable. Use the text field or quick voice phrases.")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDenied = !granted
        if (granted) {
            onVoiceError(null)
            if (listenAfterGrant) {
                launchSpeechRecognizer()
            }
        } else {
            onVoiceError("Microphone permission denied. Allow mic access or type a TV command.")
        }
    }

    return VoiceCommandControllerState(
        hasMicPermission = hasMicPermission,
        permissionDenied = permissionDenied,
        requestPermissionAndListen = {
            onVoiceError(null)
            if (checkMicGranted()) {
                hasMicPermission = true
                permissionDenied = false
                launchSpeechRecognizer()
            } else {
                listenAfterGrant = true
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        requestPermissionOnly = {
            onVoiceError(null)
            if (checkMicGranted()) {
                hasMicPermission = true
                permissionDenied = false
            } else {
                listenAfterGrant = false
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    )
}
