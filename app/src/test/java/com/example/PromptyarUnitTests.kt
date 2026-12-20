package com.example

import com.example.core.i18n.stringsFor
import com.example.data.ai.AiCallResult
import com.example.data.ai.AiGatewayRouter
import com.example.data.ai.ModelRegistry
import com.example.data.ai.PlaygroundModels
import com.example.data.ai.PlaygroundParameters
import com.example.data.ai.PlaygroundPresets
import com.example.data.ai.PromptAnalysisRequest
import com.example.data.ai.PromptGenerationRequest
import com.example.data.ai.PromptTestRequest
import com.example.data.ai.ProviderExecutionMode
import com.example.data.ai.UnconfiguredProviderAdapter
import com.example.domain.model.AppLanguage
import com.example.domain.model.ContextItemType
import com.example.domain.model.DetailLevel
import com.example.domain.model.DiffKind
import com.example.domain.model.InterviewQuestion
import com.example.domain.model.InterviewWizardHelper
import com.example.domain.model.OutputLanguage
import com.example.domain.model.PromptQualityReview
import com.example.domain.model.PromptRecord
import com.example.domain.model.PromptTagHelper
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.StudioErrorKind
import com.example.domain.model.TemplateCatalog
import com.example.domain.model.TemplateCategory
import com.example.domain.model.TemplatePlaceholderHelper
import com.example.domain.model.ThemeMode
import com.example.domain.model.UsageAction
import com.example.domain.model.UsageStatus
import com.example.domain.model.VersionDiffHelper
import com.example.domain.model.WorkflowMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptyarUnitTests {

    @Test
    fun registry_hasTenDomainsToolsSevenAgentsAndStarterTemplates() {
        assertEquals(10, PromptyarRegistry.domains.size)
        assertTrue(PromptyarRegistry.domains.all { it.subcategories.isNotEmpty() && it.recommendedTools.isNotEmpty() })
        assertTrue(PromptyarRegistry.destinationTools.size >= 10)
        assertEquals(7, PromptyarRegistry.aiAgents.size)
        assertTrue(PromptyarRegistry.starterTemplates.size >= 10)

        // Safe fallbacks on unknown IDs
        assertEquals(PromptyarRegistry.domains.first().id, PromptyarRegistry.domainById("unknown").id)
        assertEquals(PromptyarRegistry.destinationTools.first().id, PromptyarRegistry.toolById("unknown").id)
        assertEquals(PromptyarRegistry.aiAgents.first().id, PromptyarRegistry.agentById("unknown").id)
    }

    @Test
    fun registry_starterTemplatesReferenceValidDomainsAndTools() {
        val domainIds = PromptyarRegistry.domains.map { it.id }.toSet()
        val toolIds = PromptyarRegistry.destinationTools.map { it.id }.toSet()
        for (tpl in PromptyarRegistry.starterTemplates) {
            assertTrue("Unknown domain ${tpl.domainId}", tpl.domainId in domainIds)
            assertTrue("Unknown tool ${tpl.destinationToolId}", tpl.destinationToolId in toolIds)
            assertTrue(tpl.titleEn.isNotBlank() && tpl.titleFa.isNotBlank())
        }
    }

    @Test
    fun versionDiffHelper_identifiesAddedRemovedAndUnchangedLines() {
        val before = "Role: Architect\nGoal: Design villa\nStyle: Minimal"
        val after = "Role: Senior Architect\nGoal: Design villa\nStyle: Minimal\nLighting: Daylight"

        val diff = VersionDiffHelper.computeLineDiff(before, after)

        assertTrue(diff.any { it.kind == DiffKind.REMOVED && it.text == "Role: Architect" })
        assertTrue(diff.any { it.kind == DiffKind.ADDED && it.text == "Role: Senior Architect" })
        assertTrue(diff.any { it.kind == DiffKind.UNCHANGED && it.text == "Goal: Design villa" })
        assertTrue(diff.any { it.kind == DiffKind.ADDED && it.text == "Lighting: Daylight" })
    }

    @Test
    fun qualityReview_returnsEightClampedDimensions() {
        val review = PromptQualityReview(
            overallScore = 82,
            dimensionScores = mapOf(
                "clarity" to 120L,
                "specificity" to -5L,
                "completeness" to 78L
            ),
            suggestions = listOf("Clarify target audience")
        )
        val ordered = review.orderedDimensions()
        assertEquals(8, ordered.size)
        assertEquals(100, ordered.first { it.key == "clarity" }.score)
        assertEquals(0, ordered.first { it.key == "specificity" }.score)
        assertEquals(78, ordered.first { it.key == "completeness" }.score)
        // Missing keys gracefully default to overallScore
        assertEquals(82, ordered.first { it.key == "internal_consistency" }.score)
    }

    @Test
    fun unconfiguredProvider_failsHonestlyWithMissingConfig() = runBlocking {
        val adapter = UnconfiguredProviderAdapter(
            providerId = "openai",
            displayName = "OpenAI API",
            executionMode = ProviderExecutionMode.CLOUD,
            setupDetailEn = "Server proxy required.",
            setupDetailFa = "نیاز به سرور پروکسی."
        )
        assertFalse(adapter.isConfigured)
        assertFalse(adapter.healthStatus().configured)

        val analysis = adapter.analyzeAndInterview(
            PromptAnalysisRequest(
                rawIdea = "Build a design system",
                autoDetectDomain = false,
                domainId = "web_ui_ux",
                subcategoryId = "ui_design_system",
                destinationToolId = "gemini",
                outputLanguage = OutputLanguage.EN,
                detailLevel = DetailLevel.PROFESSIONAL,
                advancedConstraints = ""
            )
        )
        assertTrue(analysis is AiCallResult.Failure)
        assertEquals(StudioErrorKind.MissingConfig, (analysis as AiCallResult.Failure).error.kind)

        val generation = adapter.generatePrompt(
            PromptGenerationRequest(
                rawIdea = "Build a design system",
                domainId = "web_ui_ux",
                subcategoryId = "ui_design_system",
                destinationToolId = "gemini",
                outputLanguage = OutputLanguage.EN,
                detailLevel = DetailLevel.PROFESSIONAL,
                workflowMode = WorkflowMode.GUIDED,
                advancedConstraints = "",
                interviewAnswers = emptyMap(),
                approvedContextItems = emptyList()
            )
        ) { _, _ -> }
        assertTrue(generation is AiCallResult.Failure)
        assertEquals(StudioErrorKind.MissingConfig, (generation as AiCallResult.Failure).error.kind)
    }

    @Test
    fun gatewayRouter_reportsAllFourAdaptersAndSafeFallback() {
        val router = AiGatewayRouter()
        val health = router.healthList()
        assertEquals(4, health.size)
        assertTrue(health.first { it.providerId == "gemini" }.configured)
        assertFalse(health.first { it.providerId == "openai" }.configured)
        assertFalse(health.first { it.providerId == "anthropic" }.configured)
        assertFalse(health.first { it.providerId == "local" }.configured)

        // Unconfigured provider resolves back to configured Gemini adapter
        assertEquals("gemini", router.resolveAdapter("openai").providerId)
        assertEquals("gemini", router.resolveAdapter("local").providerId)
        assertEquals("gemini", router.resolveAdapter("unknown").providerId)
    }

    @Test
    fun localization_switchesBetweenEnglishAndPersianWithNonEmptyLabels() {
        val en = stringsFor(AppLanguage.EN)
        val fa = stringsFor(AppLanguage.FA)

        assertFalse(en.isPersian)
        assertTrue(fa.isPersian)
        assertEquals("PROMPTYAR", en.brandName)
        assertEquals("پرامپت‌یار", fa.brandName)
        assertTrue(en.createProfessionalPrompt.isNotBlank())
        assertTrue(fa.createProfessionalPrompt.isNotBlank())
        assertNotNull(en.heuristicScoreNote)
        assertNotNull(fa.heuristicScoreNote)
    }

    @Test
    fun enums_fromCodeFallBackSafely() {
        assertEquals(AppLanguage.FA, AppLanguage.fromCode("invalid"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("en"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromCode(null))
        assertEquals(ThemeMode.DARK, ThemeMode.fromCode("DARK"))
        assertEquals(OutputLanguage.FA, OutputLanguage.fromCode("nope"))
        assertEquals(DetailLevel.PROFESSIONAL, DetailLevel.fromCode("nope"))
        assertEquals(WorkflowMode.GUIDED, WorkflowMode.fromCode("nope"))
        assertEquals(ContextItemType.PROJECT_REQUIREMENT, ContextItemType.fromCode("nope"))
        assertEquals(UsageAction.GENERATE, UsageAction.fromCode("nope"))
        assertEquals(UsageStatus.SUCCESS, UsageStatus.fromCode("nope"))
    }

    @Test
    fun interviewWizardHelper_compilesChipsAndCustomTextCleanly() {
        assertEquals("", InterviewWizardHelper.compileAnswer(emptySet(), "   "))
        assertEquals(
            "Minimal, Modern",
            InterviewWizardHelper.compileAnswer(linkedSetOf("Minimal", " ", "Modern"), "")
        )
        assertEquals(
            "Warm daylight",
            InterviewWizardHelper.compileAnswer(emptySet(), "  Warm daylight  ")
        )
        assertEquals(
            "Minimal, Modern — Warm daylight",
            InterviewWizardHelper.compileAnswer(linkedSetOf("Minimal", "Modern"), " Warm daylight ")
        )
    }

    @Test
    fun interviewWizardHelper_compileAllOmitsBlankAndSkippedQuestions() {
        val questions = listOf(
            InterviewQuestion("q1", "Style?", "Describe style", required = true),
            InterviewQuestion("q2", "Audience?", "Who is it for?", required = false),
            InterviewQuestion("q3", "Tone?", "Preferred tone", required = false)
        )
        val compiled = InterviewWizardHelper.compileAllAnswers(
            questions = questions,
            selectedChipsByQuestion = mapOf(
                "q1" to linkedSetOf("Scandinavian", "Airy"),
                "q2" to setOf("   ")
            ),
            customTextByQuestion = mapOf(
                "q1" to "With natural oak",
                "q3" to "  Concise  "
            )
        )
        assertEquals(2, compiled.size)
        assertEquals("Scandinavian, Airy — With natural oak", compiled["q1"])
        assertFalse(compiled.containsKey("q2"))
        assertEquals("Concise", compiled["q3"])
    }

    @Test
    fun interviewWizardHelper_clampsStepIndexAndDetectsAnsweredState() {
        // 0-question edge case always stays at summary index 0
        assertEquals(0, InterviewWizardHelper.clampStepIndex(-2, 0))
        assertEquals(0, InterviewWizardHelper.clampStepIndex(3, 0))

        // 3 questions => valid indices 0..3 (3 is the Summary step)
        assertEquals(0, InterviewWizardHelper.clampStepIndex(-1, 3))
        assertEquals(2, InterviewWizardHelper.clampStepIndex(2, 3))
        assertEquals(3, InterviewWizardHelper.clampStepIndex(3, 3))
        assertEquals(3, InterviewWizardHelper.clampStepIndex(9, 3))

        val chips = mapOf("q1" to setOf("Minimal"), "q2" to setOf("  "))
        val text = mapOf("q3" to "Custom detail", "q4" to "   ")
        assertTrue(InterviewWizardHelper.isQuestionAnswered("q1", chips, text))
        assertFalse(InterviewWizardHelper.isQuestionAnswered("q2", chips, text))
        assertTrue(InterviewWizardHelper.isQuestionAnswered("q3", chips, text))
        assertFalse(InterviewWizardHelper.isQuestionAnswered("q4", chips, text))
        assertFalse(InterviewWizardHelper.isQuestionAnswered("missing", chips, text))
    }

    @Test
    fun templateCatalog_hasAtLeastFiveTemplatesForCodingMarketingAndCreativeWriting() {
        val coding = TemplateCatalog.starterByCategory(TemplateCategory.CODING)
        val marketing = TemplateCatalog.starterByCategory(TemplateCategory.MARKETING)
        val creative = TemplateCatalog.starterByCategory(TemplateCategory.CREATIVE_WRITING)

        assertTrue("Expected >= 5 coding templates, got ${coding.size}", coding.size >= 5)
        assertTrue("Expected >= 5 marketing templates, got ${marketing.size}", marketing.size >= 5)
        assertTrue("Expected >= 5 creative writing templates, got ${creative.size}", creative.size >= 5)

        val counts = TemplateCatalog.countsByCategory(PromptyarRegistry.starterTemplates)
        assertEquals(PromptyarRegistry.starterTemplates.size, counts.values.sum())
        assertTrue(PromptyarRegistry.starterTemplates.all { it.templateTextEn.isNotBlank() && it.templateTextFa.isNotBlank() })
        assertTrue(PromptyarRegistry.starterTemplates.all { it.descriptionEn.isNotBlank() && it.descriptionFa.isNotBlank() })
    }

    @Test
    fun templateCatalog_matchesSearchAcrossTitlesTagsAndCategories() {
        val codeReview = PromptyarRegistry.starterTemplates.first { it.id == "tpl_code_review" }
        assertTrue(TemplateCatalog.matchesStarter(codeReview, "debugging"))
        assertTrue(TemplateCatalog.matchesStarter(codeReview, "coding"))
        assertTrue(TemplateCatalog.matchesStarter(codeReview, "بازبینی"))
        assertFalse(TemplateCatalog.matchesStarter(codeReview, "podcast"))
    }

    @Test
    fun templatePlaceholderHelper_extractsAndAppliesEnglishAndPersianTokens() {
        val enTemplate = "Review [language] code for [module] with [language] idioms and [] ignore."
        val enTokens = TemplatePlaceholderHelper.extractPlaceholders(enTemplate)
        assertEquals(listOf("language", "module"), enTokens)

        val customizedEn = TemplatePlaceholderHelper.applyPlaceholders(
            enTemplate,
            mapOf("language" to "Kotlin", "module" to "  ")
        )
        assertEquals("Review Kotlin code for [module] with Kotlin idioms and [] ignore.", customizedEn)

        val faTemplate = "یک اسکریپت برای [موضوع] با لحن [لحن] بنویس."
        assertEquals(listOf("موضوع", "لحن"), TemplatePlaceholderHelper.extractPlaceholders(faTemplate))
        assertEquals(
            "یک اسکریپت برای طراحی محصول با لحن [لحن] بنویس.",
            TemplatePlaceholderHelper.applyPlaceholders(faTemplate, mapOf("موضوع" to "طراحی محصول"))
        )
    }

    @Test
    fun promptTagHelper_normalizesParsesCollectsAndFiltersTags() {
        val parsed = PromptTagHelper.parseInput(" Client, client , کمپین، landing\n  v2 ")
        assertEquals(listOf("Client", "کمپین", "landing", "v2"), parsed)

        val records = listOf(
            PromptRecord(id = "1", title = "Landing Copy", rawIdea = "SaaS hero", tags = listOf("Marketing", "Launch")),
            PromptRecord(id = "2", title = "API Spec", rawIdea = "REST users", tags = listOf("Backend", "marketing"))
        )
        assertEquals(listOf("Backend", "Launch", "Marketing"), PromptTagHelper.collectUniqueTags(records))
        assertTrue(PromptTagHelper.matchesPromptQuery(records[0], "launch"))
        assertTrue(PromptTagHelper.matchesPromptQuery(records[1], "marketing"))
        assertFalse(PromptTagHelper.matchesPromptQuery(records[1], "podcast"))
    }

    @Test
    fun unconfiguredProvider_testPromptFailsHonestlyWithMissingConfig() = runBlocking {
        val adapter = UnconfiguredProviderAdapter(
            providerId = "openai",
            displayName = "OpenAI API",
            executionMode = ProviderExecutionMode.CLOUD,
            setupDetailEn = "Server proxy required.",
            setupDetailFa = "نیاز به سرور پروکسی."
        )
        val result = adapter.testPrompt(
            PromptTestRequest(
                promptText = "Write a tagline",
                sampleInput = "Coffee shop",
                destinationToolId = "gemini",
                outputLanguage = OutputLanguage.EN
            )
        ) { _, _ -> }
        assertTrue(result is AiCallResult.Failure)
        assertEquals(StudioErrorKind.MissingConfig, (result as AiCallResult.Failure).error.kind)
    }

    @Test
    fun playgroundModels_enforcesValidThinkingLevelsAndParameterBounds() {
        // gemini-4-hydrogen and gemini-3.8-flash must never receive MINIMAL
        assertEquals("LOW", PlaygroundModels.safeThinkingLevel(ModelRegistry.GEMINI_PRIMARY_MODEL, "MINIMAL"))
        assertEquals("LOW", PlaygroundModels.safeThinkingLevel(ModelRegistry.GEMINI_ALT_FLASH_MODEL, "MINIMAL"))
        assertEquals("HIGH", PlaygroundModels.safeThinkingLevel(ModelRegistry.GEMINI_PRIMARY_MODEL, "HIGH"))
        // gemini-3.5-flash-lite supports MINIMAL
        assertEquals("MINIMAL", PlaygroundModels.safeThinkingLevel(ModelRegistry.GEMINI_FALLBACK_MODEL, "MINIMAL"))

        val clamped = PlaygroundParameters(
            modelId = ModelRegistry.GEMINI_PRIMARY_MODEL,
            temperature = 4.5f,
            topP = 0.0f,
            topK = 200,
            maxOutputTokens = 100000,
            thinkingLevel = "MINIMAL"
        ).normalized()
        assertEquals(2.0f, clamped.temperature)
        assertEquals(0.1f, clamped.topP)
        assertEquals(64, clamped.topK)
        assertEquals(8192, clamped.maxOutputTokens)
        assertEquals("LOW", clamped.thinkingLevel)
    }

    @Test
    fun playgroundPresets_applyAndDetectAccurately() {
        val base = PlaygroundParameters()
        val precise = PlaygroundPresets.applyPreset(PlaygroundPresets.PRECISE, base)
        assertEquals(PlaygroundPresets.PRECISE, PlaygroundPresets.detectPreset(precise))
        assertEquals(0.2f, precise.temperature)

        val creative = PlaygroundPresets.applyPreset(PlaygroundPresets.CREATIVE, base)
        assertEquals(PlaygroundPresets.CREATIVE, PlaygroundPresets.detectPreset(creative))
        assertEquals(1.25f, creative.temperature)

        val custom = base.copy(temperature = 0.55f)
        assertEquals(null, PlaygroundPresets.detectPreset(custom))
    }
}

