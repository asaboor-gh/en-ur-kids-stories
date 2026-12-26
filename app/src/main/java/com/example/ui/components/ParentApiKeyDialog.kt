package com.example.ui.components

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.data.ApiKeyConfig
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.SecureApiKeyStore
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.qaidaSuccessAccent
import java.util.Locale

data class ParentReadingStats(
    val storiesRead: Int = 0,
    val totalStories: Int = 18,
    val starsEarned: Int = 0,
    val savedWords: Int = 0,
    val offlineStoriesCount: Int = 0,
    val cachedAudioBytes: Long = 0L
)

private fun SpeechSpeed.englishLabel(): String = when (this) {
    SpeechSpeed.SLOW -> "Slow"
    SpeechSpeed.NORMAL -> "Normal"
    SpeechSpeed.FAST -> "Fast"
}

private fun formatCacheSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 0.1) {
        val kb = (bytes / 1024.0).coerceAtLeast(1.0)
        String.format(Locale.US, "%.0f KB", kb)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}

/**
 * Parent Settings & Reading Overview dialog for English Urdu Stories for Kids.
 * Rendered strictly in LTR English for crisp stats, toggles, and optional API key entry.
 */
@Composable
fun ParentApiKeyDialog(
    speechStatus: SpeechStatusInfo,
    apiKeyConfig: ApiKeyConfig,
    readingStats: ParentReadingStats = ParentReadingStats(),
    showAerab: Boolean = true,
    onToggleAerab: () -> Unit = {},
    onSelectSpeechSpeed: (SpeechSpeed) -> Unit,
    onRefreshCacheStats: () -> Unit = {},
    onClearCachedAudio: ((Int) -> Unit) -> Unit = { it(0) },
    onSaveAndVerifyKey: (String, (Boolean, String) -> Unit) -> Unit,
    onRemoveKey: () -> Unit,
    onToggleGeminiTts: (Boolean) -> Unit,
    onToggleAiStoryArt: (Boolean) -> Unit = {},
    onSetParentPin: (String) -> Boolean = { false },
    onVerifyParentPin: (String) -> PinVerifyResult = { PinVerifyResult.Invalid(0) },
    onChangeParentPin: (String, String) -> PinChangeResult = { _, _ -> PinChangeResult.Error("Unavailable") },
    expandApiKeyInitially: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val deviceLockAvailable = remember(context) { isDeviceLockAvailable(context) }

    LaunchedEffect(Unit) {
        onRefreshCacheStats()
    }

    var parentUnlocked by rememberSaveable { mutableStateOf(false) }
    var showPinPrompt by rememberSaveable { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }

    val deviceCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            authError = null
            parentUnlocked = true
        }
    }

    // PIN entry / first-time setup state
    var pinInput by rememberSaveable { mutableStateOf("") }
    var pinConfirmInput by rememberSaveable { mutableStateOf("") }
    var revealPin by rememberSaveable { mutableStateOf(false) }
    var pinError by rememberSaveable { mutableStateOf<String?>(null) }

    // Cache clearing state
    var confirmClearCache by remember { mutableStateOf(false) }
    var cacheMessage by remember { mutableStateOf<String?>(null) }

    // BYOK Parent Gemini API key section
    var showAdvancedKey by rememberSaveable(apiKeyConfig.hasKey, expandApiKeyInitially) {
        mutableStateOf(apiKeyConfig.hasKey || expandApiKeyInitially)
    }
    var apiKeyInput by rememberSaveable { mutableStateOf("") }
    var revealKey by rememberSaveable { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var verifyMessage by remember { mutableStateOf<String?>(null) }
    var verifySuccess by remember { mutableStateOf(false) }

    // Change PIN inline state
    var showChangePin by rememberSaveable { mutableStateOf(false) }
    var currentPinInput by rememberSaveable { mutableStateOf("") }
    var newPinInput by rememberSaveable { mutableStateOf("") }
    var confirmNewPinInput by rememberSaveable { mutableStateOf("") }
    var changePinMessage by remember { mutableStateOf<String?>(null) }
    var changePinSuccess by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val successColor = qaidaSuccessAccent(isDark)
    val activeColor = MaterialTheme.colorScheme.primary

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Parent & Reading Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "English Urdu Stories for Kids",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // 1. Reading Progress Snapshot (always visible)
                    ReadingProgressCard(stats = readingStats, isDark = isDark)

                    // 2. Active Voice Overview
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = activeColor.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, activeColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (readingStats.offlineStoriesCount > 0) Icons.Filled.CloudDone else Icons.Filled.Cloud,
                                contentDescription = null,
                                tint = activeColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = when {
                                        apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts ->
                                            "Bundled Offline Stories + Parent Gemini Voices"
                                        apiKeyConfig.hasKey ->
                                            "Bundled Offline Stories + Parent Story Key Ready"
                                        else ->
                                            "18 Built-in Stories Ready Offline"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "All 18 built-in stories and learning words play 100% offline using ${speechStatus.bundledClipCount} bundled clips and on-device voice. Adding a parent Gemini key unlocks Today's New Story with online voices and kid-safe watercolor drawings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }

                    if (apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts && !speechStatus.lastErrorUrdu.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_tts_error_banner")
                        ) {
                            Text(
                                text = speechStatus.lastErrorUrdu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // 3. Reading Speed (always accessible)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Reading Speed",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpeechSpeed.entries.forEach { preset ->
                                val selected = speechStatus.speed == preset
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSpeechSpeed(preset) },
                                    label = {
                                        Text(
                                            text = preset.englishLabel(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("speech_speed_${preset.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // 4. Urdu Aerab (vowel marks) toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Urdu Aerab (Vowel Marks)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Helpful for beginning readers learning Urdu words",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = showAerab,
                                onCheckedChange = { onToggleAerab() },
                                modifier = Modifier.testTag("parent_aerab_switch")
                            )
                        }
                    }

                    // 5. Screen stays on notice
                    Text(
                        text = "Tip: While a full story is being read aloud, the screen stays on automatically so pages never dim mid-story.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // 6. Locked Parent Controls (storage clear, optional custom API key, PIN)
                    if (!parentUnlocked) {
                        ParentLockGate(
                            deviceLockAvailable = deviceLockAvailable,
                            hasParentPin = apiKeyConfig.hasParentPin,
                            showPinPrompt = showPinPrompt,
                            authError = authError,
                            pinInput = pinInput,
                            pinConfirmInput = pinConfirmInput,
                            revealPin = revealPin,
                            pinError = pinError,
                            onUnlockWithDevice = {
                                authError = null
                                val launchedNative = launchNativeParentAuth(
                                    context = context,
                                    onSuccess = {
                                        authError = null
                                        parentUnlocked = true
                                    },
                                    onCancelled = {},
                                    onError = { msg -> authError = msg }
                                )
                                if (!launchedNative) {
                                    val fallbackIntent = createDeviceCredentialFallbackIntent(context)
                                    if (fallbackIntent != null) {
                                        deviceCredentialLauncher.launch(fallbackIntent)
                                    } else {
                                        showPinPrompt = true
                                    }
                                }
                            },
                            onOpenPinPrompt = {
                                showPinPrompt = true
                                pinInput = ""
                                pinConfirmInput = ""
                                pinError = null
                            },
                            onPinInputChange = {
                                pinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                pinError = null
                            },
                            onPinConfirmChange = {
                                pinConfirmInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                pinError = null
                            },
                            onToggleRevealPin = { revealPin = !revealPin },
                            onCreatePin = {
                                when {
                                    !SecureApiKeyStore.isValidPinFormat(pinInput) -> {
                                        pinError = "PIN must be 4 to 8 digits."
                                    }
                                    pinInput != pinConfirmInput -> {
                                        pinError = "PINs do not match. Please try again."
                                    }
                                    onSetParentPin(pinInput) -> {
                                        pinInput = ""
                                        pinConfirmInput = ""
                                        pinError = null
                                        parentUnlocked = true
                                    }
                                    else -> {
                                        pinError = "Could not save PIN. Please try again."
                                    }
                                }
                            },
                            onVerifyPin = {
                                when (val result = onVerifyParentPin(pinInput)) {
                                    PinVerifyResult.Success -> {
                                        pinInput = ""
                                        pinError = null
                                        parentUnlocked = true
                                    }
                                    is PinVerifyResult.Invalid -> {
                                        pinError = "Incorrect PIN (${result.remainingAttempts} attempts left)."
                                        pinInput = ""
                                    }
                                    is PinVerifyResult.LockedOut -> {
                                        pinError = "Too many wrong attempts. Try again in ${result.remainingSeconds}s."
                                        pinInput = ""
                                    }
                                }
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_api_key_section"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Offline Audio Storage Card
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_storage_section")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CloudDone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "New Story Media Cache",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatCacheSize(readingStats.cachedAudioBytes),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = "Built-in stories use bundled offline audio & art. Voice clips and watercolor drawings generated for Today's New Stories are cached here — clearing this cache keeps your progress and saved words.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                    if (!confirmClearCache) {
                                        OutlinedButton(
                                            onClick = {
                                                confirmClearCache = true
                                                cacheMessage = null
                                            },
                                            enabled = readingStats.cachedAudioBytes > 0L,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("parent_clear_cache_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteSweep,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Clear Saved Voice & Drawings", fontWeight = FontWeight.SemiBold)
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { confirmClearCache = false },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                            ) {
                                                Text("Cancel")
                                            }
                                            Button(
                                                onClick = {
                                                    confirmClearCache = false
                                                    onClearCachedAudio { count ->
                                                        cacheMessage = if (count > 0) {
                                                            "Cleared $count cached media files."
                                                        } else {
                                                            "Media cache is already empty."
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.error
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("parent_clear_cache_confirm")
                                            ) {
                                                Text("Clear", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    cacheMessage?.let { msg ->
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = successColor
                                        )
                                    }
                                }
                            }

                            // Expandable Advanced BYOK Key Section
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Key,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Parent Gemini API Key",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(
                                            onClick = { showAdvancedKey = !showAdvancedKey },
                                            modifier = Modifier.testTag("parent_advanced_key_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (showAdvancedKey) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                contentDescription = if (showAdvancedKey) "Hide custom API key" else "Show custom API key"
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = showAdvancedKey) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Used strictly for Today's New Story (story text, online Gemini voice & optional watercolor drawings) using your own key (encrypted with Android Keystore). All 18 built-in stories work 100% offline without a key.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                lineHeight = 16.sp
                                            )
                                            if (apiKeyConfig.hasKey) {
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = successColor.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, successColor.copy(alpha = 0.40f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "Saved: ${apiKeyConfig.maskedKey}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                onRemoveKey()
                                                                verifyMessage = "Custom key removed."
                                                                verifySuccess = true
                                                            },
                                                            modifier = Modifier.testTag("parent_remove_key_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Delete,
                                                                contentDescription = "Remove API key",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    val localSelected = !apiKeyConfig.useGeminiTts
                                                    val geminiSelected = apiKeyConfig.useGeminiTts
                                                    FilterChip(
                                                        selected = localSelected,
                                                        onClick = { onToggleGeminiTts(false) },
                                                        label = {
                                                            Text(
                                                                text = "Device Voice",
                                                                color = if (localSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                                maxLines = 1
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("voice_mode_local_chip")
                                                    )
                                                    FilterChip(
                                                        selected = geminiSelected,
                                                        onClick = { onToggleGeminiTts(true) },
                                                        label = {
                                                            Text(
                                                                text = "Gemini Voice",
                                                                color = if (geminiSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                                maxLines = 1
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("voice_mode_gemini_chip")
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    val scenicSelected = !apiKeyConfig.useAiStoryArt
                                                    val aiArtSelected = apiKeyConfig.useAiStoryArt
                                                    FilterChip(
                                                        selected = scenicSelected,
                                                        onClick = { onToggleAiStoryArt(false) },
                                                        label = {
                                                            Text(
                                                                text = "Scenic Art",
                                                                color = if (scenicSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                                maxLines = 1
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("art_mode_scenic_chip")
                                                    )
                                                    FilterChip(
                                                        selected = aiArtSelected,
                                                        onClick = { onToggleAiStoryArt(true) },
                                                        label = {
                                                            Text(
                                                                text = "AI Drawings",
                                                                color = if (aiArtSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                                maxLines = 1
                                                            )
                                                        },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                                        ),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 48.dp)
                                                            .testTag("art_mode_ai_chip")
                                                    )
                                                }
                                                Text(
                                                    text = "AI drawings paint modest, kid-safe watercolor scenes for Today's New Story (tap New Drawing on any card to shuffle) and never depict Prophets or God.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 15.sp
                                                )
                                            }
                                            OutlinedTextField(
                                                value = apiKeyInput,
                                                onValueChange = { raw ->
                                                    apiKeyInput = SecureApiKeyStore.sanitizeApiKeyInput(raw)
                                                    verifyMessage = null
                                                },
                                                singleLine = true,
                                                label = { Text("Gemini API Key") },
                                                placeholder = { Text("Paste AIza... or AQ.... key") },
                                                visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Ascii,
                                                    autoCorrectEnabled = false
                                                ),
                                                trailingIcon = {
                                                    IconButton(onClick = { revealKey = !revealKey }) {
                                                        Icon(
                                                            imageVector = if (revealKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                            contentDescription = if (revealKey) "Hide API key" else "Show API key"
                                                        )
                                                    }
                                                },
                                                textStyle = TextStyle(fontSize = 14.sp, textDirection = TextDirection.Ltr),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("parent_api_key_input")
                                            )
                                            verifyMessage?.let { msg ->
                                                Text(
                                                    text = msg,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (verifySuccess) successColor else MaterialTheme.colorScheme.error
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    val candidate = SecureApiKeyStore.sanitizeApiKeyInput(apiKeyInput)
                                                    if (candidate.isBlank()) {
                                                        verifyMessage = "Please paste your Gemini API key first."
                                                        verifySuccess = false
                                                        return@Button
                                                    }
                                                    isVerifying = true
                                                    verifyMessage = null
                                                    onSaveAndVerifyKey(candidate) { ok, msg ->
                                                        isVerifying = false
                                                        verifySuccess = ok
                                                        verifyMessage = msg
                                                        if (ok) apiKeyInput = ""
                                                    }
                                                },
                                                enabled = !isVerifying,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("parent_save_key_button")
                                            ) {
                                                if (isVerifying) {
                                                    CircularProgressIndicator(
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                }
                                                Text(
                                                    text = if (isVerifying) "Verifying..." else "Save & Verify Key",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (apiKeyConfig.hasParentPin) {
                                TextButton(
                                    onClick = {
                                        showChangePin = !showChangePin
                                        changePinMessage = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("parent_change_pin_toggle")
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showChangePin) "Hide PIN Settings" else "Change Parent PIN")
                                }
                                AnimatedVisibility(visible = showChangePin) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = currentPinInput,
                                            onValueChange = {
                                                currentPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("Current PIN") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_current_pin_input")
                                        )
                                        OutlinedTextField(
                                            value = newPinInput,
                                            onValueChange = {
                                                newPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("New PIN (4–8 digits)") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_new_pin_input")
                                        )
                                        OutlinedTextField(
                                            value = confirmNewPinInput,
                                            onValueChange = {
                                                confirmNewPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("Confirm New PIN") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_confirm_new_pin_input")
                                        )
                                        changePinMessage?.let { msg ->
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (changePinSuccess) successColor else MaterialTheme.colorScheme.error
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (newPinInput != confirmNewPinInput) {
                                                    changePinSuccess = false
                                                    changePinMessage = "New PINs do not match."
                                                    return@OutlinedButton
                                                }
                                                when (val res = onChangeParentPin(currentPinInput, newPinInput)) {
                                                    PinChangeResult.Success -> {
                                                        changePinSuccess = true
                                                        changePinMessage = "Parent PIN updated."
                                                        currentPinInput = ""
                                                        newPinInput = ""
                                                        confirmNewPinInput = ""
                                                    }
                                                    is PinChangeResult.Error -> {
                                                        changePinSuccess = false
                                                        changePinMessage = res.message
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("parent_update_pin_button")
                                        ) {
                                            Text("Update PIN", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Kid-safe summary
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = successColor.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, successColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_safety_notice")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = successColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Kid-Safe Bilingual Library",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = successColor
                                        )
                                        Text(
                                            text = "18 illustrated English & Urdu stories (9 General, 9 Islamic), word origins, quizzes, word matching, and gentle Today's Story creation — no ads or purchases.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("speech_status_dialog_ok")
            ) {
                Text(
                    text = "Done",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}

@Composable
private fun ReadingProgressCard(
    stats: ParentReadingStats,
    isDark: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("parent_reading_stats_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Reading Progress",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatTile(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    value = "${stats.storiesRead}/${stats.totalStories}",
                    label = "Read",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Star,
                    value = "${stats.starsEarned}",
                    label = "Stars",
                    tint = QaidaGoldStar,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.Bookmark,
                    value = "${stats.savedWords}",
                    label = "Words",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Filled.CloudDone,
                    value = "${stats.offlineStoriesCount}",
                    label = "Offline",
                    tint = qaidaSuccessAccent(isDark),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ParentLockGate(
    deviceLockAvailable: Boolean,
    hasParentPin: Boolean,
    showPinPrompt: Boolean,
    authError: String?,
    pinInput: String,
    pinConfirmInput: String,
    revealPin: Boolean,
    pinError: String?,
    onUnlockWithDevice: () -> Unit,
    onOpenPinPrompt: () -> Unit,
    onPinInputChange: (String) -> Unit,
    onPinConfirmChange: (String) -> Unit,
    onToggleRevealPin: () -> Unit,
    onCreatePin: () -> Unit,
    onVerifyPin: () -> Unit
) {
    if (!showPinPrompt) {
        if (deviceLockAvailable) {
            Button(
                onClick = onUnlockWithDevice,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("parent_device_auth_button")
            ) {
                Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unlock Parent Controls", fontWeight = FontWeight.Bold)
            }
            authError?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Text(
                text = "Uses your phone's lock to protect audio storage and optional API key settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
            if (hasParentPin) {
                TextButton(
                    onClick = onOpenPinPrompt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("parent_settings_unlock_button")
                ) {
                    Text("Use App PIN Instead")
                }
            }
        } else {
            OutlinedButton(
                onClick = onOpenPinPrompt,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("parent_settings_unlock_button")
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasParentPin) "Unlock Parent Controls (PIN)" else "Set Parent PIN for Controls",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    } else if (!hasParentPin) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Create Parent PIN (4–8 digits)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = onPinInputChange,
                    singleLine = true,
                    label = { Text("New PIN") },
                    visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = onToggleRevealPin) {
                            Icon(
                                imageVector = if (revealPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (revealPin) "Hide PIN" else "Show PIN"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_pin_setup_input")
                )
                OutlinedTextField(
                    value = pinConfirmInput,
                    onValueChange = onPinConfirmChange,
                    singleLine = true,
                    label = { Text("Confirm PIN") },
                    visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_pin_confirm_input")
                )
                pinError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = onCreatePin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("parent_pin_create_button")
                ) {
                    Text("Save PIN & Continue", fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Enter Parent PIN",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = onPinInputChange,
                    singleLine = true,
                    label = { Text("PIN") },
                    visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        IconButton(onClick = onToggleRevealPin) {
                            Icon(
                                imageVector = if (revealPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (revealPin) "Hide PIN" else "Show PIN"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_pin_entry_input")
                )
                pinError?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = onVerifyPin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("parent_pin_submit_button")
                ) {
                    Text("Unlock", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
