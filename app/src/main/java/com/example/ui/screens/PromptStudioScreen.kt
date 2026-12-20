package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.ContextItem
import com.example.domain.model.ContextItemType
import com.example.domain.model.ContextProfile
import com.example.domain.model.DetailLevel
import com.example.domain.model.OutputLanguage
import com.example.domain.model.Project
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.StageStatus
import com.example.domain.model.StudioStep
import com.example.domain.model.WorkflowMode
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.components.VoiceInputButton
import com.example.ui.components.domainIcon
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.PromptStudioState
import com.example.ui.viewmodel.PromptStudioViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PromptStudioScreen(
    studioState: PromptStudioState,
    studioViewModel: PromptStudioViewModel,
    projects: List<Project>,
    contextProfiles: List<ContextProfile>,
    contextItems: List<ContextItem>,
    preferredProviderId: String,
    onToast: (String) -> Unit,
    onOpenContextManager: () -> Unit,
    onOpenProjectsManager: () -> Unit
) {
    val strings = appStrings()
    val activeProfileItems = remember(contextItems, studioState.contextProfileId) {
        contextItems.filter { !it.archived && it.profileId == studioState.contextProfileId }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Step Indicator Strip
        StudioStepBar(
            currentStep = studioState.step,
            hasResult = studioState.result != null,
            hasInterview = studioState.interviewAnalysis != null,
            onSelectStep = { studioViewModel.goToStep(it) }
        )

        AnimatedContent(
            targetState = studioState.step,
            label = "studio_step_transition",
            modifier = Modifier.weight(1f)
        ) { step ->
            when (step) {
                StudioStep.COMPOSE -> ComposeStepContent(
                    state = studioState,
                    vm = studioViewModel,
                    projects = projects,
                    contextProfiles = contextProfiles.filter { !it.archived },
                    activeProfileItemCount = activeProfileItems.size,
                    preferredProviderId = preferredProviderId,
                    activeProfileItems = activeProfileItems,
                    onOpenContextManager = onOpenContextManager,
                    onOpenProjectsManager = onOpenProjectsManager,
                    onToast = onToast
                )
                StudioStep.INTERVIEW -> InterviewWizardContent(
                    state = studioState,
                    vm = studioViewModel
                )
                StudioStep.CONTEXT_APPROVAL -> ContextApprovalStepContent(
                    state = studioState,
                    vm = studioViewModel,
                    contextProfiles = contextProfiles,
                    activeProfileItems = activeProfileItems,
                    preferredProviderId = preferredProviderId,
                    onOpenContextManager = onOpenContextManager
                )
                StudioStep.GENERATING -> GeneratingStepContent(state = studioState)
                StudioStep.RESULT -> ResultWorkspaceScreen(
                    studioState = studioState,
                    studioViewModel = studioViewModel,
                    projects = projects,
                    preferredProviderId = preferredProviderId,
                    allProfileItems = activeProfileItems,
                    onToast = onToast
                )
            }
        }
    }
}

@Composable
private fun StudioStepBar(
    currentStep: StudioStep,
    hasResult: Boolean,
    hasInterview: Boolean,
    onSelectStep: (StudioStep) -> Unit
) {
    val strings = appStrings()
    val steps = listOf(
        StudioStep.COMPOSE to strings.stepCompose,
        StudioStep.INTERVIEW to strings.stepInterview,
        StudioStep.CONTEXT_APPROVAL to strings.stepContext,
        StudioStep.GENERATING to strings.stepGenerate,
        StudioStep.RESULT to strings.stepResult
    )
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, PromptYarTheme.colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { idx, (step, label) ->
                val isCurrent = step == currentStep
                val canJump = when (step) {
                    StudioStep.COMPOSE -> true
                    StudioStep.INTERVIEW -> hasInterview
                    StudioStep.CONTEXT_APPROVAL -> true
                    StudioStep.GENERATING -> false
                    StudioStep.RESULT -> hasResult
                }
                Surface(
                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(enabled = canJump) { onSelectStep(step) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                canJump -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            }
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                canJump -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ComposeStepContent(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    projects: List<Project>,
    contextProfiles: List<ContextProfile>,
    activeProfileItemCount: Int,
    preferredProviderId: String,
    activeProfileItems: List<ContextItem>,
    onOpenContextManager: () -> Unit,
    onOpenProjectsManager: () -> Unit,
    onToast: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var showDomainSheet by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(state.advancedConstraints.isNotBlank()) }
    val selectedDomain = remember(state.domainId) { PromptyarRegistry.domainById(state.domainId) }
    val selectedSub = remember(selectedDomain, state.subcategoryId) {
        selectedDomain.subcategories.firstOrNull { it.id == state.subcategoryId }
            ?: selectedDomain.subcategories.first()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp
        val scroll = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.studioTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (isFa) "ایده خام را به دستور ساختاریافته تبدیل کنید" else "Transform raw ideas into destination-optimized prompts",
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }
                if (state.rawIdea.isNotBlank() || state.result != null) {
                    TextButton(
                        onClick = { vm.resetNewPrompt() },
                        modifier = Modifier.testTag("studio_reset_button")
                    ) {
                        Text(if (isFa) "جدید" else "New")
                    }
                }
            }

            if (state.error != null) {
                ErrorBanner(
                    message = state.error.message,
                    subtitle = strings.errorPreservedNote,
                    onRetry = { vm.startPrimaryAction(preferredProviderId, activeProfileItems) },
                    onDismiss = { vm.clearError() }
                )
            }

            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        RawIdeaCard(state, vm, selectedDomain.exampleIdeaEn, selectedDomain.exampleIdeaFa, onToast)
                        DomainAndToolCard(state, vm, selectedDomain.nameEn, selectedDomain.nameFa, selectedSub.nameEn, selectedSub.nameFa) {
                            showDomainSheet = true
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutputConfigCard(state, vm)
                        ProjectAndContextCard(state, vm, projects, contextProfiles, activeProfileItemCount, onOpenContextManager, onOpenProjectsManager)
                        AdvancedConstraintsCard(state, vm, showAdvanced) { showAdvanced = !showAdvanced }
                    }
                }
            } else {
                RawIdeaCard(state, vm, selectedDomain.exampleIdeaEn, selectedDomain.exampleIdeaFa, onToast)
                DomainAndToolCard(state, vm, selectedDomain.nameEn, selectedDomain.nameFa, selectedSub.nameEn, selectedSub.nameFa) {
                    showDomainSheet = true
                }
                OutputConfigCard(state, vm)
                ProjectAndContextCard(state, vm, projects, contextProfiles, activeProfileItemCount, onOpenContextManager, onOpenProjectsManager)
                AdvancedConstraintsCard(state, vm, showAdvanced) { showAdvanced = !showAdvanced }
            }

            Button(
                onClick = { vm.startPrimaryAction(preferredProviderId, activeProfileItems) },
                enabled = !state.isAnalyzing && !state.isGenerating,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("studio_primary_cta")
            ) {
                if (state.isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(if (isFa) "در حال تحلیل و طراحی سؤالات…" else "Analyzing & preparing questions…")
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.workflowMode == WorkflowMode.GUIDED) strings.startGuidedInterview else strings.generateDirectly,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDomainSheet) {
        DomainPickerBottomSheet(
            selectedDomainId = state.domainId,
            selectedSubcategoryId = state.subcategoryId,
            onSelect = { domainId, subId ->
                vm.setDomain(domainId)
                vm.setSubcategory(subId)
                vm.setAutoDetect(false)
                showDomainSheet = false
            },
            onDismiss = { showDomainSheet = false }
        )
    }
}

@Composable
private fun RawIdeaCard(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    exampleEn: String,
    exampleFa: String,
    onToast: (String) -> Unit
) {
    val strings = appStrings()
    StudioCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.rawIdeaLabel, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                VoiceInputButton(
                    isPersian = strings.isPersian,
                    onResult = { spoken ->
                        val updated = if (state.rawIdea.isBlank()) spoken else "${state.rawIdea.trimEnd()} $spoken"
                        vm.updateRawIdea(updated)
                    },
                    onStatusMessage = onToast,
                    testTag = "studio_voice_dictation_button"
                )
                TextButton(
                    onClick = { vm.updateRawIdea(if (strings.isPersian) exampleFa else exampleEn) },
                    modifier = Modifier.testTag("studio_use_example_button")
                ) {
                    Text(strings.tryExample)
                }
            }
        }
        OutlinedTextField(
            value = state.rawIdea,
            onValueChange = { vm.updateRawIdea(it) },
            placeholder = { Text(strings.rawIdeaHint) },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_raw_idea_input")
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = strings.workflowModeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = PromptYarTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkflowMode.entries.forEach { mode ->
                FilterChip(
                    selected = state.workflowMode == mode,
                    onClick = { vm.setWorkflowMode(mode) },
                    label = {
                        Text(
                            text = if (strings.isPersian) {
                                if (mode == WorkflowMode.GUIDED) "هدایت‌شده" else "سریع"
                            } else {
                                if (mode == WorkflowMode.GUIDED) "Guided" else "Fast"
                            },
                            maxLines = 1
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("workflow_mode_${mode.code.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DomainAndToolCard(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    domainNameEn: String,
    domainNameFa: String,
    subNameEn: String,
    subNameFa: String,
    onOpenPicker: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    StudioCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.autoDetectDomain, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (isFa) "هوش مصنوعی بهترین حوزه را هنگام تحلیل تشخیص می‌دهد" else "Let AI detect the best domain during analysis",
                    style = MaterialTheme.typography.bodySmall,
                    color = PromptYarTheme.colors.textSecondary
                )
            }
            Switch(
                checked = state.autoDetectDomain,
                onCheckedChange = { vm.setAutoDetect(it) },
                modifier = Modifier.testTag("auto_detect_domain_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            onClick = onOpenPicker,
            shape = RoundedCornerShape(12.dp),
            color = PromptYarTheme.colors.surfaceSubtle,
            border = BorderStroke(1.dp, PromptYarTheme.colors.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_domain_picker_button")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = domainIcon(state.domainId),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isFa) domainNameFa else domainNameEn,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isFa) subNameFa else subNameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Browse domains",
                    tint = PromptYarTheme.colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(strings.destinationToolLabel, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PromptyarRegistry.destinationTools.forEach { tool ->
                FilterChip(
                    selected = state.destinationToolId == tool.id,
                    onClick = { vm.setDestinationTool(tool.id) },
                    label = { Text(tool.name, maxLines = 1) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutputConfigCard(state: PromptStudioState, vm: PromptStudioViewModel) {
    val strings = appStrings()
    val isFa = strings.isPersian
    StudioCard {
        Text(strings.outputLanguageLabel, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutputLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = state.outputLanguage == lang,
                    onClick = { vm.setOutputLanguage(lang) },
                    label = { Text(if (isFa) lang.labelFa else lang.labelEn) }
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(strings.detailLevelLabel, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DetailLevel.entries.forEach { level ->
                FilterChip(
                    selected = state.detailLevel == level,
                    onClick = { vm.setDetailLevel(level) },
                    label = { Text(if (isFa) level.labelFa else level.labelEn) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectAndContextCard(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    projects: List<Project>,
    contextProfiles: List<ContextProfile>,
    activeProfileItemCount: Int,
    onOpenContextManager: () -> Unit,
    onOpenProjectsManager: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    StudioCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.projectOptional, style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onOpenProjectsManager) {
                Text(if (isFa) "مدیریت" else "Manage")
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.projectId.isBlank(),
                onClick = { vm.setProjectId("") },
                label = { Text(strings.noneSelected) }
            )
            projects.forEach { project ->
                FilterChip(
                    selected = state.projectId == project.id,
                    onClick = { vm.setProjectId(project.id) },
                    label = { Text(project.name, maxLines = 1) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = PromptYarTheme.colors.border)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.contextProfileOptional, style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onOpenContextManager) {
                Text(if (isFa) "مدیریت" else "Manage")
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.contextProfileId.isBlank(),
                onClick = { vm.setContextProfileId("") },
                label = { Text(strings.noneSelected) }
            )
            contextProfiles.forEach { profile ->
                FilterChip(
                    selected = state.contextProfileId == profile.id,
                    onClick = { vm.setContextProfileId(profile.id) },
                    label = { Text(profile.name, maxLines = 1) }
                )
            }
        }
        if (state.contextProfileId.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFa) {
                    "$activeProfileItemCount مورد فعال — تأیید صریح قبل از تولید الزامی است."
                } else {
                    "$activeProfileItemCount active items — explicit approval required before injection."
                },
                style = MaterialTheme.typography.bodySmall,
                color = PromptYarTheme.colors.mint
            )
        }
    }
}

@Composable
private fun AdvancedConstraintsCard(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val strings = appStrings()
    StudioCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = PromptYarTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.advancedConstraints, style = MaterialTheme.typography.titleSmall)
            }
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand"
            )
        }
        AnimatedVisibility(visible = expanded) {
            OutlinedTextField(
                value = state.advancedConstraints,
                onValueChange = { vm.setAdvancedConstraints(it) },
                placeholder = {
                    Text(
                        if (strings.isPersian) "مثلاً: لحن رسمی، حداکثر ۲۰۰ کلمه، خروجی JSON…"
                        else "e.g., Exclude clichés, strict JSON schema, 300-word limit, formal tone…"
                    )
                },
                minLines = 2,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun ContextApprovalStepContent(
    state: PromptStudioState,
    vm: PromptStudioViewModel,
    contextProfiles: List<ContextProfile>,
    activeProfileItems: List<ContextItem>,
    preferredProviderId: String,
    onOpenContextManager: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val selectedProfile = contextProfiles.firstOrNull { it.id == state.contextProfileId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PromptYarTheme.colors.mintContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = PromptYarTheme.colors.mint)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.contextApprovalTitle, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = strings.contextApprovalSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = PromptYarTheme.colors.textSecondary
                )
            }
        }

        if (state.error != null) {
            ErrorBanner(
                message = state.error.message,
                subtitle = strings.errorPreservedNote,
                onRetry = { vm.runGeneration(preferredProviderId, activeProfileItems) },
                onDismiss = { vm.clearError() }
            )
        }

        if (activeProfileItems.isEmpty()) {
            StudioCard {
                Text(strings.noContextItemsHint, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenContextManager,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(strings.contextTitle)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedProfile?.name ?: strings.contextTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = { vm.approveAllContextItems(activeProfileItems) },
                        modifier = Modifier.testTag("approve_all_context_button")
                    ) {
                        Text(strings.approveAll)
                    }
                    TextButton(
                        onClick = { vm.clearAllContextApprovals() },
                        modifier = Modifier.testTag("clear_all_context_button")
                    ) {
                        Text(strings.clearAll)
                    }
                }
            }

            activeProfileItems.forEach { item ->
                val isApproved = item.id in state.approvedContextItemIds
                val typeEnum = ContextItemType.fromCode(item.itemType)
                StudioCard(
                    onClick = { vm.toggleContextApproval(item.id) },
                    borderColor = if (isApproved) PromptYarTheme.colors.mint else PromptYarTheme.colors.border
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Switch(
                            checked = isApproved,
                            onCheckedChange = { vm.toggleContextApproval(item.id) },
                            modifier = Modifier.testTag("context_approval_switch_${item.id}")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                StatusPill(
                                    text = if (isApproved) strings.approvedBadge else strings.excludedBadge,
                                    containerColor = if (isApproved) PromptYarTheme.colors.mintContainer else PromptYarTheme.colors.surfaceSubtle,
                                    contentColor = if (isApproved) PromptYarTheme.colors.mint else PromptYarTheme.colors.textSecondary
                                )
                            }
                            Text(
                                text = if (isFa) typeEnum.labelFa else typeEnum.labelEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = PromptYarTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    vm.goToStep(
                        if (state.interviewAnalysis != null) StudioStep.INTERVIEW else StudioStep.COMPOSE
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.backLabel)
            }
            Button(
                onClick = { vm.runGeneration(preferredProviderId, activeProfileItems) },
                enabled = !state.isGenerating,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("generate_prompt_confirm_button")
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.generatePromptAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun GeneratingStepContent(state: PromptStudioState) {
    val strings = appStrings()
    val isFa = strings.isPersian
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        CircularProgressIndicator(modifier = Modifier.size(44.dp), strokeWidth = 3.5.dp)
        Text(strings.generatingTitle, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = strings.generatingSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = PromptYarTheme.colors.textSecondary
        )
        StatusPill(
            text = "${state.activeModelLabel} · ${state.streamChars} chars",
            containerColor = PromptYarTheme.colors.aiBlueContainer,
            contentColor = PromptYarTheme.colors.aiBlue
        )

        StudioCard(modifier = Modifier.fillMaxWidth()) {
            state.stages.forEachIndexed { idx, stage ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (stage.status) {
                        StageStatus.COMPLETED -> Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = "Done",
                            tint = PromptYarTheme.colors.mint,
                            modifier = Modifier.size(22.dp)
                        )
                        StageStatus.ACTIVE -> CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        else -> Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(PromptYarTheme.colors.border)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFa) stage.titleFa else stage.titleEn,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isFa) stage.executionTypeFa else stage.executionTypeEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = PromptYarTheme.colors.textSecondary
                        )
                    }
                }
                if (idx < state.stages.lastIndex) {
                    HorizontalDivider(color = PromptYarTheme.colors.border.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DomainPickerBottomSheet(
    selectedDomainId: String,
    selectedSubcategoryId: String,
    onSelect: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var query by remember { mutableStateOf("") }
    var expandedDomainId by remember { mutableStateOf(selectedDomainId) }

    val filteredDomains = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) PromptyarRegistry.domains
        else PromptyarRegistry.domains.filter { d ->
            d.nameEn.lowercase().contains(q) ||
                d.nameFa.contains(q) ||
                d.subcategories.any { it.nameEn.lowercase().contains(q) || it.nameFa.contains(q) }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(strings.domainLabel, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredDomains, key = { it.id }) { domain ->
                    val expanded = expandedDomainId == domain.id || query.isNotBlank()
                    StudioCard(contentPadding = 12) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDomainId = if (expanded) "" else domain.id },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = domainIcon(domain.id),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isFa) domain.nameFa else domain.nameEn, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (isFa) domain.descriptionFa else domain.descriptionEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PromptYarTheme.colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                domain.subcategories.forEach { sub ->
                                    val checked = domain.id == selectedDomainId && sub.id == selectedSubcategoryId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable { onSelect(domain.id, sub.id) },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = checked,
                                            onClick = { onSelect(domain.id, sub.id) }
                                        )
                                        Text(
                                            text = if (isFa) sub.nameFa else sub.nameEn,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
