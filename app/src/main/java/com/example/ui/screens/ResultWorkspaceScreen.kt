package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.appStrings
import com.example.domain.model.ContextItem
import com.example.domain.model.DiffKind
import com.example.domain.model.Project
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.VersionDiffHelper
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.QualityScoreBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PromptYarTheme
import com.example.ui.theme.PersianFontFamily
import com.example.ui.viewmodel.PromptStudioState
import com.example.ui.viewmodel.PromptStudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultWorkspaceScreen(
    studioState: PromptStudioState,
    studioViewModel: PromptStudioViewModel,
    projects: List<Project>,
    preferredProviderId: String,
    allProfileItems: List<ContextItem>,
    onToast: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    val result = studioState.result
    if (result == null) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                icon = Icons.Outlined.Info,
                title = if (isFa) "هنوز نتیجه‌ای وجود ندارد" else "No result yet",
                message = if (isFa) "ایده‌ای را در مرحله اول وارد کنید و پرامپت را تولید کنید." else "Compose an idea and generate a prompt to inspect it here."
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showRegenerateDialog by remember { mutableStateOf(false) }
    var showProjectDialog by remember { mutableStateOf(false) }
    var pendingExportContent by remember { mutableStateOf("") }
    var compareFromVersion by remember { mutableStateOf<Long?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null && pendingExportContent.isNotEmpty()) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(pendingExportContent.toByteArray(Charsets.UTF_8))
                }
                onToast(if (isFa) "فایل با موفقیت ذخیره شد" else "Exported successfully")
            } catch (e: Exception) {
                onToast(e.localizedMessage ?: "Export failed")
            }
        }
    }

    val activeTextForTab = when (selectedTab) {
        1 -> result.promptEnglish
        2 -> result.promptPersian
        else -> if (isFa) result.promptPersian else result.promptEnglish
    }

    val tabs = listOf(
        strings.tabFormatted,
        strings.tabEnglish,
        strings.tabPersian,
        strings.tabQuality,
        strings.tabContextUsed,
        strings.tabWarnings,
        strings.tabVersions,
        strings.tabTestLive
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Result header card
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, PromptYarTheme.colors.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(result.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${PromptyarRegistry.toolById(studioState.destinationToolId).name} · v${studioState.activeVersionNumber} · ${result.modelId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PromptYarTheme.colors.textSecondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val (syncText, syncBg, syncFg) = when {
                            studioState.isSaving -> Triple(
                                if (isFa) "در حال ذخیره…" else "Saving…",
                                PromptYarTheme.colors.aiBlueContainer,
                                PromptYarTheme.colors.aiBlue
                            )
                            studioState.savedPromptId != null -> Triple(
                                if (isFa) "همگام" else "Synced",
                                PromptYarTheme.colors.mintContainer,
                                PromptYarTheme.colors.mint
                            )
                            else -> Triple(
                                if (isFa) "ذخیره‌نشده" else "Unsaved",
                                PromptYarTheme.colors.amberContainer,
                                PromptYarTheme.colors.amber
                            )
                        }
                        StatusPill(text = syncText, containerColor = syncBg, contentColor = syncFg)
                        QualityScoreBadge(score = result.qualityReview.overallScore)
                    }
                }

                // Action toolbar (all 48dp accessible touch targets via FlowRow / buttons)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { selectedTab = 7 },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("result_test_live_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.tabTestLive)
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(activeTextForTab))
                            onToast(strings.copiedSnackbar)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("result_copy_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.copyAction)
                    }
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        enabled = studioState.savedPromptId != null,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("result_edit_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.editAction)
                    }
                    OutlinedButton(
                        onClick = { showRegenerateDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("result_regenerate_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.regenerateAction)
                    }
                    OutlinedButton(
                        onClick = { showProjectDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.saveToProject)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingExportContent = activeTextForTab
                            exportLauncher.launch("${result.title.take(30).replace(' ', '_')}.txt")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportTxt)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingExportContent = "# ${result.title}\n\n## English\n${result.promptEnglish}\n\n## Persian\n${result.promptPersian}\n"
                            exportLauncher.launch("${result.title.take(30).replace(' ', '_')}.md")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.exportMarkdown)
                    }
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, result.title)
                                putExtra(Intent.EXTRA_TEXT, activeTextForTab)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, strings.shareAction))
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.shareAction)
                    }
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("result_tab_$idx")
                )
            }
        }

        if (studioState.error != null) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ErrorBanner(
                    message = studioState.error.message,
                    onRetry = if (studioState.savedPromptId == null && !studioState.isSaving) {
                        { studioViewModel.retrySaveCurrentResult() }
                    } else null,
                    onDismiss = { studioViewModel.clearError() }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    PromptBodyCard(
                        title = if (isFa) "پرامپت ساختاریافته" else "Formatted Prompt",
                        body = activeTextForTab,
                        isPersianBody = isFa
                    )
                    if (result.summary.isNotBlank()) {
                        StudioCard(containerColor = PromptYarTheme.colors.surfaceSubtle) {
                            Text(result.summary, style = MaterialTheme.typography.bodySmall, color = PromptYarTheme.colors.textSecondary)
                        }
                    }
                }
                1 -> PromptBodyCard(
                    title = "English Output",
                    body = result.promptEnglish,
                    isPersianBody = false
                )
                2 -> PromptBodyCard(
                    title = "خروجی فارسی",
                    body = result.promptPersian,
                    isPersianBody = true
                )
                3 -> QualityReviewTab(result.qualityReview.overallScore, result.qualityReview.orderedDimensions(), result.qualityReview.suggestions)
                4 -> ContextUsedTab(result.approvedContextLabels, result.stagesExecuted)
                5 -> WarningsTab(result.assumptions, result.warnings)
                6 -> VersionsTab(
                    versions = studioState.versions,
                    activeVersion = studioState.activeVersionNumber,
                    compareFromVersion = compareFromVersion,
                    onToggleCompare = { vNum ->
                        compareFromVersion = if (compareFromVersion == vNum) null else vNum
                    }
                )
                7 -> PromptPlaygroundTab(
                    studioState = studioState,
                    studioViewModel = studioViewModel,
                    preferredProviderId = preferredProviderId,
                    onRefineWithHint = { hint ->
                        studioViewModel.runGeneration(preferredProviderId, allProfileItems, regenerateHint = hint)
                    },
                    onToast = onToast
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditDialog) {
        EditPromptDialog(
            initialEn = result.promptEnglish,
            initialFa = result.promptPersian,
            onSave = { en, fa, note ->
                studioViewModel.saveManualEdit(en, fa, note)
                showEditDialog = false
            },
            onDismiss = { showEditDialog = false }
        )
    }

    if (showRegenerateDialog) {
        var hint by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRegenerateDialog = false },
            title = { Text(strings.regenerateAction) },
            text = {
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    placeholder = { Text(if (isFa) "تغییر دلخواه (مثلاً: کوتاه‌تر و فنی‌تر)" else "Optional tweak (e.g., tighter constraints, cinematic lens)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateDialog = false }) { Text(strings.cancel) }
            },
            confirmButton = {
                Button(onClick = {
                    showRegenerateDialog = false
                    studioViewModel.runGeneration(preferredProviderId, allProfileItems, hint)
                }) {
                    Text(strings.regenerateAction)
                }
            }
        )
    }

    if (showProjectDialog) {
        AlertDialog(
            onDismissRequest = { showProjectDialog = false },
            title = { Text(strings.saveToProject) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (projects.isEmpty()) {
                        Text(strings.emptyProjects, style = MaterialTheme.typography.bodySmall)
                    } else {
                        projects.forEach { p ->
                            FilterChip(
                                selected = studioState.projectId == p.id,
                                onClick = {
                                    studioViewModel.assignProjectToCurrentPrompt(p.id)
                                    showProjectDialog = false
                                },
                                label = { Text(p.name) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showProjectDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun PromptBodyCard(title: String, body: String, isPersianBody: Boolean) {
    StudioCard {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(10.dp))
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isPersianBody) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Text(
                text = body,
                fontFamily = if (isPersianBody) PersianFontFamily else JetBrainsMonoFontFamily,
                fontWeight = if (isPersianBody) FontWeight.Bold else FontWeight.Normal,
                fontSize = if (isPersianBody) 14.sp else 13.sp,
                lineHeight = if (isPersianBody) 24.sp else 20.sp,
                letterSpacing = 0.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QualityReviewTab(
    overallScore: Int,
    dimensions: List<com.example.domain.model.QualityDimensionScore>,
    suggestions: List<String>
) {
    val strings = appStrings()
    val colors = PromptYarTheme.colors
    val ringColor = when {
        overallScore >= 82 -> colors.mint
        overallScore >= 60 -> colors.aiBlue
        else -> colors.amber
    }

    StudioCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(76.dp)) {
                    drawArc(
                        color = ringColor.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (overallScore / 100f),
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "$overallScore",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ringColor
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (strings.isPersian) "امتیاز تحلیلی پرامپت" else "Heuristic Quality Score", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = strings.heuristicScoreNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
        }
    }

    StudioCard {
        dimensions.forEach { dim ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (strings.isPersian) dim.labelFa else dim.labelEn, style = MaterialTheme.typography.bodyMedium)
                    Text("${dim.score}/100", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(
                    progress = { dim.score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }

    if (suggestions.isNotEmpty()) {
        StudioCard {
            Text(strings.actionableSuggestions, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            suggestions.forEach { tip ->
                Text("• $tip", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
            }
        }
    }
}

@Composable
private fun ContextUsedTab(labels: List<String>, stagesExecuted: List<String>) {
    val strings = appStrings()
    val colors = PromptYarTheme.colors
    StudioCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.mint)
            Text(if (strings.isPersian) "موارد تأییدشده استفاده شده" else "Approved Context Used", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (labels.isEmpty()) {
            Text(strings.noItemsUsed, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        } else {
            labels.forEach { label ->
                StatusPill(
                    text = "✓ $label",
                    containerColor = colors.mintContainer,
                    contentColor = colors.mint,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }
    }

    StudioCard {
        Text(if (strings.isPersian) "مراحل منطقی اجراشده" else "Logical Workflow Stages Executed", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        stagesExecuted.forEachIndexed { idx, s ->
            Text("${idx + 1}. $s", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
        }
    }
}

@Composable
private fun WarningsTab(assumptions: List<String>, warnings: List<String>) {
    val strings = appStrings()
    val colors = PromptYarTheme.colors
    StudioCard {
        Text(strings.assumptionsLabel, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (assumptions.isEmpty()) {
            Text(if (strings.isPersian) "فرضیه‌ای ثبت نشده است." else "No implicit assumptions flagged.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        } else {
            assumptions.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
            }
        }
    }
    StudioCard(borderColor = if (warnings.isNotEmpty()) colors.amber.copy(alpha = 0.5f) else colors.border) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = colors.amber)
            Text(strings.warningsLabel, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (warnings.isEmpty()) {
            Text(if (strings.isPersian) "هشداری یافت نشد." else "No warnings detected.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        } else {
            warnings.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
            }
        }
    }
}

@Composable
private fun VersionsTab(
    versions: List<com.example.domain.model.PromptVersion>,
    activeVersion: Long,
    compareFromVersion: Long?,
    onToggleCompare: (Long) -> Unit
) {
    val strings = appStrings()
    val colors = PromptYarTheme.colors
    if (versions.isEmpty()) {
        StudioCard {
            Text(if (strings.isPersian) "تاریخچه نسخه‌ها پس از ذخیره نمایش داده می‌شود." else "Version history appears once saved.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    val currentObj = versions.firstOrNull { it.versionNumber == activeVersion } ?: versions.first()

    versions.forEach { v ->
        val isComparing = compareFromVersion == v.versionNumber
        StudioCard(
            borderColor = if (v.versionNumber == activeVersion) MaterialTheme.colorScheme.primary else colors.border
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "v${v.versionNumber}" + (if (v.editNote.isNotBlank()) " · ${v.editNote}" else ""),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${v.modelId} · ${v.approvedContextLabels.size} ctx",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                QualityScoreBadge(score = v.qualityScore.toInt())
                if (v.versionNumber != activeVersion) {
                    TextButton(onClick = { onToggleCompare(v.versionNumber) }) {
                        Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.compareVersions)
                    }
                }
            }
            if (isComparing) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(8.dp))
                val diff = remember(v.id, currentObj.id) {
                    VersionDiffHelper.computeLineDiff(
                        if (strings.isPersian) v.promptPersian else v.promptEnglish,
                        if (strings.isPersian) currentObj.promptPersian else currentObj.promptEnglish
                    )
                }
                diff.take(80).forEach { line ->
                    val bg = when (line.kind) {
                        DiffKind.ADDED -> colors.mintContainer
                        DiffKind.REMOVED -> colors.dangerContainer
                        DiffKind.UNCHANGED -> Color.Transparent
                    }
                    val prefix = when (line.kind) {
                        DiffKind.ADDED -> "+ "
                        DiffKind.REMOVED -> "- "
                        DiffKind.UNCHANGED -> "  "
                    }
                    Text(
                        text = "$prefix${line.text}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditPromptDialog(
    initialEn: String,
    initialFa: String,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var enText by remember { mutableStateOf(initialEn) }
    var faText by remember { mutableStateOf(initialFa) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.saveNewVersion) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (strings.isPersian) "یادداشت نسخه" else "Version note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = enText,
                    onValueChange = { enText = it },
                    label = { Text("English") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = faText,
                    onValueChange = { faText = it },
                    label = { Text("فارسی") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
        confirmButton = {
            Button(onClick = { onSave(enText, faText, note) }) {
                Text(strings.save)
            }
        }
    )
}
