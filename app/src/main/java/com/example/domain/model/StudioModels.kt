package com.example.domain.model

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class InterviewQuestion(
    val id: String,
    val question: String,
    val placeholder: String,
    val required: Boolean = false,
    val suggestedOptions: List<String> = emptyList()
)

data class InterviewAnalysis(
    val detectedDomainId: String,
    val detectedSubcategoryId: String,
    val confirmedFacts: List<String>,
    val missingDetailsSummary: String,
    val questions: List<InterviewQuestion>,
    val modelUsed: String,
    val providerId: String
)

data class QualityDimensionScore(
    val key: String,
    val labelEn: String,
    val labelFa: String,
    val score: Int
)

data class PromptQualityReview(
    val overallScore: Int,
    val dimensionScores: Map<String, Long>,
    val suggestions: List<String>
) {
    fun orderedDimensions(): List<QualityDimensionScore> {
        val specs = listOf(
            Triple("clarity", "Clarity", "وضوح"),
            Triple("specificity", "Specificity", "دقت و جزئیات"),
            Triple("completeness", "Completeness", "کامل بودن"),
            Triple("context_relevance", "Context Relevance", "ارتباط با زمینه"),
            Triple("constraint_coverage", "Constraint Coverage", "پوشش محدودیت‌ها"),
            Triple("output_format_precision", "Output Format Precision", "دقت قالب خروجی"),
            Triple("destination_compatibility", "Destination Compatibility", "سازگاری با ابزار مقصد"),
            Triple("internal_consistency", "Internal Consistency", "انسجام درونی")
        )
        return specs.map { (key, en, fa) ->
            QualityDimensionScore(
                key = key,
                labelEn = en,
                labelFa = fa,
                score = (dimensionScores[key] ?: overallScore.toLong()).toInt().coerceIn(0, 100)
            )
        }
    }
}

data class GeneratedPromptResult(
    val title: String,
    val summary: String,
    val promptEnglish: String,
    val promptPersian: String,
    val assumptions: List<String>,
    val warnings: List<String>,
    val qualityReview: PromptQualityReview,
    val approvedContextIds: List<String>,
    val approvedContextLabels: List<String>,
    val providerId: String,
    val modelId: String,
    val workflowMode: WorkflowMode,
    val stagesExecuted: List<String>
)

sealed interface StudioErrorKind {
    data object MissingConfig : StudioErrorKind
    data object ProviderUnavailable : StudioErrorKind
    data object RateLimit : StudioErrorKind
    data object InvalidResponse : StudioErrorKind
    data object NetworkInterruption : StudioErrorKind
    data object ContextApprovalRequired : StudioErrorKind
    data object Timeout : StudioErrorKind
    data object EmptyIdea : StudioErrorKind
    data object Generic : StudioErrorKind
}

data class StudioError(
    val kind: StudioErrorKind,
    val message: String
)

enum class StageStatus {
    PENDING,
    ACTIVE,
    COMPLETED,
    SKIPPED
}

data class WorkflowStageItem(
    val agentId: String,
    val titleEn: String,
    val titleFa: String,
    val executionTypeEn: String,
    val executionTypeFa: String,
    val status: StageStatus
)

enum class DiffKind {
    UNCHANGED,
    ADDED,
    REMOVED
}

data class DiffLine(
    val kind: DiffKind,
    val text: String
)

object VersionDiffHelper {
    fun computeLineDiff(before: String, after: String): List<DiffLine> {
        val oldLines = before.lines()
        val newLines = after.lines()
        val m = oldLines.size
        val n = newLines.size
        if (m == 0 && n == 0) return emptyList()
        // Simple bounded LCS for crisp readable prompt comparison
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in m - 1 downTo 0) {
            for (j in n - 1 downTo 0) {
                dp[i][j] = if (oldLines[i] == newLines[j]) {
                    dp[i + 1][j + 1] + 1
                } else {
                    maxOf(dp[i + 1][j], dp[i][j + 1])
                }
            }
        }
        val result = mutableListOf<DiffLine>()
        var i = 0
        var j = 0
        while (i < m && j < n) {
            when {
                oldLines[i] == newLines[j] -> {
                    result.add(DiffLine(DiffKind.UNCHANGED, oldLines[i]))
                    i++
                    j++
                }
                dp[i + 1][j] >= dp[i][j + 1] -> {
                    result.add(DiffLine(DiffKind.REMOVED, oldLines[i]))
                    i++
                }
                else -> {
                    result.add(DiffLine(DiffKind.ADDED, newLines[j]))
                    j++
                }
            }
        }
        while (i < m) {
            result.add(DiffLine(DiffKind.REMOVED, oldLines[i++]))
        }
        while (j < n) {
            result.add(DiffLine(DiffKind.ADDED, newLines[j++]))
        }
        return result
    }
}

object InterviewWizardHelper {
    fun compileAnswer(selectedChips: Set<String>, customText: String): String {
        val cleanedChips = selectedChips.map { it.trim() }.filter { it.isNotEmpty() }
        val cleanedCustom = customText.trim()
        return buildList {
            if (cleanedChips.isNotEmpty()) add(cleanedChips.joinToString(", "))
            if (cleanedCustom.isNotEmpty()) add(cleanedCustom)
        }.joinToString(" — ")
    }

    fun compileAllAnswers(
        questions: List<InterviewQuestion>,
        selectedChipsByQuestion: Map<String, Set<String>>,
        customTextByQuestion: Map<String, String>
    ): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for (q in questions) {
            val compiled = compileAnswer(
                selectedChips = selectedChipsByQuestion[q.id].orEmpty(),
                customText = customTextByQuestion[q.id].orEmpty()
            )
            if (compiled.isNotBlank()) {
                result[q.id] = compiled
            }
        }
        return result
    }

    fun clampStepIndex(index: Int, questionCount: Int): Int {
        if (questionCount <= 0) return 0
        return index.coerceIn(0, questionCount)
    }

    fun isQuestionAnswered(
        questionId: String,
        selectedChipsByQuestion: Map<String, Set<String>>,
        customTextByQuestion: Map<String, String>
    ): Boolean {
        val hasChip = selectedChipsByQuestion[questionId].orEmpty().any { it.isNotBlank() }
        val hasText = customTextByQuestion[questionId].orEmpty().isNotBlank()
        return hasChip || hasText
    }
}

object PromptTagHelper {
    const val MAX_TAGS = 15
    const val MAX_TAG_LENGTH = 32

    fun normalize(raw: List<String>): List<String> =
        raw.map { it.trim().take(MAX_TAG_LENGTH) }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(MAX_TAGS)

    fun parseInput(input: String): List<String> =
        normalize(input.split(",", "،", "\n"))

    fun collectUniqueTags(records: List<PromptRecord>): List<String> =
        records.flatMap { it.tags }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }

    fun matchesPromptQuery(record: PromptRecord, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return record.title.lowercase().contains(q) ||
            record.rawIdea.lowercase().contains(q) ||
            record.tags.any { it.lowercase().contains(q) }
    }
}


