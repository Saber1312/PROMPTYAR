package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.PromptYarTheme

@Composable
fun VoiceInputButton(
    isPersian: Boolean,
    onResult: (String) -> Unit,
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "voice_dictation_button"
) {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnStatus by rememberUpdatedState(onStatusMessage)
    var isListening by remember { mutableStateOf(false) }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }
            override fun onError(error: Int) {
                isListening = false
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        if (isPersian) "صدایی تشخیص داده نشد. دوباره تلاش کنید." else "No speech detected. Please try again."
                    SpeechRecognizer.ERROR_AUDIO ->
                        if (isPersian) "خطا در دسترسی به میکروفون." else "Microphone recording error."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        if (isPersian) "مجوز میکروفون لازم است." else "Microphone permission is required."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        if (isPersian) "خطای شبکه هنگام تشخیص گفتار." else "Network error during speech recognition."
                    else ->
                        if (isPersian) "تشخیص گفتار ناموفق بود." else "Speech recognition unavailable."
                }
                currentOnStatus(msg)
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull()?.trim().orEmpty()
                if (transcript.isNotEmpty()) {
                    currentOnResult(transcript)
                } else {
                    currentOnStatus(
                        if (isPersian) "متنی تشخیص داده نشد." else "No speech text captured."
                    )
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
        }
    }

    fun startListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            currentOnStatus(
                if (isPersian) "تشخیص گفتار در این دستگاه در دسترس نیست." else "Speech recognition is not available on this device."
            )
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isPersian) "fa-IR" else "en-US")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, if (isPersian) "fa-IR" else "en-US")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isPersian) "ایده خود را بیان کنید…" else "Speak your prompt idea…"
            )
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            recognizer.startListening(intent)
            isListening = true
        } catch (_: Exception) {
            isListening = false
            currentOnStatus(
                if (isPersian) "شروع ضبط صدا ناموفق بود." else "Could not start voice dictation."
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening()
        } else {
            currentOnStatus(
                if (isPersian) "برای تبدیل گفتار به متن، مجوز میکروفون را فعال کنید."
                else "Enable microphone permission to dictate your idea."
            )
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_pulse_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        if (isListening) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .scale(pulseScale)
                    .background(PromptYarTheme.colors.danger.copy(alpha = 0.2f), CircleShape)
            )
        }
        IconButton(
            onClick = {
                if (isListening) {
                    try {
                        speechRecognizer?.stopListening()
                    } catch (_: Exception) {
                    }
                    isListening = false
                } else {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        startListening()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            },
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                contentDescription = if (isListening) {
                    if (isPersian) "توقف ضبط صدا" else "Stop voice dictation"
                } else {
                    if (isPersian) "ورودی صوتی ایده" else "Dictate idea with voice"
                },
                tint = if (isListening) PromptYarTheme.colors.danger else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
