package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.InterviewAnalysis
import com.example.domain.model.InterviewQuestion
import com.example.domain.model.InterviewWizardHelper
import com.example.domain.model.PromptyarRegistry
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.PromptStudioState
import com.example.ui.viewmodel.PromptStudioViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterviewWizardContent(
    state: PromptStudioState,
    vm: PromptStudioViewModel
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val layoutDirection = LocalLayoutDirection.current
    val dirSign = if (layoutDirection == LayoutDirection.Rtl) -1 else 1

    val analysis = state.interviewAnalysis
    val questions = analysis?.questions.orEmpty()
    val stepIndex = InterviewWizardHelper.clampStepIndex(state.interviewWizardStepIndex, questions.size)
    val isSummaryStep = stepIndex >= questions.size
    val totalSteps = questions.size + 1

    val answeredCount = questions.count { q ->
        InterviewWizardHelper.isQuestionAnswered(
            questionId = q.id,
            selectedChipsByQuestion = state.selectedChipsByQuestion,
            customTextByQuestion = state.customTextByQuestion
        )
    }

    val rawProgress = if (totalSteps <= 1) 1f else (stepIndex + 1).toFloat() / totalSteps.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 280),
        label = "wizard_progress"
    )

    BackHandler(enabled = stepIndex > 0) {
        vm.previousWizardStep()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable Wizard Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isSummaryStep) strings.wizardSummaryTitle else strings.interviewTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        StatusPill(
                            text = if (isFa) {
                                "${toPersianDigitsIfNeeded(stepIndex + 1, true)} / ${toPersianDigitsIfNeeded(totalSteps, true)}"
                            } else {
                                "${stepIndex + 1} / $totalSteps"
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = strings.interviewSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }

                // Detected Domain + Model Compact Banner
                if (analysis != null) {
                    val domain = PromptyarRegistry.domainById(analysis.detectedDomainId)
                    StudioCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = if (isFa) domain.nameFa else domain.nameEn,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            StatusPill(
                                text = analysis.modelUsed,
                                containerColor = PromptYarTheme.colors.aiBlueContainer,
                                contentColor = PromptYarTheme.colors.aiBlue
                            )
                            if (questions.isNotEmpty()) {
                                StatusPill(
                                    text = if (isFa) {
                                        "${toPersianDigitsIfNeeded(answeredCount, true)} از ${toPersianDigitsIfNeeded(questions.size, true)} پاسخ‌داده‌شده"
                                    } else {
                                        "$answeredCount of ${questions.size} answered"
                                    },
                                    containerColor = if (answeredCount == questions.size) {
                                        PromptYarTheme.colors.mintContainer
                                    } else {
                                        PromptYarTheme.colors.surfaceSubtle
                                    },
                                    contentColor = if (answeredCount == questions.size) {
                                        PromptYarTheme.colors.mint
                                    } else {
                                        PromptYarTheme.colors.textSecondary
                                    }
                                )
                            }
                        }
                        if (analysis.missingDetailsSummary.isNotBlank() && !isSummaryStep) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = analysis.missingDetailsSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Progress bar + interactive step dots
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        trackColor = PromptYarTheme.colors.surfaceSubtle
                    )
                    if (questions.isNotEmpty()) {
                        WizardStepDotsRow(
                            questions = questions,
                            currentIndex = stepIndex,
                            selectedChipsByQuestion = state.selectedChipsByQuestion,
                            customTextByQuestion = state.customTextByQuestion,
                            isPersian = isFa,
                            onSelectStep = { vm.goToWizardStep(it) }
                        )
                    }
                }

                // Main Animated Step Body
                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        val forward = targetState > initialState
                        val offsetFactor = if (forward) 1 else -1
                        (slideInHorizontally(tween(240)) { width -> offsetFactor * dirSign * (width / 4) } +
                            fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(200)) { width -> -offsetFactor * dirSign * (width / 4) } +
                                fadeOut(tween(160)))
                    },
                    label = "interview_wizard_step_content"
                ) { targetIdx ->
                    if (targetIdx < questions.size) {
                        val q = questions[targetIdx]
                        WizardQuestionCard(
                            question = q,
                            questionNumber = targetIdx + 1,
                            selectedChips = state.selectedChipsByQuestion[q.id].orEmpty(),
                            customText = state.customTextByQuestion[q.id].orEmpty(),
                            showRequiredHint = state.showRequiredHintForStep && targetIdx == stepIndex,
                            onToggleChip = { option -> vm.toggleInterviewChip(q.id, option) },
                            onCustomTextChange = { text -> vm.updateInterviewCustomText(q.id, text) },
                            onContinueAnyway = { vm.nextWizardStep(allowSkipRequired = true) }
                        )
                    } else {
                        WizardSummaryView(
                            state = state,
                            analysis = analysis,
                            questions = questions,
                            onEditQuestion = { idx -> vm.goToWizardStep(idx) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Pinned Bottom Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = PromptYarTheme.colors.border)
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isSummaryStep) {
                            val currentQuestion = questions[stepIndex]
                            val isLastQuestion = stepIndex == questions.lastIndex

                            OutlinedButton(
                                onClick = { vm.previousWizardStep() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_back_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.backLabel)
                            }

                            TextButton(
                                onClick = { vm.skipInterviewQuestion(currentQuestion.id) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_skip_button")
                            ) {
                                Text(
                                    text = strings.skipQuestion,
                                    color = PromptYarTheme.colors.textSecondary,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = { vm.nextWizardStep() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wizard_next_button")
                            ) {
                                Text(
                                    text = if (isLastQuestion) strings.wizardReviewSummary else strings.nextLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    if (isLastQuestion) Icons.Outlined.FactCheck else Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    if (questions.isNotEmpty()) {
                                        vm.goToWizardStep(0)
                                    } else {
                                        vm.previousWizardStep()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("wizard_edit_answers_button")
                            ) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (questions.isNotEmpty()) strings.wizardEditAnswers else strings.backLabel,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = { vm.proceedFromInterviewToContext() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("interview_continue_button")
                            ) {
                                Text(
                                    text = strings.wizardContinueToContext,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardStepDotsRow(
    questions: List<InterviewQuestion>,
    currentIndex: Int,
    selectedChipsByQuestion: Map<String, Set<String>>,
    customTextByQuestion: Map<String, String>,
    isPersian: Boolean,
    onSelectStep: (Int) -> Unit
) {
    val strings = appStrings()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        questions.forEachIndexed { idx, q ->
            val isActive = idx == currentIndex
            val isAnswered = InterviewWizardHelper.isQuestionAnswered(
                questionId = q.id,
                selectedChipsByQuestion = selectedChipsByQuestion,
                customTextByQuestion = customTextByQuestion
            )
            val label = if (isPersian) "سؤال ${toPersianDigitsIfNeeded(idx + 1, true)}" else "Question ${idx + 1}"

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Tab) { onSelectStep(idx) }
                    .semantics { contentDescription = label }
                    .testTag("wizard_dot_$idx")
            ) {
                val bg = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isAnswered -> PromptYarTheme.colors.mintContainer
                    else -> PromptYarTheme.colors.surfaceSubtle
                }
                val fg = when {
                    isActive -> MaterialTheme.colorScheme.onPrimary
                    isAnswered -> PromptYarTheme.colors.mint
                    else -> PromptYarTheme.colors.textSecondary
                }
                val borderColor = when {
                    isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    isAnswered -> PromptYarTheme.colors.mint.copy(alpha = 0.45f)
                    else -> PromptYarTheme.colors.border
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (isActive) 34.dp else 30.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(if (isActive) 2.dp else 1.dp, borderColor, CircleShape)
                ) {
                    if (isAnswered && !isActive) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = toPersianDigitsIfNeeded(idx + 1, isPersian),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }
        }

        // Summary Step Dot
        val summaryIdx = questions.size
        val isSummaryActive = currentIndex == summaryIdx
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Tab) { onSelectStep(summaryIdx) }
                .semantics { contentDescription = strings.wizardSummaryTitle }
                .testTag("wizard_dot_summary")
        ) {
            val bg = if (isSummaryActive) MaterialTheme.colorScheme.primary else PromptYarTheme.colors.surfaceSubtle
            val fg = if (isSummaryActive) MaterialTheme.colorScheme.onPrimary else PromptYarTheme.colors.textSecondary
            val borderColor = if (isSummaryActive) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                PromptYarTheme.colors.border
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (isSummaryActive) 34.dp else 30.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(if (isSummaryActive) 2.dp else 1.dp, borderColor, CircleShape)
            ) {
                Icon(
                    Icons.Outlined.FactCheck,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardQuestionCard(
    question: InterviewQuestion,
    questionNumber: Int,
    selectedChips: Set<String>,
    customText: String,
    showRequiredHint: Boolean,
    onToggleChip: (String) -> Unit,
    onCustomTextChange: (String) -> Unit,
    onContinueAnyway: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian

    StudioCard {
        // Badges row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(
                text = if (isFa) {
                    "سؤال ${toPersianDigitsIfNeeded(questionNumber, true)}"
                } else {
                    "Q$questionNumber"
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )
            if (question.required) {
                StatusPill(
                    text = strings.wizardRequiredBadge,
                    containerColor = PromptYarTheme.colors.amberContainer,
                    contentColor = PromptYarTheme.colors.amber
                )
            } else {
                StatusPill(
                    text = strings.wizardOptionalBadge,
                    containerColor = PromptYarTheme.colors.surfaceSubtle,
                    contentColor = PromptYarTheme.colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Question Headline
        Text(
            text = question.question,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (question.suggestedOptions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.wizardMultiSelectHint,
                style = MaterialTheme.typography.labelSmall,
                color = PromptYarTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                question.suggestedOptions.forEachIndexed { optIdx, option ->
                    val isSelected = option in selectedChips
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleChip(option) },
                        label = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (strings.isPersian || isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = PromptYarTheme.colors.border,
                            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("wizard_chip_${question.id}_$optIdx")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = customText,
            onValueChange = onCustomTextChange,
            label = { Text(strings.wizardCustomDetailLabel) },
            placeholder = { Text(question.placeholder) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wizard_custom_input_${question.id}")
        )

        // Soft non-blocking required hint
        AnimatedVisibility(
            visible = showRequiredHint,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = PromptYarTheme.colors.amberContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PromptYarTheme.colors.amber.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = PromptYarTheme.colors.amber,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.wizardRequiredHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = onContinueAnyway,
                            modifier = Modifier.testTag("wizard_continue_anyway_button")
                        ) {
                            Text(
                                text = strings.wizardContinueAnyway,
                                fontWeight = FontWeight.SemiBold,
                                color = PromptYarTheme.colors.amber
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardSummaryView(
    state: PromptStudioState,
    analysis: InterviewAnalysis?,
    questions: List<InterviewQuestion>,
    onEditQuestion: (Int) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val domain = PromptyarRegistry.domainById(state.domainId)
    val subcategory = domain.subcategories.firstOrNull { it.id == state.subcategoryId }
        ?: domain.subcategories.firstOrNull()
    val tool = PromptyarRegistry.toolById(state.destinationToolId)

    val answeredItems = questions.mapIndexedNotNull { idx, q ->
        val chips = state.selectedChipsByQuestion[q.id].orEmpty()
        val custom = state.customTextByQuestion[q.id].orEmpty().trim()
        if (chips.isNotEmpty() || custom.isNotEmpty()) {
            Triple(idx, q, chips to custom)
        } else null
    }
    val skippedItems = questions.mapIndexedNotNull { idx, q ->
        val answered = InterviewWizardHelper.isQuestionAnswered(
            questionId = q.id,
            selectedChipsByQuestion = state.selectedChipsByQuestion,
            customTextByQuestion = state.customTextByQuestion
        )
        if (!answered) idx to q else null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (questions.isEmpty()) {
            StudioCard(containerColor = PromptYarTheme.colors.mintContainer.copy(alpha = 0.6f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = PromptYarTheme.colors.mint,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.wizardNoQuestionsReady,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Raw Idea Card
        StudioCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = strings.wizardRawIdeaTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.rawIdea.trim(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Detected Scope Pills Card
        StudioCard {
            Text(
                text = strings.wizardDetectedTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = if (isFa) domain.nameFa else domain.nameEn,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                if (subcategory != null) {
                    StatusPill(
                        text = if (isFa) subcategory.nameFa else subcategory.nameEn,
                        containerColor = PromptYarTheme.colors.surfaceSubtle,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
                StatusPill(
                    text = tool.name,
                    containerColor = PromptYarTheme.colors.aiBlueContainer,
                    contentColor = PromptYarTheme.colors.aiBlue
                )
            }
        }

        // Confirmed Facts from Idea
        if (analysis != null && analysis.confirmedFacts.isNotEmpty()) {
            StudioCard {
                Text(
                    text = strings.wizardConfirmedFactsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    analysis.confirmedFacts.forEach { fact ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = PromptYarTheme.colors.mint,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = fact,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Clarified Requirements
        if (answeredItems.isNotEmpty()) {
            StudioCard {
                Text(
                    text = strings.wizardClarifiedTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                answeredItems.forEachIndexed { listIdx, (qIdx, q, answerPair) ->
                    val (chips, custom) = answerPair
                    if (listIdx > 0) {
                        HorizontalDivider(
                            color = PromptYarTheme.colors.border,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${toPersianDigitsIfNeeded(qIdx + 1, isFa)}. ${q.question}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (chips.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chips.forEach { chip ->
                                        StatusPill(
                                            text = chip,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            if (custom.isNotEmpty()) {
                                Text(
                                    text = custom,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onEditQuestion(qIdx) },
                            modifier = Modifier.testTag("wizard_edit_question_${q.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = strings.editAction,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Skipped Questions
        if (skippedItems.isNotEmpty()) {
            StudioCard(containerColor = PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.65f)) {
                Text(
                    text = strings.wizardSkippedTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.wizardAssumptionsNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = PromptYarTheme.colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                skippedItems.forEach { (qIdx, q) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditQuestion(qIdx) }
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                            .testTag("wizard_answer_skipped_${q.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${toPersianDigitsIfNeeded(qIdx + 1, isFa)}. ${q.question}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.editAction,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private fun toPersianDigitsIfNeeded(number: Int, isPersian: Boolean): String {
    val raw = number.toString()
    if (!isPersian) return raw
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(persianDigits[ch - '0']) else append(ch)
        }
    }
}
