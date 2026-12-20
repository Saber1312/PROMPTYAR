package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiCallResult
import com.example.data.ai.AiGatewayRouter
import com.example.data.ai.PlaygroundParameters
import com.example.data.ai.PlaygroundPresets
import com.example.data.ai.PlaygroundRunSnapshot
import com.example.data.ai.PromptAnalysisRequest
import com.example.data.ai.PromptGenerationRequest
import com.example.data.ai.PromptTestRequest
import com.example.data.repository.PromptyarRepository
import com.example.domain.model.ContextItem
import com.example.domain.model.CustomizedTemplateDraft
import com.example.domain.model.DetailLevel
import com.example.domain.model.GeneratedPromptResult
import com.example.domain.model.InterviewAnalysis
import com.example.domain.model.InterviewWizardHelper
import com.example.domain.model.OutputLanguage
import com.example.domain.model.PromptQualityReview
import com.example.domain.model.PromptRecord
import com.example.domain.model.PromptVersion
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.StageStatus
import com.example.domain.model.StarterTemplate
import com.example.domain.model.StudioError
import com.example.domain.model.StudioErrorKind
import com.example.domain.model.StudioStep
import com.example.domain.model.UsageAction
import com.example.domain.model.UsageStatus
import com.example.domain.model.UserTemplate
import com.example.domain.model.WorkflowMode
import com.example.domain.model.WorkflowStageItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PromptStudioState(
    val step: StudioStep = StudioStep.COMPOSE,
    val rawIdea: String = "",
    val autoDetectDomain: Boolean = true,
    val domainId: String = "software",
    val subcategoryId: String = "dev_arch",
    val destinationToolId: String = "gemini",
    val outputLanguage: OutputLanguage = OutputLanguage.FA,
    val detailLevel: DetailLevel = DetailLevel.PROFESSIONAL,
    val workflowMode: WorkflowMode = WorkflowMode.GUIDED,
    val projectId: String = "",
    val contextProfileId: String = "",
    val advancedConstraints: String = "",
    val isAnalyzing: Boolean = false,
    val isGenerating: Boolean = false,
    val isSaving: Boolean = false,
    val interviewAnalysis: InterviewAnalysis? = null,
    val interviewAnswers: Map<String, String> = emptyMap(),
    val interviewWizardStepIndex: Int = 0,
    val selectedChipsByQuestion: Map<String, Set<String>> = emptyMap(),
    val customTextByQuestion: Map<String, String> = emptyMap(),
    val showRequiredHintForStep: Boolean = false,
    val approvedContextItemIds: Set<String> = emptySet(),
    val stages: List<WorkflowStageItem> = emptyList(),
    val streamChars: Int = 0,
    val activeModelLabel: String = "",
    val result: GeneratedPromptResult? = null,
    val savedPromptId: String? = null,
    val activeVersionNumber: Long = 1L,
    val versions: List<PromptVersion> = emptyList(),
    val error: StudioError? = null,
    val snackbarMessage: String? = null,
    val isTestingPrompt: Boolean = false,
    val testSampleInput: String = "",
    val testOutputText: String = "",
    val testModelUsed: String = "",
    val testLatencyMs: Long = 0L,
    val testError: String? = null,
    val playgroundParams: PlaygroundParameters = PlaygroundParameters(),
    val playgroundHistory: List<PlaygroundRunSnapshot> = emptyList()
)

class PromptStudioViewModel(
    private val repository: PromptyarRepository,
    val aiRouter: AiGatewayRouter = AiGatewayRouter()
) : ViewModel() {

    private val _state = MutableStateFlow(PromptStudioState())
    val state: StateFlow<PromptStudioState> = _state.asStateFlow()

    private var versionsJob: Job? = null
    var preferredPersian: Boolean = true

    private fun tr(fa: String, en: String): String =
        if (preferredPersian) fa else en

    fun applyDefaults(outputLanguage: OutputLanguage, workflowMode: WorkflowMode, autoDetect: Boolean) {
        _state.update {
            if (it.rawIdea.isBlank() && it.result == null) {
                it.copy(
                    outputLanguage = outputLanguage,
                    workflowMode = workflowMode,
                    autoDetectDomain = autoDetect
                )
            } else {
                it
            }
        }
    }

    fun updateRawIdea(value: String) = _state.update { it.copy(rawIdea = value, error = null) }
    fun setAutoDetect(enabled: Boolean) = _state.update { it.copy(autoDetectDomain = enabled) }
    fun setDomain(domainId: String) {
        val domain = PromptyarRegistry.domainById(domainId)
        _state.update {
            it.copy(
                domainId = domain.id,
                subcategoryId = domain.subcategories.first().id,
                destinationToolId = domain.recommendedTools.firstOrNull() ?: it.destinationToolId
            )
        }
    }

    fun setSubcategory(subcategoryId: String) = _state.update { it.copy(subcategoryId = subcategoryId) }
    fun setDestinationTool(toolId: String) = _state.update { it.copy(destinationToolId = toolId) }
    fun setOutputLanguage(lang: OutputLanguage) = _state.update { it.copy(outputLanguage = lang) }
    fun setDetailLevel(level: DetailLevel) = _state.update { it.copy(detailLevel = level) }
    fun setWorkflowMode(mode: WorkflowMode) = _state.update { it.copy(workflowMode = mode) }
    fun setProjectId(projectId: String) = _state.update { it.copy(projectId = projectId) }

    fun setContextProfileId(profileId: String) {
        // Explicit consent rule: changing profile ALWAYS clears previous approvals!
        _state.update { it.copy(contextProfileId = profileId, approvedContextItemIds = emptySet()) }
    }

    fun setAdvancedConstraints(value: String) = _state.update { it.copy(advancedConstraints = value) }

    fun updateInterviewAnswer(questionId: String, value: String) {
        _state.update {
            val nextCustom = it.customTextByQuestion + (questionId to value)
            val questions = it.interviewAnalysis?.questions.orEmpty()
            val compiled = if (questions.isNotEmpty()) {
                InterviewWizardHelper.compileAllAnswers(questions, it.selectedChipsByQuestion, nextCustom)
            } else {
                it.interviewAnswers + (questionId to value)
            }
            it.copy(
                customTextByQuestion = nextCustom,
                interviewAnswers = compiled,
                showRequiredHintForStep = if (value.isNotBlank()) false else it.showRequiredHintForStep
            )
        }
    }

    fun toggleInterviewChip(questionId: String, option: String) {
        _state.update { current ->
            val currentSet = current.selectedChipsByQuestion[questionId].orEmpty()
            val nextSet = if (option in currentSet) currentSet - option else currentSet + option
            val nextChipsMap = if (nextSet.isEmpty()) {
                current.selectedChipsByQuestion - questionId
            } else {
                current.selectedChipsByQuestion + (questionId to nextSet)
            }
            val questions = current.interviewAnalysis?.questions.orEmpty()
            val compiled = InterviewWizardHelper.compileAllAnswers(
                questions = questions,
                selectedChipsByQuestion = nextChipsMap,
                customTextByQuestion = current.customTextByQuestion
            )
            current.copy(
                selectedChipsByQuestion = nextChipsMap,
                interviewAnswers = compiled,
                showRequiredHintForStep = if (nextSet.isNotEmpty()) false else current.showRequiredHintForStep
            )
        }
    }

    fun updateInterviewCustomText(questionId: String, text: String) {
        _state.update { current ->
            val nextCustomMap = if (text.isEmpty()) {
                current.customTextByQuestion - questionId
            } else {
                current.customTextByQuestion + (questionId to text)
            }
            val questions = current.interviewAnalysis?.questions.orEmpty()
            val compiled = InterviewWizardHelper.compileAllAnswers(
                questions = questions,
                selectedChipsByQuestion = current.selectedChipsByQuestion,
                customTextByQuestion = nextCustomMap
            )
            current.copy(
                customTextByQuestion = nextCustomMap,
                interviewAnswers = compiled,
                showRequiredHintForStep = if (text.isNotBlank()) false else current.showRequiredHintForStep
            )
        }
    }

    fun goToWizardStep(index: Int) {
        _state.update { current ->
            val count = current.interviewAnalysis?.questions?.size ?: 0
            current.copy(
                interviewWizardStepIndex = InterviewWizardHelper.clampStepIndex(index, count),
                showRequiredHintForStep = false
            )
        }
    }

    fun previousWizardStep() {
        _state.update { current ->
            if (current.interviewWizardStepIndex <= 0) {
                current.copy(step = StudioStep.COMPOSE, showRequiredHintForStep = false, error = null)
            } else {
                current.copy(
                    interviewWizardStepIndex = current.interviewWizardStepIndex - 1,
                    showRequiredHintForStep = false
                )
            }
        }
    }

    fun nextWizardStep(allowSkipRequired: Boolean = false) {
        _state.update { current ->
            val questions = current.interviewAnalysis?.questions.orEmpty()
            val idx = current.interviewWizardStepIndex
            if (idx >= questions.size) {
                return@update current.copy(showRequiredHintForStep = false)
            }
            val question = questions[idx]
            val isAnswered = InterviewWizardHelper.isQuestionAnswered(
                questionId = question.id,
                selectedChipsByQuestion = current.selectedChipsByQuestion,
                customTextByQuestion = current.customTextByQuestion
            )
            if (question.required && !isAnswered && !allowSkipRequired) {
                current.copy(showRequiredHintForStep = true)
            } else {
                current.copy(
                    interviewWizardStepIndex = InterviewWizardHelper.clampStepIndex(idx + 1, questions.size),
                    showRequiredHintForStep = false
                )
            }
        }
    }

    fun skipInterviewQuestion(questionId: String) {
        _state.update { current ->
            val questions = current.interviewAnalysis?.questions.orEmpty()
            val nextChipsMap = current.selectedChipsByQuestion - questionId
            val nextCustomMap = current.customTextByQuestion - questionId
            val compiled = InterviewWizardHelper.compileAllAnswers(
                questions = questions,
                selectedChipsByQuestion = nextChipsMap,
                customTextByQuestion = nextCustomMap
            )
            val nextIdx = InterviewWizardHelper.clampStepIndex(
                current.interviewWizardStepIndex + 1,
                questions.size
            )
            current.copy(
                selectedChipsByQuestion = nextChipsMap,
                customTextByQuestion = nextCustomMap,
                interviewAnswers = compiled,
                interviewWizardStepIndex = nextIdx,
                showRequiredHintForStep = false
            )
        }
    }

    fun proceedFromInterviewToContext() {
        _state.update { current ->
            val questions = current.interviewAnalysis?.questions.orEmpty()
            val compiled = InterviewWizardHelper.compileAllAnswers(
                questions = questions,
                selectedChipsByQuestion = current.selectedChipsByQuestion,
                customTextByQuestion = current.customTextByQuestion
            )
            current.copy(
                interviewAnswers = compiled,
                showRequiredHintForStep = false,
                step = StudioStep.CONTEXT_APPROVAL,
                error = null
            )
        }
    }

    fun toggleContextApproval(itemId: String) {
        _state.update {
            val next = if (itemId in it.approvedContextItemIds) {
                it.approvedContextItemIds - itemId
            } else {
                it.approvedContextItemIds + itemId
            }
            it.copy(approvedContextItemIds = next)
        }
    }

    fun approveAllContextItems(items: List<ContextItem>) {
        _state.update { it.copy(approvedContextItemIds = items.map { item -> item.id }.toSet()) }
    }

    fun clearAllContextApprovals() {
        _state.update { it.copy(approvedContextItemIds = emptySet()) }
    }

    fun goToStep(step: StudioStep) = _state.update { current ->
        val nextWizardIdx = if (step == StudioStep.INTERVIEW &&
            current.step.ordinal >= StudioStep.CONTEXT_APPROVAL.ordinal
        ) {
            current.interviewAnalysis?.questions?.size ?: 0
        } else {
            current.interviewWizardStepIndex
        }
        current.copy(
            step = step,
            interviewWizardStepIndex = nextWizardIdx,
            showRequiredHintForStep = false,
            error = null
        )
    }
    fun clearError() = _state.update { it.copy(error = null) }
    fun clearSnackbar() = _state.update { it.copy(snackbarMessage = null) }
    fun updateTestSampleInput(value: String) = _state.update { it.copy(testSampleInput = value) }
    fun clearTestOutput() = _state.update {
        it.copy(testOutputText = "", testModelUsed = "", testLatencyMs = 0L, testError = null)
    }
    fun clearTestError() = _state.update { it.copy(testError = null) }

    fun updatePlaygroundParams(transform: (PlaygroundParameters) -> PlaygroundParameters) {
        _state.update { current ->
            current.copy(playgroundParams = transform(current.playgroundParams).normalized())
        }
    }

    fun applyPlaygroundPreset(presetId: String) {
        _state.update { current ->
            current.copy(
                playgroundParams = PlaygroundPresets.applyPreset(presetId, current.playgroundParams)
            )
        }
    }

    fun resetPlaygroundParams() {
        _state.update { it.copy(playgroundParams = PlaygroundParameters()) }
    }

    fun clearPlaygroundHistory() {
        _state.update { it.copy(playgroundHistory = emptyList()) }
    }

    fun restorePlaygroundRun(snapshot: PlaygroundRunSnapshot) {
        _state.update {
            it.copy(
                testOutputText = snapshot.outputText,
                testModelUsed = snapshot.modelUsed,
                testLatencyMs = snapshot.latencyMs,
                testSampleInput = snapshot.sampleInput,
                playgroundParams = snapshot.parameters.normalized(),
                testError = null
            )
        }
    }

    fun runPromptTest(
        preferredProviderId: String,
        promptText: String,
        outputLanguage: OutputLanguage
    ) {
        val current = _state.value
        val activeParams = current.playgroundParams.normalized()
        val adapter = aiRouter.resolveAdapter(preferredProviderId)
        _state.update {
            it.copy(
                isTestingPrompt = true,
                testOutputText = "",
                testModelUsed = activeParams.modelId,
                testLatencyMs = 0L,
                testError = null
            )
        }
        viewModelScope.launch {
            val response = adapter.testPrompt(
                request = PromptTestRequest(
                    promptText = promptText,
                    sampleInput = current.testSampleInput,
                    destinationToolId = current.destinationToolId,
                    outputLanguage = outputLanguage,
                    parameters = activeParams
                ),
                onStreamDelta = { accumulated, modelId ->
                    _state.update {
                        it.copy(
                            testOutputText = accumulated,
                            testModelUsed = modelId
                        )
                    }
                }
            )
            when (response) {
                is AiCallResult.Success -> {
                    val snapshot = PlaygroundRunSnapshot(
                        id = "run_${System.currentTimeMillis()}",
                        outputText = response.value.outputText,
                        modelUsed = response.value.modelUsed,
                        latencyMs = response.value.latencyMs,
                        parameters = response.value.parametersUsed,
                        outputLanguage = outputLanguage,
                        sampleInput = current.testSampleInput,
                        timestampMs = System.currentTimeMillis()
                    )
                    _state.update { stateNow ->
                        stateNow.copy(
                            isTestingPrompt = false,
                            testOutputText = response.value.outputText,
                            testModelUsed = response.value.modelUsed,
                            testLatencyMs = response.value.latencyMs,
                            testError = null,
                            playgroundHistory = (listOf(snapshot) + stateNow.playgroundHistory).take(5)
                        )
                    }
                }
                is AiCallResult.Failure -> {
                    _state.update {
                        it.copy(
                            isTestingPrompt = false,
                            testError = response.error.message
                        )
                    }
                }
            }
        }
    }

    fun seedIdeaAndDomain(idea: String, domainId: String? = null) {
        val targetDomain = domainId?.let { PromptyarRegistry.domainById(it) }
        _state.update { current ->
            current.copy(
                step = StudioStep.COMPOSE,
                rawIdea = idea.ifBlank { current.rawIdea },
                domainId = targetDomain?.id ?: current.domainId,
                subcategoryId = targetDomain?.subcategories?.first()?.id ?: current.subcategoryId,
                destinationToolId = targetDomain?.recommendedTools?.firstOrNull() ?: current.destinationToolId,
                error = null
            )
        }
    }

    fun applyStarterTemplate(template: StarterTemplate, isPersian: Boolean) {
        _state.update {
            it.copy(
                step = StudioStep.COMPOSE,
                rawIdea = if (isPersian) template.templateTextFa else template.templateTextEn,
                domainId = template.domainId,
                subcategoryId = template.subcategoryId,
                destinationToolId = template.destinationToolId,
                detailLevel = template.detailLevel,
                outputLanguage = template.outputLanguage,
                autoDetectDomain = false,
                interviewAnalysis = null,
                interviewAnswers = emptyMap(),
                interviewWizardStepIndex = 0,
                selectedChipsByQuestion = emptyMap(),
                customTextByQuestion = emptyMap(),
                showRequiredHintForStep = false,
                result = null,
                savedPromptId = null,
                error = null
            )
        }
    }

    fun applyUserTemplate(template: UserTemplate) {
        _state.update {
            it.copy(
                step = StudioStep.COMPOSE,
                rawIdea = template.templateText,
                domainId = template.domainId,
                subcategoryId = template.subcategoryId,
                destinationToolId = template.destinationToolId,
                detailLevel = DetailLevel.fromCode(template.detailLevel),
                outputLanguage = OutputLanguage.fromCode(template.outputLanguage),
                autoDetectDomain = false,
                interviewAnalysis = null,
                interviewAnswers = emptyMap(),
                interviewWizardStepIndex = 0,
                selectedChipsByQuestion = emptyMap(),
                customTextByQuestion = emptyMap(),
                showRequiredHintForStep = false,
                result = null,
                savedPromptId = null,
                error = null
            )
        }
    }

    fun applyCustomizedTemplate(draft: CustomizedTemplateDraft) {
        _state.update {
            it.copy(
                step = StudioStep.COMPOSE,
                rawIdea = draft.customizedText,
                domainId = draft.domainId,
                subcategoryId = draft.subcategoryId,
                destinationToolId = draft.destinationToolId,
                detailLevel = draft.detailLevel,
                outputLanguage = draft.outputLanguage,
                autoDetectDomain = false,
                interviewAnalysis = null,
                interviewAnswers = emptyMap(),
                interviewWizardStepIndex = 0,
                selectedChipsByQuestion = emptyMap(),
                customTextByQuestion = emptyMap(),
                showRequiredHintForStep = false,
                result = null,
                savedPromptId = null,
                error = null
            )
        }
    }

    fun resetNewPrompt() {
        versionsJob?.cancel()
        _state.update { current ->
            PromptStudioState(
                outputLanguage = current.outputLanguage,
                workflowMode = current.workflowMode,
                autoDetectDomain = current.autoDetectDomain,
                domainId = current.domainId,
                subcategoryId = current.subcategoryId,
                destinationToolId = current.destinationToolId
            )
        }
    }

    fun openSavedPrompt(record: PromptRecord) {
        versionsJob?.cancel()
        _state.update {
            it.copy(
                step = StudioStep.RESULT,
                rawIdea = record.rawIdea,
                domainId = record.domainId,
                subcategoryId = record.subcategoryId,
                destinationToolId = record.destinationToolId,
                detailLevel = DetailLevel.fromCode(record.detailLevel),
                outputLanguage = OutputLanguage.fromCode(record.outputLanguage),
                projectId = record.projectId,
                contextProfileId = record.contextProfileId,
                savedPromptId = record.id,
                activeVersionNumber = record.activeVersionNumber,
                versions = emptyList(),
                error = null,
                isTestingPrompt = false,
                testSampleInput = "",
                testOutputText = "",
                testModelUsed = "",
                testLatencyMs = 0L,
                testError = null,
                playgroundHistory = emptyList()
            )
        }
        versionsJob = viewModelScope.launch {
            repository.observePromptVersions(record.id)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _state.update {
                        it.copy(error = StudioError(StudioErrorKind.Generic, firestoreError?.message ?: "Failed to load versions."))
                    }
                }
                .collect { versionList ->
                    val latest = versionList.firstOrNull { v -> v.versionNumber == record.activeVersionNumber }
                        ?: versionList.firstOrNull()
                    _state.update { current ->
                        current.copy(
                            activeVersionNumber = latest?.versionNumber ?: current.activeVersionNumber,
                            versions = versionList,
                            result = latest?.let { v ->
                                GeneratedPromptResult(
                                    title = record.title,
                                    summary = record.lastSummary,
                                    promptEnglish = v.promptEnglish,
                                    promptPersian = v.promptPersian,
                                    assumptions = v.assumptions,
                                    warnings = v.warnings,
                                    qualityReview = PromptQualityReview(
                                        overallScore = v.qualityScore.toInt(),
                                        dimensionScores = v.dimensionScores,
                                        suggestions = v.suggestions
                                    ),
                                    approvedContextIds = v.approvedContextIds,
                                    approvedContextLabels = v.approvedContextLabels,
                                    providerId = v.providerId,
                                    modelId = v.modelId,
                                    workflowMode = WorkflowMode.fromCode(v.workflowMode),
                                    stagesExecuted = v.stagesExecuted
                                )
                            } ?: current.result
                        )
                    }
                }
        }
    }

    fun startPrimaryAction(preferredProviderId: String, activeProfileItems: List<ContextItem>) {
        val current = _state.value
        if (current.rawIdea.trim().length < 5) {
            _state.update {
                it.copy(
                    error = StudioError(
                        StudioErrorKind.EmptyIdea,
                        tr(
                            "لطفاً قبل از ادامه، ایده خود را (حداقل ۵ کاراکتر) توضیح دهید.",
                            "Please describe your idea (at least 5 characters) before continuing."
                        )
                    )
                )
            }
            return
        }

        if (current.workflowMode == WorkflowMode.FAST) {
            if (current.contextProfileId.isNotBlank() && activeProfileItems.isNotEmpty() && current.step == StudioStep.COMPOSE) {
                _state.update { it.copy(step = StudioStep.CONTEXT_APPROVAL, error = null) }
            } else {
                runGeneration(preferredProviderId, activeProfileItems)
            }
        } else {
            runInterviewAnalysis(preferredProviderId)
        }
    }

    fun runInterviewAnalysis(preferredProviderId: String) {
        val current = _state.value
        val adapter = aiRouter.resolveAdapter(preferredProviderId)
        _state.update { it.copy(isAnalyzing = true, error = null) }

        viewModelScope.launch {
            val response = adapter.analyzeAndInterview(
                PromptAnalysisRequest(
                    rawIdea = current.rawIdea,
                    autoDetectDomain = current.autoDetectDomain,
                    domainId = current.domainId,
                    subcategoryId = current.subcategoryId,
                    destinationToolId = current.destinationToolId,
                    outputLanguage = current.outputLanguage,
                    detailLevel = current.detailLevel,
                    advancedConstraints = current.advancedConstraints
                )
            )
            when (response) {
                is AiCallResult.Success -> {
                    val analysis = response.value
                    _state.update {
                        it.copy(
                            isAnalyzing = false,
                            interviewAnalysis = analysis,
                            interviewAnswers = emptyMap(),
                            interviewWizardStepIndex = 0,
                            selectedChipsByQuestion = emptyMap(),
                            customTextByQuestion = emptyMap(),
                            showRequiredHintForStep = false,
                            domainId = if (it.autoDetectDomain) analysis.detectedDomainId else it.domainId,
                            subcategoryId = if (it.autoDetectDomain) analysis.detectedSubcategoryId else it.subcategoryId,
                            step = StudioStep.INTERVIEW,
                            error = null
                        )
                    }
                    repository.logUsageEvent(
                        action = UsageAction.INTERVIEW,
                        domainId = analysis.detectedDomainId,
                        destinationToolId = current.destinationToolId,
                        providerId = analysis.providerId,
                        modelId = analysis.modelUsed,
                        status = UsageStatus.SUCCESS
                    )
                }
                is AiCallResult.Failure -> {
                    _state.update { it.copy(isAnalyzing = false, error = response.error) }
                    repository.logUsageEvent(
                        action = UsageAction.INTERVIEW,
                        domainId = current.domainId,
                        destinationToolId = current.destinationToolId,
                        providerId = adapter.providerId,
                        modelId = "failed",
                        status = UsageStatus.ERROR
                    )
                }
            }
        }
    }

    fun runGeneration(
        preferredProviderId: String,
        allProfileItems: List<ContextItem>,
        regenerateHint: String = ""
    ) {
        val current = _state.value
        val approvedItems = allProfileItems.filter {
            !it.archived && it.profileId == current.contextProfileId && it.id in current.approvedContextItemIds
        }
        val adapter = aiRouter.resolveAdapter(preferredProviderId)

        val initialStages = listOf(
            WorkflowStageItem("orchestrator", "AI Orchestrator", "هماهنگ‌کننده", "Gemini Call 2", "فراخوانی ۲", StageStatus.ACTIVE),
            WorkflowStageItem(
                "context_agent",
                "Context Consent Gate",
                "دروازه رضایت زمینه",
                "Local deterministic filter (${approvedItems.size} approved)",
                "فیلتر محلی (${approvedItems.size} مورد تأییدشده)",
                if (approvedItems.isNotEmpty()) StageStatus.COMPLETED else StageStatus.SKIPPED
            ),
            WorkflowStageItem("domain_expert", "Domain & Tool Specialists", "متخصص حوزه و ابزار", "Structured synthesis", "سنتز ساختاری", StageStatus.PENDING),
            WorkflowStageItem("prompt_engineer", "Prompt Engineer", "مهندس پرامپت", "Streaming JSON", "جریانی JSON", StageStatus.PENDING),
            WorkflowStageItem("quality_reviewer", "Quality Reviewer", "بازبین کیفیت", "8-dimension heuristic score", "امتیاز ۸ بُعدی", StageStatus.PENDING)
        )

        _state.update {
            it.copy(
                step = StudioStep.GENERATING,
                isGenerating = true,
                stages = initialStages,
                streamChars = 0,
                activeModelLabel = "gemini-4-hydrogen (LOW)",
                error = null
            )
        }

        viewModelScope.launch {
            val response = adapter.generatePrompt(
                request = PromptGenerationRequest(
                    rawIdea = current.rawIdea,
                    domainId = current.domainId,
                    subcategoryId = current.subcategoryId,
                    destinationToolId = current.destinationToolId,
                    outputLanguage = current.outputLanguage,
                    detailLevel = current.detailLevel,
                    workflowMode = current.workflowMode,
                    advancedConstraints = current.advancedConstraints,
                    interviewAnswers = current.interviewAnswers,
                    approvedContextItems = approvedItems,
                    regenerateHint = regenerateHint
                ),
                onStreamProgress = { chars, modelId ->
                    _state.update { s ->
                        val updatedStages = s.stages.map { stage ->
                            when (stage.agentId) {
                                "orchestrator" -> stage.copy(status = StageStatus.COMPLETED)
                                "domain_expert" -> stage.copy(status = if (chars > 120) StageStatus.COMPLETED else StageStatus.ACTIVE)
                                "prompt_engineer" -> stage.copy(status = if (chars > 120) StageStatus.ACTIVE else StageStatus.PENDING)
                                "quality_reviewer" -> stage.copy(status = if (chars > 900) StageStatus.ACTIVE else StageStatus.PENDING)
                                else -> stage
                            }
                        }
                        s.copy(streamChars = chars, activeModelLabel = modelId, stages = updatedStages)
                    }
                }
            )

            when (response) {
                is AiCallResult.Success -> {
                    val generated = response.value
                    _state.update {
                        it.copy(
                            isGenerating = false,
                            result = generated,
                            stages = it.stages.map { st ->
                                if (st.status == StageStatus.SKIPPED) st else st.copy(status = StageStatus.COMPLETED)
                            },
                            step = StudioStep.RESULT,
                            error = null
                        )
                    }
                    // Auto-save to cloud workspace so versions and history persist reliably
                    persistGeneratedResult(
                        result = generated,
                        action = if (regenerateHint.isNotBlank() || current.savedPromptId != null) {
                            UsageAction.REGENERATE
                        } else {
                            UsageAction.GENERATE
                        }
                    )
                }
                is AiCallResult.Failure -> {
                    _state.update {
                        it.copy(
                            isGenerating = false,
                            step = if (current.result != null) StudioStep.RESULT else StudioStep.CONTEXT_APPROVAL,
                            error = response.error
                        )
                    }
                    repository.logUsageEvent(
                        action = UsageAction.GENERATE,
                        domainId = current.domainId,
                        destinationToolId = current.destinationToolId,
                        providerId = adapter.providerId,
                        modelId = "failed",
                        status = UsageStatus.ERROR
                    )
                }
            }
        }
    }

    private suspend fun persistGeneratedResult(result: GeneratedPromptResult, action: UsageAction) {
        val current = _state.value
        _state.update { it.copy(isSaving = true) }
        repository.saveGeneratedPrompt(
            existingPromptId = current.savedPromptId,
            existingVersionNumber = current.activeVersionNumber,
            rawIdea = current.rawIdea,
            domainId = current.domainId,
            subcategoryId = current.subcategoryId,
            destinationToolId = current.destinationToolId,
            detailLevel = current.detailLevel,
            outputLanguage = current.outputLanguage,
            projectId = current.projectId,
            contextProfileId = current.contextProfileId,
            result = result
        ).onSuccess { (promptId, newVersion) ->
            _state.update {
                it.copy(
                    isSaving = false,
                    savedPromptId = promptId,
                    activeVersionNumber = newVersion,
                    snackbarMessage = tr(
                        "نسخه v$newVersion در فضای ابری ذخیره شد",
                        "Saved v$newVersion to your workspace"
                    )
                )
            }
            observeVersionsForPrompt(promptId)
            repository.logUsageEvent(
                action = action,
                domainId = current.domainId,
                destinationToolId = current.destinationToolId,
                providerId = result.providerId,
                modelId = result.modelId,
                status = UsageStatus.SUCCESS,
                promptId = promptId,
                qualityScore = result.qualityReview.overallScore
            )
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSaving = false,
                    error = StudioError(
                        StudioErrorKind.Generic,
                        err.localizedMessage ?: tr(
                            "پرامپت تولید شد اما ذخیره ابری ناموفق بود. دوباره تلاش کنید.",
                            "Generated successfully, but failed to save to cloud."
                        )
                    )
                )
            }
        }
    }

    fun retrySaveCurrentResult() {
        val current = _state.value
        val result = current.result ?: return
        viewModelScope.launch {
            persistGeneratedResult(
                result = result,
                action = if (current.savedPromptId != null) UsageAction.REGENERATE else UsageAction.GENERATE
            )
        }
    }

    private fun observeVersionsForPrompt(promptId: String) {
        versionsJob?.cancel()
        versionsJob = viewModelScope.launch {
            repository.observePromptVersions(promptId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _state.update {
                        it.copy(
                            error = StudioError(
                                StudioErrorKind.Generic,
                                firestoreError?.message ?: tr(
                                    "خطا در همگام‌سازی تاریخچه نسخه‌ها.",
                                    "Failed to sync prompt versions."
                                )
                            )
                        )
                    }
                }
                .collect { list ->
                    _state.update { current ->
                        val newest = list.firstOrNull()?.versionNumber
                        current.copy(
                            versions = list,
                            activeVersionNumber = if (newest != null && newest > current.activeVersionNumber) {
                                newest
                            } else {
                                current.activeVersionNumber
                            }
                        )
                    }
                }
        }
    }

    fun saveManualEdit(editedEnglish: String, editedPersian: String, editNote: String) {
        val current = _state.value
        val promptId = current.savedPromptId ?: return
        val baseVersion = current.versions.firstOrNull { it.versionNumber == current.activeVersionNumber }
            ?: current.versions.firstOrNull()
            ?: return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            repository.saveEditedVersion(
                promptId = promptId,
                currentVersionNumber = current.activeVersionNumber,
                baseVersion = baseVersion,
                editedEnglish = editedEnglish,
                editedPersian = editedPersian,
                editNote = editNote.ifBlank { "Manual edit" }
            ).onSuccess { newVersionNum ->
                _state.update { s ->
                    s.copy(
                        isSaving = false,
                        activeVersionNumber = newVersionNum,
                        result = s.result?.copy(
                            promptEnglish = editedEnglish,
                            promptPersian = editedPersian
                        ),
                        snackbarMessage = tr(
                            "ویرایش با عنوان نسخه v$newVersionNum ذخیره شد",
                            "Saved edit as v$newVersionNum"
                        )
                    )
                }
                repository.logUsageEvent(
                    action = UsageAction.EDIT_VERSION,
                    domainId = current.domainId,
                    destinationToolId = current.destinationToolId,
                    providerId = baseVersion.providerId,
                    modelId = baseVersion.modelId,
                    status = UsageStatus.SUCCESS,
                    promptId = promptId,
                    qualityScore = baseVersion.qualityScore.toInt()
                )
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = StudioError(
                            StudioErrorKind.Generic,
                            err.localizedMessage ?: tr("خطا در ذخیره نسخه ویرایش‌شده.", "Failed to save edited version.")
                        )
                    )
                }
            }
        }
    }

    fun assignProjectToCurrentPrompt(projectId: String) {
        val current = _state.value
        _state.update { it.copy(projectId = projectId) }
        val promptId = current.savedPromptId ?: return
        viewModelScope.launch {
            repository.attachPromptToProject(promptId, projectId)
                .onSuccess {
                    _state.update {
                        it.copy(
                            snackbarMessage = tr("پرامپت به پروژه متصل شد", "Prompt linked to project")
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            error = StudioError(
                                StudioErrorKind.Generic,
                                err.localizedMessage ?: tr("خطا در اتصال به پروژه.", "Failed to link project.")
                            )
                        )
                    }
                }
        }
    }
}
