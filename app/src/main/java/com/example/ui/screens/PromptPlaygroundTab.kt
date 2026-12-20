package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.data.ai.PlaygroundModels
import com.example.data.ai.PlaygroundParameters
import com.example.data.ai.PlaygroundPresets
import com.example.data.ai.PlaygroundRunSnapshot
import com.example.domain.model.OutputLanguage
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.PromptStudioState
import com.example.ui.viewmodel.PromptStudioViewModel
import java.util.Locale
import kotlin.math.roundToInt

private val TOKEN_OPTIONS = listOf(512, 1024, 2048, 4096, 8192)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PromptPlaygroundTab(
    studioState: PromptStudioState,
    studioViewModel: PromptStudioViewModel,
    preferredProviderId: String,
    onRefineWithHint: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val clipboard = LocalClipboardManager.current
    val result = studioState.result ?: return
    val params = studioState.playgroundParams
    val activePreset = PlaygroundPresets.detectPreset(params)
    val modelSpec = PlaygroundModels.specFor(params.modelId)

    var testLang by remember(isFa) {
        mutableStateOf(if (isFa) OutputLanguage.FA else OutputLanguage.EN)
    }
    var paramsExpanded by remember { mutableStateOf(true) }
    var refineHint by remember { mutableStateOf("") }

    val promptToRun = if (testLang == OutputLanguage.FA) result.promptPersian else result.promptEnglish

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Controls + Model Parameters Card
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.playgroundTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.playgroundSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Output language + quick summary pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = testLang == OutputLanguage.FA,
                    onClick = { testLang = OutputLanguage.FA },
                    label = { Text(if (isFa) "تست نسخه فارسی" else "Test Persian") },
                    modifier = Modifier.testTag("playground_lang_fa")
                )
                FilterChip(
                    selected = testLang == OutputLanguage.EN,
                    onClick = { testLang = OutputLanguage.EN },
                    label = { Text(if (isFa) "تست نسخه انگلیسی" else "Test English") },
                    modifier = Modifier.testTag("playground_lang_en")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick parameter presets (Precise / Balanced / Creative)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = activePreset == PlaygroundPresets.PRECISE,
                    onClick = { studioViewModel.applyPlaygroundPreset(PlaygroundPresets.PRECISE) },
                    label = { Text("${strings.playgroundPresetPrecise} · 0.2") },
                    modifier = Modifier.testTag("playground_preset_precise")
                )
                FilterChip(
                    selected = activePreset == PlaygroundPresets.BALANCED,
                    onClick = { studioViewModel.applyPlaygroundPreset(PlaygroundPresets.BALANCED) },
                    label = { Text("${strings.playgroundPresetBalanced} · 0.7") },
                    modifier = Modifier.testTag("playground_preset_balanced")
                )
                FilterChip(
                    selected = activePreset == PlaygroundPresets.CREATIVE,
                    onClick = { studioViewModel.applyPlaygroundPreset(PlaygroundPresets.CREATIVE) },
                    label = { Text("${strings.playgroundPresetCreative} · 1.25") },
                    modifier = Modifier.testTag("playground_preset_creative")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expandable Model & Parameters Section
            Surface(
                color = PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PromptYarTheme.colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { paramsExpanded = !paramsExpanded }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("playground_params_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.playgroundParamsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = "T=${formatDecimal(params.temperature, 2)}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (paramsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = if (paramsExpanded) "Collapse parameters" else "Expand parameters",
                                tint = PromptYarTheme.colors.textSecondary
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = paramsExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = PromptYarTheme.colors.border)

                            // Model Selector
                            Text(
                                text = strings.playgroundModelLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = PromptYarTheme.colors.textSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PlaygroundModels.options.forEach { spec ->
                                    FilterChip(
                                        selected = params.modelId == spec.modelId,
                                        onClick = {
                                            studioViewModel.updatePlaygroundParams { current ->
                                                current.copy(
                                                    modelId = spec.modelId,
                                                    thinkingLevel = PlaygroundModels.safeThinkingLevel(
                                                        spec.modelId,
                                                        current.thinkingLevel
                                                    )
                                                )
                                            }
                                        },
                                        label = {
                                            Text(if (isFa) spec.labelFa else spec.labelEn)
                                        },
                                        modifier = Modifier.testTag("playground_model_${spec.modelId}")
                                    )
                                }
                            }

                            // Thinking Level (strictly constrained to model-supported levels)
                            Text(
                                text = strings.playgroundThinkingLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = PromptYarTheme.colors.textSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                modelSpec.supportedThinkingLevels.forEach { level ->
                                    FilterChip(
                                        selected = params.thinkingLevel == level,
                                        onClick = {
                                            studioViewModel.updatePlaygroundParams { current ->
                                                current.copy(thinkingLevel = level)
                                            }
                                        },
                                        label = { Text(level) },
                                        modifier = Modifier.testTag("playground_thinking_$level")
                                    )
                                }
                            }

                            // Temperature Slider (0.0 – 2.0)
                            ParameterSliderRow(
                                label = strings.playgroundTemperatureLabel,
                                valueText = formatDecimal(params.temperature, 2),
                                helperText = temperatureHint(params.temperature, isFa),
                                value = params.temperature,
                                valueRange = 0.0f..2.0f,
                                steps = 39,
                                testTag = "playground_temp_slider",
                                onValueChange = { next ->
                                    val snapped = (next * 20f).roundToInt() / 20f
                                    studioViewModel.updatePlaygroundParams { it.copy(temperature = snapped) }
                                }
                            )

                            // Top-P Slider (0.10 – 1.00)
                            ParameterSliderRow(
                                label = strings.playgroundTopPLabel,
                                valueText = formatDecimal(params.topP, 2),
                                value = params.topP,
                                valueRange = 0.10f..1.00f,
                                steps = 17,
                                testTag = "playground_topp_slider",
                                onValueChange = { next ->
                                    val snapped = (next * 20f).roundToInt() / 20f
                                    studioViewModel.updatePlaygroundParams { it.copy(topP = snapped) }
                                }
                            )

                            // Top-K Slider (1 – 64)
                            ParameterSliderRow(
                                label = strings.playgroundTopKLabel,
                                valueText = params.topK.toString(),
                                value = params.topK.toFloat(),
                                valueRange = 1f..64f,
                                steps = 62,
                                testTag = "playground_topk_slider",
                                onValueChange = { next ->
                                    studioViewModel.updatePlaygroundParams { it.copy(topK = next.roundToInt()) }
                                }
                            )

                            // Max Output Tokens
                            Text(
                                text = "${strings.playgroundMaxTokensLabel}: ${params.maxOutputTokens}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PromptYarTheme.colors.textSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TOKEN_OPTIONS.forEach { limit ->
                                    FilterChip(
                                        selected = params.maxOutputTokens == limit,
                                        onClick = {
                                            studioViewModel.updatePlaygroundParams { it.copy(maxOutputTokens = limit) }
                                        },
                                        label = { Text(limit.toString()) },
                                        modifier = Modifier.testTag("playground_tokens_$limit")
                                    )
                                }
                            }

                            // Optional System Instruction Override
                            OutlinedTextField(
                                value = params.systemPromptOverride,
                                onValueChange = { next ->
                                    studioViewModel.updatePlaygroundParams { it.copy(systemPromptOverride = next) }
                                },
                                label = { Text(strings.playgroundSystemOverrideLabel) },
                                placeholder = { Text(strings.playgroundSystemOverrideHint) },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("playground_system_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { studioViewModel.resetPlaygroundParams() },
                                    modifier = Modifier.testTag("playground_reset_params")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.playgroundResetParams)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = studioState.testSampleInput,
                onValueChange = { studioViewModel.updateTestSampleInput(it) },
                label = { Text(strings.playgroundSampleInputLabel) },
                placeholder = { Text(strings.playgroundSampleInputHint) },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("playground_sample_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        studioViewModel.runPromptTest(
                            preferredProviderId = preferredProviderId,
                            promptText = promptToRun,
                            outputLanguage = testLang
                        )
                    },
                    enabled = !studioState.isTestingPrompt,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("playground_run_test_button")
                ) {
                    if (studioState.isTestingPrompt) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.playgroundRunning)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.playgroundRunAction)
                    }
                }

                if (studioState.testOutputText.isNotEmpty() && !studioState.isTestingPrompt) {
                    OutlinedButton(
                        onClick = { studioViewModel.clearTestOutput() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("playground_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = strings.playgroundClearAction,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (studioState.testError != null) {
            ErrorBanner(
                message = studioState.testError,
                onRetry = {
                    studioViewModel.runPromptTest(
                        preferredProviderId = preferredProviderId,
                        promptText = promptToRun,
                        outputLanguage = testLang
                    )
                },
                onDismiss = { studioViewModel.clearTestError() }
            )
        }

        // Live Output Card
        if (studioState.testOutputText.isNotEmpty() || studioState.isTestingPrompt) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PromptYarTheme.colors.aiBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            StatusPill(
                                text = strings.playgroundOutputLabel,
                                containerColor = PromptYarTheme.colors.aiBlueContainer,
                                contentColor = PromptYarTheme.colors.aiBlue
                            )
                            if (studioState.testModelUsed.isNotBlank()) {
                                StatusPill(
                                    text = studioState.testModelUsed,
                                    containerColor = PromptYarTheme.colors.surfaceSubtle,
                                    contentColor = PromptYarTheme.colors.textSecondary
                                )
                            }
                            val displayedTemp = studioState.playgroundHistory
                                .firstOrNull { it.outputText == studioState.testOutputText }
                                ?.parameters?.temperature ?: params.temperature
                            StatusPill(
                                text = "T=${formatDecimal(displayedTemp, 2)}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            if (studioState.testLatencyMs > 0L) {
                                StatusPill(
                                    text = "${formatDecimal((studioState.testLatencyMs / 1000.0).toFloat(), 1)}s",
                                    containerColor = PromptYarTheme.colors.mintContainer,
                                    contentColor = PromptYarTheme.colors.mint
                                )
                            }
                            if (studioState.testOutputText.isNotEmpty()) {
                                val approxTokens = (studioState.testOutputText.length / 4).coerceAtLeast(1)
                                StatusPill(
                                    text = "~$approxTokens tok",
                                    containerColor = PromptYarTheme.colors.surfaceSubtle,
                                    contentColor = PromptYarTheme.colors.textSecondary
                                )
                            }
                        }
                        if (studioState.testOutputText.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(studioState.testOutputText))
                                    onToast(strings.copiedSnackbar)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.copyAction)
                            }
                        }
                    }

                    HorizontalDivider(color = PromptYarTheme.colors.border)

                    val responseDirection = if (testLang == OutputLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr
                    CompositionLocalProvider(LocalLayoutDirection provides responseDirection) {
                        Text(
                            text = studioState.testOutputText.ifEmpty {
                                if (isFa) "در حال دریافت پاسخ زنده از Gemini…" else "Streaming live response from Gemini…"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playground_output_text")
                        )
                    }
                }
            }
        }

        // Recent Runs Comparison Strip
        if (studioState.playgroundHistory.isNotEmpty()) {
            StudioCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.playgroundHistoryTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = { studioViewModel.clearPlaygroundHistory() },
                        modifier = Modifier.testTag("playground_clear_history_button")
                    ) {
                        Text(strings.playgroundClearAction)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    studioState.playgroundHistory.forEachIndexed { idx, run ->
                        HistoryRunRow(
                            snapshot = run,
                            restoreLabel = strings.playgroundHistoryRestore,
                            index = idx,
                            onRestore = {
                                testLang = run.outputLanguage
                                studioViewModel.restorePlaygroundRun(run)
                            }
                        )
                    }
                }
            }
        }

        // Quick Refine Prompt from Test Output
        StudioCard(containerColor = PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.65f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.playgroundRefineTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = refineHint,
                onValueChange = { refineHint = it },
                placeholder = { Text(strings.playgroundRefineHint) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("playground_refine_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val hint = refineHint.trim()
                    if (hint.isNotEmpty()) {
                        onRefineWithHint(hint)
                    }
                },
                enabled = refineHint.isNotBlank() && !studioState.isGenerating,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("playground_refine_button")
            ) {
                Text(strings.playgroundRefineAction)
            }
        }
    }
}

@Composable
private fun ParameterSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    testTag: String,
    helperText: String? = null,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!helperText.isNullOrBlank()) {
                    Text(
                        text = helperText,
                        style = MaterialTheme.typography.labelSmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }
                StatusPill(
                    text = valueText,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryRunRow(
    snapshot: PlaygroundRunSnapshot,
    restoreLabel: String,
    index: Int,
    onRestore: () -> Unit
) {
    Surface(
        color = PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.5f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PromptYarTheme.colors.border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRestore)
            .testTag("playground_history_item_$index")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(
                        text = snapshot.modelUsed,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                    StatusPill(
                        text = "T=${formatDecimal(snapshot.parameters.temperature, 2)}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    StatusPill(
                        text = "${formatDecimal((snapshot.latencyMs / 1000.0).toFloat(), 1)}s",
                        containerColor = PromptYarTheme.colors.mintContainer,
                        contentColor = PromptYarTheme.colors.mint
                    )
                }
                TextButton(onClick = onRestore) {
                    Text(restoreLabel)
                }
            }
            Text(
                text = snapshot.outputText.replace('\n', ' ').trim(),
                style = MaterialTheme.typography.bodySmall,
                color = PromptYarTheme.colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatDecimal(value: Float, decimals: Int): String =
    String.format(Locale.US, "%.${decimals}f", value)

private fun temperatureHint(temp: Float, isFa: Boolean): String = when {
    temp <= 0.3f -> if (isFa) "دقیق و قابل پیش‌بینی" else "Deterministic"
    temp <= 0.9f -> if (isFa) "متعادل" else "Balanced"
    else -> if (isFa) "خلاق و متنوع" else "Creative"
}
