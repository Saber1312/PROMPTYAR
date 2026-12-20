package com.example.domain.model

enum class TemplateCategory(
    val id: String,
    val labelEn: String,
    val labelFa: String,
    val subtitleEn: String,
    val subtitleFa: String
) {
    CODING(
        id = "coding",
        labelEn = "Coding",
        labelFa = "برنامه‌نویسی",
        subtitleEn = "Architecture, reviews, APIs, debugging & tests",
        subtitleFa = "معماری، بازبینی کد، API، دیباگ و تست"
    ),
    MARKETING(
        id = "marketing",
        labelEn = "Marketing",
        labelFa = "بازاریابی",
        subtitleEn = "Campaigns, landing copy, emails, ads & brand",
        subtitleFa = "کمپین، لندینگ‌پیج، ایمیل، تبلیغات و برند"
    ),
    CREATIVE_WRITING(
        id = "creative_writing",
        labelEn = "Creative Writing",
        labelFa = "نویسندگی خلاق",
        subtitleEn = "Stories, characters, scripts, podcasts & essays",
        subtitleFa = "داستان، شخصیت‌پردازی، فیلمنامه، پادکست و مقاله"
    ),
    DESIGN_VISUAL(
        id = "design_visual",
        labelEn = "Design & Media",
        labelFa = "طراحی و تصویر",
        subtitleEn = "UI/UX, architecture, photography & video spots",
        subtitleFa = "UI/UX، معماری، عکاسی و تیزر ویدیویی"
    ),
    AI_RESEARCH(
        id = "ai_research",
        labelEn = "AI & Research",
        labelFa = "هوش مصنوعی و پژوهش",
        subtitleEn = "Agents, automation workflows & structured analysis",
        subtitleFa = "ایجنت‌ها، اتوماسیون و تحلیل ساختاریافته"
    );

    companion object {
        val coreCategories: List<TemplateCategory> = listOf(CODING, MARKETING, CREATIVE_WRITING)

        fun fromDomainId(domainId: String): TemplateCategory = when (domainId) {
            "software" -> CODING
            "social_media", "branding_graphic" -> MARKETING
            "writing_media" -> CREATIVE_WRITING
            "image_art", "architecture", "web_ui_ux", "video_motion" -> DESIGN_VISUAL
            "ai_agents", "research_education" -> AI_RESEARCH
            else -> CODING
        }
    }
}

data class CustomizedTemplateDraft(
    val title: String,
    val description: String,
    val customizedText: String,
    val domainId: String,
    val subcategoryId: String,
    val destinationToolId: String,
    val detailLevel: DetailLevel,
    val outputLanguage: OutputLanguage,
    val tags: List<String>
)

object TemplatePlaceholderHelper {
    private val placeholderRegex = Regex("""\[([^\[\]]{1,60})]""")

    fun extractPlaceholders(templateText: String): List<String> {
        val seen = linkedSetOf<String>()
        for (match in placeholderRegex.findAll(templateText)) {
            val token = match.groupValues[1].trim()
            if (token.isNotEmpty()) {
                seen.add(token)
            }
        }
        return seen.toList()
    }

    fun applyPlaceholders(templateText: String, values: Map<String, String>): String {
        if (values.isEmpty()) return templateText
        return placeholderRegex.replace(templateText) { match ->
            val key = match.groupValues[1].trim()
            val replacement = values[key]?.trim().orEmpty()
            if (replacement.isNotEmpty()) replacement else match.value
        }
    }
}

object TemplateCatalog {
    fun categoryOf(template: StarterTemplate): TemplateCategory =
        template.category

    fun categoryOf(template: UserTemplate): TemplateCategory =
        TemplateCategory.fromDomainId(template.domainId)

    fun starterByCategory(category: TemplateCategory?): List<StarterTemplate> =
        if (category == null) PromptyarRegistry.starterTemplates
        else PromptyarRegistry.starterTemplates.filter { it.category == category }

    fun countsByCategory(
        starterTemplates: List<StarterTemplate> = PromptyarRegistry.starterTemplates,
        customTemplates: List<UserTemplate> = emptyList()
    ): Map<TemplateCategory, Int> {
        val counts = mutableMapOf<TemplateCategory, Int>()
        TemplateCategory.entries.forEach { counts[it] = 0 }
        starterTemplates.forEach { counts[it.category] = (counts[it.category] ?: 0) + 1 }
        customTemplates.forEach {
            val cat = categoryOf(it)
            counts[cat] = (counts[cat] ?: 0) + 1
        }
        return counts
    }

    fun matchesStarter(template: StarterTemplate, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        return template.titleEn.lowercase().contains(q) ||
            template.titleFa.lowercase().contains(q) ||
            template.descriptionEn.lowercase().contains(q) ||
            template.descriptionFa.lowercase().contains(q) ||
            template.templateTextEn.lowercase().contains(q) ||
            template.templateTextFa.lowercase().contains(q) ||
            template.category.labelEn.lowercase().contains(q) ||
            template.category.labelFa.lowercase().contains(q) ||
            template.tags.any { it.lowercase().contains(q) }
    }

    fun matchesCustom(template: UserTemplate, rawQuery: String): Boolean {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return true
        val cat = categoryOf(template)
        return template.title.lowercase().contains(q) ||
            template.description.lowercase().contains(q) ||
            template.templateText.lowercase().contains(q) ||
            cat.labelEn.lowercase().contains(q) ||
            cat.labelFa.lowercase().contains(q) ||
            template.tags.any { it.lowercase().contains(q) }
    }
}
