package com.example.domain.model

enum class AppLanguage(val code: String, val labelEn: String, val labelFa: String) {
    EN("EN", "English", "انگلیسی"),
    FA("FA", "Persian", "فارسی");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: FA
    }
}

enum class ThemeMode(val code: String) {
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: LIGHT
    }
}

enum class OutputLanguage(val code: String, val labelEn: String, val labelFa: String) {
    EN("EN", "English", "انگلیسی"),
    FA("FA", "Persian", "فارسی"),
    BILINGUAL("BILINGUAL", "Bilingual (EN + FA)", "دوزبانه (فارسی + انگلیسی)");

    companion object {
        fun fromCode(raw: String?): OutputLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: FA
    }
}

enum class DetailLevel(val code: String, val labelEn: String, val labelFa: String, val guidance: String) {
    STANDARD("STANDARD", "Standard", "استاندارد", "Clear, concise, directly usable."),
    ADVANCED("ADVANCED", "Advanced", "پیشرفته", "Structured sections with explicit constraints."),
    PROFESSIONAL("PROFESSIONAL", "Professional", "حرفه‌ای", "Production specs, edge cases, and quality bar."),
    EXPERT("EXPERT", "Expert", "تخصصی", "Deep technical architecture, rubric, and negative constraints.");

    companion object {
        fun fromCode(raw: String?): DetailLevel =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PROFESSIONAL
    }
}

enum class WorkflowMode(val code: String, val labelEn: String, val labelFa: String) {
    GUIDED("GUIDED", "Guided (Interview + Context Review)", "هدایت‌شده (مصاحبه + تأیید زمینه)"),
    FAST("FAST", "Fast (Direct Generation)", "سریع (تولید مستقیم)");

    companion object {
        fun fromCode(raw: String?): WorkflowMode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: GUIDED
    }
}

enum class ContextItemType(val code: String, val labelEn: String, val labelFa: String) {
    BRAND_GUIDELINE("BRAND_GUIDELINE", "Brand Guideline", "راهنمای برند"),
    STYLE("STYLE", "Preferred Style", "سبک ترجیحی"),
    TECHNICAL_STANDARD("TECHNICAL_STANDARD", "Technical Standard", "استاندارد فنی"),
    AUDIENCE("AUDIENCE", "Target Audience", "مخاطب هدف"),
    PROJECT_REQUIREMENT("PROJECT_REQUIREMENT", "Project Requirement", "الزام پروژه"),
    WRITING_PREFERENCE("WRITING_PREFERENCE", "Writing Preference", "ترجیح نگارشی");

    companion object {
        fun fromCode(raw: String?): ContextItemType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PROJECT_REQUIREMENT
    }
}

enum class UsageAction(val code: String, val labelEn: String, val labelFa: String) {
    INTERVIEW("INTERVIEW", "Smart Interview", "مصاحبه هوشمند"),
    GENERATE("GENERATE", "Generate Prompt", "تولید پرامپت"),
    REGENERATE("REGENERATE", "Regenerate", "تولید مجدد"),
    EDIT_VERSION("EDIT_VERSION", "Saved Edit Version", "ذخیره نسخه ویرایشی"),
    EXPORT("EXPORT", "Export", "خروجی گرفتن"),
    DELETE_DATA("DELETE_DATA", "Delete Data", "حذف داده‌ها");

    companion object {
        fun fromCode(raw: String?): UsageAction =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: GENERATE
    }
}

enum class UsageStatus(val code: String) {
    SUCCESS("SUCCESS"),
    ERROR("ERROR");

    companion object {
        fun fromCode(raw: String?): UsageStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: SUCCESS
    }
}

enum class NavDestination(val route: String, val labelEn: String, val labelFa: String) {
    DASHBOARD("dashboard", "Dashboard", "داشبورد"),
    STUDIO("studio", "Prompt Studio", "استودیو پرامپت"),
    EXPERTS("experts", "AI Experts", "متخصصان هوش مصنوعی"),
    CONTEXT("context", "My Context", "زمینه من"),
    PROJECTS("projects", "Projects", "پروژه‌ها"),
    LIBRARY("library", "Prompt Library", "کتابخانه پرامپت"),
    TEMPLATES("templates", "Templates", "قالب‌ها"),
    HISTORY("history", "History", "تاریخچه"),
    SETTINGS("settings", "Settings", "تنظیمات")
}

enum class StudioStep {
    COMPOSE,
    INTERVIEW,
    CONTEXT_APPROVAL,
    GENERATING,
    RESULT
}
