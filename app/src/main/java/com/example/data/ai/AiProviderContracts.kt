package com.example.data.ai

import com.example.domain.model.ContextItem
import com.example.domain.model.DetailLevel
import com.example.domain.model.GeneratedPromptResult
import com.example.domain.model.InterviewAnalysis
import com.example.domain.model.OutputLanguage
import com.example.domain.model.StudioError
import com.example.domain.model.StudioErrorKind
import com.example.domain.model.WorkflowMode

enum class ProviderExecutionMode(val labelEn: String, val labelFa: String) {
    CLOUD("Cloud", "ابری"),
    LOCAL("Local / Self-Hosted", "محلی / خودمیزبان")
}

data class ProviderCapabilities(
    val structuredJson: Boolean,
    val streaming: Boolean,
    val multilingualPersian: Boolean,
    val maxContextHint: String
)

data class ModelRegistryEntry(
    val modelId: String,
    val displayName: String,
    val providerId: String,
    val roleLabel: String,
    val defaultThinkingLevel: String,
    val configured: Boolean
)

data class ProviderHealth(
    val providerId: String,
    val displayName: String,
    val mode: ProviderExecutionMode,
    val configured: Boolean,
    val statusEn: String,
    val statusFa: String,
    val detailEn: String,
    val detailFa: String,
    val capabilities: ProviderCapabilities
)

data class PromptAnalysisRequest(
    val rawIdea: String,
    val autoDetectDomain: Boolean,
    val domainId: String,
    val subcategoryId: String,
    val destinationToolId: String,
    val outputLanguage: OutputLanguage,
    val detailLevel: DetailLevel,
    val advancedConstraints: String
)

data class PromptGenerationRequest(
    val rawIdea: String,
    val domainId: String,
    val subcategoryId: String,
    val destinationToolId: String,
    val outputLanguage: OutputLanguage,
    val detailLevel: DetailLevel,
    val workflowMode: WorkflowMode,
    val advancedConstraints: String,
    val interviewAnswers: Map<String, String>,
    val approvedContextItems: List<ContextItem>,
    val regenerateHint: String = ""
)

data class PlaygroundModelSpec(
    val modelId: String,
    val labelEn: String,
    val labelFa: String,
    val supportedThinkingLevels: List<String>,
    val defaultThinkingLevel: String
)

object PlaygroundModels {
    val options: List<PlaygroundModelSpec> = listOf(
        PlaygroundModelSpec(
            modelId = ModelRegistry.GEMINI_PRIMARY_MODEL,
            labelEn = "Gemini 4 Hydrogen",
            labelFa = "Gemini 4 Hydrogen",
            supportedThinkingLevels = listOf("LOW", "MEDIUM", "HIGH"),
            defaultThinkingLevel = "LOW"
        ),
        PlaygroundModelSpec(
            modelId = ModelRegistry.GEMINI_ALT_FLASH_MODEL,
            labelEn = "Gemini 3.8 Flash",
            labelFa = "Gemini 3.8 Flash",
            supportedThinkingLevels = listOf("LOW", "MEDIUM", "HIGH"),
            defaultThinkingLevel = "LOW"
        ),
        PlaygroundModelSpec(
            modelId = ModelRegistry.GEMINI_FALLBACK_MODEL,
            labelEn = "Gemini 3.5 Flash-Lite",
            labelFa = "Gemini 3.5 Flash-Lite",
            supportedThinkingLevels = listOf("MINIMAL", "LOW", "MEDIUM", "HIGH"),
            defaultThinkingLevel = "MINIMAL"
        )
    )

    fun specFor(modelId: String): PlaygroundModelSpec =
        options.firstOrNull { it.modelId == modelId } ?: options.first()

    fun safeThinkingLevel(modelId: String, requested: String): String {
        val spec = specFor(modelId)
        val upper = requested.uppercase()
        return if (upper in spec.supportedThinkingLevels) upper else spec.defaultThinkingLevel
    }
}

data class PlaygroundParameters(
    val modelId: String = ModelRegistry.GEMINI_PRIMARY_MODEL,
    val temperature: Float = 0.7f,
    val topP: Float = 0.95f,
    val topK: Int = 40,
    val maxOutputTokens: Int = 2048,
    val thinkingLevel: String = "LOW",
    val systemPromptOverride: String = ""
) {
    fun normalized(): PlaygroundParameters = copy(
        temperature = temperature.coerceIn(0.0f, 2.0f),
        topP = topP.coerceIn(0.1f, 1.0f),
        topK = topK.coerceIn(1, 64),
        maxOutputTokens = maxOutputTokens.coerceIn(256, 8192),
        thinkingLevel = PlaygroundModels.safeThinkingLevel(modelId, thinkingLevel)
    )
}

object PlaygroundPresets {
    const val PRECISE = "precise"
    const val BALANCED = "balanced"
    const val CREATIVE = "creative"

    fun applyPreset(presetId: String, current: PlaygroundParameters): PlaygroundParameters =
        when (presetId) {
            PRECISE -> current.copy(
                temperature = 0.2f,
                topP = 0.8f,
                topK = 20,
                maxOutputTokens = 2048
            )
            CREATIVE -> current.copy(
                temperature = 1.25f,
                topP = 0.98f,
                topK = 64,
                maxOutputTokens = 3072
            )
            else -> current.copy(
                temperature = 0.7f,
                topP = 0.95f,
                topK = 40,
                maxOutputTokens = 2048
            )
        }.normalized()

    fun detectPreset(params: PlaygroundParameters): String? = when {
        kotlin.math.abs(params.temperature - 0.2f) < 0.03f &&
            kotlin.math.abs(params.topP - 0.8f) < 0.03f &&
            params.topK == 20 -> PRECISE
        kotlin.math.abs(params.temperature - 0.7f) < 0.03f &&
            kotlin.math.abs(params.topP - 0.95f) < 0.03f &&
            params.topK == 40 -> BALANCED
        kotlin.math.abs(params.temperature - 1.25f) < 0.03f &&
            kotlin.math.abs(params.topP - 0.98f) < 0.03f &&
            params.topK == 64 -> CREATIVE
        else -> null
    }
}

data class PlaygroundRunSnapshot(
    val id: String,
    val outputText: String,
    val modelUsed: String,
    val latencyMs: Long,
    val parameters: PlaygroundParameters,
    val outputLanguage: OutputLanguage,
    val sampleInput: String,
    val timestampMs: Long
)

data class PromptTestRequest(
    val promptText: String,
    val sampleInput: String,
    val destinationToolId: String,
    val outputLanguage: OutputLanguage,
    val parameters: PlaygroundParameters = PlaygroundParameters()
)

data class PromptTestResult(
    val outputText: String,
    val modelUsed: String,
    val latencyMs: Long,
    val parametersUsed: PlaygroundParameters = PlaygroundParameters()
)

sealed interface AiCallResult<out T> {
    data class Success<T>(val value: T) : AiCallResult<T>
    data class Failure(val error: StudioError) : AiCallResult<Nothing>
}

interface AiProviderAdapter {
    val providerId: String
    val displayName: String
    val executionMode: ProviderExecutionMode
    val isConfigured: Boolean
    fun capabilities(): ProviderCapabilities
    fun healthStatus(): ProviderHealth
    suspend fun analyzeAndInterview(request: PromptAnalysisRequest): AiCallResult<InterviewAnalysis>
    suspend fun generatePrompt(
        request: PromptGenerationRequest,
        onStreamProgress: (charCount: Int, stageNote: String) -> Unit
    ): AiCallResult<GeneratedPromptResult>
    suspend fun testPrompt(
        request: PromptTestRequest,
        onStreamDelta: (accumulatedText: String, modelId: String) -> Unit
    ): AiCallResult<PromptTestResult>
}

object ModelRegistry {
    const val GEMINI_PRIMARY_MODEL = "gemini-4-hydrogen"
    const val GEMINI_ALT_FLASH_MODEL = "gemini-3.8-flash"
    const val GEMINI_FALLBACK_MODEL = "gemini-3.5-flash-lite"

    val entries: List<ModelRegistryEntry> = listOf(
        ModelRegistryEntry(
            modelId = GEMINI_PRIMARY_MODEL,
            displayName = "Gemini 4 Hydrogen",
            providerId = "gemini",
            roleLabel = "Primary structured synthesis & interview (Thinking: LOW)",
            defaultThinkingLevel = "LOW",
            configured = true
        ),
        ModelRegistryEntry(
            modelId = GEMINI_ALT_FLASH_MODEL,
            displayName = "Gemini 3.8 Flash",
            providerId = "gemini",
            roleLabel = "Alternative general-use playground model (Thinking: LOW)",
            defaultThinkingLevel = "LOW",
            configured = true
        ),
        ModelRegistryEntry(
            modelId = GEMINI_FALLBACK_MODEL,
            displayName = "Gemini 3.5 Flash-Lite",
            providerId = "gemini",
            roleLabel = "Automatic failover on timeout / 429 / 503 (Thinking: MINIMAL)",
            defaultThinkingLevel = "MINIMAL",
            configured = true
        ),
        ModelRegistryEntry(
            modelId = "openai-server-gateway",
            displayName = "OpenAI Adapter (Server Required)",
            providerId = "openai",
            roleLabel = "Adapter boundary — requires secure server proxy",
            defaultThinkingLevel = "N/A",
            configured = false
        ),
        ModelRegistryEntry(
            modelId = "anthropic-server-gateway",
            displayName = "Anthropic Adapter (Server Required)",
            providerId = "anthropic",
            roleLabel = "Adapter boundary — requires secure server proxy",
            defaultThinkingLevel = "N/A",
            configured = false
        ),
        ModelRegistryEntry(
            modelId = "local-ollama-vllm",
            displayName = "Local Inference (Ollama / vLLM)",
            providerId = "local",
            roleLabel = "Self-hosted adapter boundary — configure server URL",
            defaultThinkingLevel = "N/A",
            configured = false
        )
    )
}

class UnconfiguredProviderAdapter(
    override val providerId: String,
    override val displayName: String,
    override val executionMode: ProviderExecutionMode,
    private val setupDetailEn: String,
    private val setupDetailFa: String
) : AiProviderAdapter {
    override val isConfigured: Boolean = false

    override fun capabilities(): ProviderCapabilities = ProviderCapabilities(
        structuredJson = true,
        streaming = true,
        multilingualPersian = true,
        maxContextHint = "Depends on server gateway"
    )

    override fun healthStatus(): ProviderHealth = ProviderHealth(
        providerId = providerId,
        displayName = displayName,
        mode = executionMode,
        configured = false,
        statusEn = "Not Configured",
        statusFa = "تنظیم‌نشده",
        detailEn = setupDetailEn,
        detailFa = setupDetailFa,
        capabilities = capabilities()
    )

    override suspend fun analyzeAndInterview(request: PromptAnalysisRequest): AiCallResult<InterviewAnalysis> =
        AiCallResult.Failure(
            StudioError(
                kind = StudioErrorKind.MissingConfig,
                message = "$displayName is not configured. $setupDetailEn"
            )
        )

    override suspend fun generatePrompt(
        request: PromptGenerationRequest,
        onStreamProgress: (charCount: Int, stageNote: String) -> Unit
    ): AiCallResult<GeneratedPromptResult> =
        AiCallResult.Failure(
            StudioError(
                kind = StudioErrorKind.MissingConfig,
                message = "$displayName is not configured. $setupDetailEn"
            )
        )

    override suspend fun testPrompt(
        request: PromptTestRequest,
        onStreamDelta: (accumulatedText: String, modelId: String) -> Unit
    ): AiCallResult<PromptTestResult> =
        AiCallResult.Failure(
            StudioError(
                kind = StudioErrorKind.MissingConfig,
                message = "$displayName is not configured. $setupDetailEn"
            )
        )
}

class AiGatewayRouter(
    val geminiAdapter: GeminiFirebaseAdapter = GeminiFirebaseAdapter()
) {
    val adapters: List<AiProviderAdapter> = listOf(
        geminiAdapter,
        UnconfiguredProviderAdapter(
            providerId = "openai",
            displayName = "OpenAI API",
            executionMode = ProviderExecutionMode.CLOUD,
            setupDetailEn = "Connect a secure server-side backend gateway to enable OpenAI. API keys are never stored inside the Android app.",
            setupDetailFa = "برای فعال‌سازی OpenAI یک درگاه سرور امن متصل کنید. کلید API هرگز در اپلیکیشن موبایل ذخیره نمی‌شود."
        ),
        UnconfiguredProviderAdapter(
            providerId = "anthropic",
            displayName = "Anthropic API",
            executionMode = ProviderExecutionMode.CLOUD,
            setupDetailEn = "Connect a secure server-side backend gateway to enable Anthropic Claude. Client-side keys are disabled by policy.",
            setupDetailFa = "برای فعال‌سازی Anthropic یک درگاه سرور امن متصل کنید. نگهداری کلید سمت کلاینت غیرمجاز است."
        ),
        UnconfiguredProviderAdapter(
            providerId = "local",
            displayName = "Local / Ollama / vLLM",
            executionMode = ProviderExecutionMode.LOCAL,
            setupDetailEn = "Configure a trusted server-side inference endpoint URL. Local execution is not automatically private; verify TLS and logging.",
            setupDetailFa = "آدرس سرویس محلی را روی سرور امن تنظیم کنید. اجرای محلی به‌تنهایی به معنی حریم خصوصی کامل نیست."
        )
    )

    fun resolveAdapter(preferredProviderId: String): AiProviderAdapter {
        val requested = adapters.firstOrNull { it.providerId == preferredProviderId }
        return if (requested != null && requested.isConfigured) {
            requested
        } else {
            geminiAdapter
        }
    }

    fun healthList(): List<ProviderHealth> = adapters.map { it.healthStatus() }
}
