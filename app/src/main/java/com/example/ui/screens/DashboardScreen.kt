package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.NavDestination
import com.example.domain.model.Project
import com.example.domain.model.PromptRecord
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.StarterTemplate
import com.example.domain.model.TemplateCatalog
import com.example.domain.model.TemplateCategory
import com.example.ui.components.QualityScoreBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.components.VoiceInputButton
import com.example.ui.theme.BrandAiBlue
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.PromptYarTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    displayName: String,
    projects: List<Project>,
    prompts: List<PromptRecord>,
    contextProfileCount: Int,
    onStartPromptWithIdea: (String, String?) -> Unit,
    onOpenPrompt: (PromptRecord) -> Unit,
    onUseTemplate: (StarterTemplate) -> Unit,
    onOpenTemplateCategory: (TemplateCategory) -> Unit = {},
    onNavigate: (NavDestination) -> Unit,
    onOpenProjectInLibrary: (String) -> Unit,
    onToast: (String) -> Unit = {}
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var quickIdea by remember { mutableStateOf("") }
    val firstName = displayName.substringBefore(' ').ifBlank { if (isFa) "خلاق" else "Creator" }
    val categoryCounts = remember { TemplateCatalog.countsByCategory(PromptyarRegistry.starterTemplates) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Welcome & Idea Launcher (with Voice Dictation)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, PromptYarTheme.colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    BrandPurple.copy(alpha = 0.11f),
                                    BrandAiBlue.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isFa) "سلام $firstName، به پرامپت‌یار خوش آمدید" else "Welcome back, $firstName",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.brandTagline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PromptYarTheme.colors.textSecondary
                            )
                        }

                        OutlinedTextField(
                            value = quickIdea,
                            onValueChange = { quickIdea = it },
                            placeholder = { Text(strings.dashboardIdeaPlaceholder) },
                            trailingIcon = {
                                VoiceInputButton(
                                    isPersian = isFa,
                                    onResult = { spoken ->
                                        quickIdea = if (quickIdea.isBlank()) spoken else "${quickIdea.trimEnd()} $spoken"
                                    },
                                    onStatusMessage = onToast,
                                    testTag = "dashboard_voice_dictation_button"
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_idea_input")
                        )

                        Button(
                            onClick = { onStartPromptWithIdea(quickIdea.trim(), null) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandPurple,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("dashboard_create_prompt_cta")
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.createProfessionalPrompt, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Studio Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    label = strings.projectsTitle,
                    value = formatDashboardNumber(projects.size, isFa),
                    accent = BrandPurple,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(NavDestination.PROJECTS) }
                )
                SummaryMetricCard(
                    label = strings.libraryTitle,
                    value = formatDashboardNumber(prompts.size, isFa),
                    accent = BrandAiBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(NavDestination.LIBRARY) }
                )
                SummaryMetricCard(
                    label = strings.contextTitle,
                    value = formatDashboardNumber(contextProfileCount, isFa),
                    accent = BrandMint,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(NavDestination.CONTEXT) }
                )
            }

            // Categorized Template Shortcuts (Coding, Marketing, Creative Writing, Design, AI & Research)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = strings.dashboardBrowseCategories,
                    actionLabel = if (isFa) "همه قالب‌ها" else "All templates",
                    onAction = { onNavigate(NavDestination.TEMPLATES) }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TemplateCategory.entries.forEach { category ->
                        val count = categoryCounts[category] ?: 0
                        CategoryShortcutCard(
                            category = category,
                            count = count,
                            isPersian = isFa,
                            onClick = { onOpenTemplateCategory(category) }
                        )
                    }
                }
            }

            if (isWide) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RecentPromptsSection(prompts, onOpenPrompt) { onNavigate(NavDestination.LIBRARY) }
                        FavoriteTemplatesSection(onUseTemplate) { onNavigate(NavDestination.TEMPLATES) }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RecentProjectsSection(projects, onOpenProjectInLibrary) { onNavigate(NavDestination.PROJECTS) }
                        QuickActionsSection(onNavigate)
                    }
                }
            } else {
                RecentPromptsSection(prompts, onOpenPrompt) { onNavigate(NavDestination.LIBRARY) }
                RecentProjectsSection(projects, onOpenProjectInLibrary) { onNavigate(NavDestination.PROJECTS) }
                FavoriteTemplatesSection(onUseTemplate) { onNavigate(NavDestination.TEMPLATES) }
                QuickActionsSection(onNavigate)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryShortcutCard(
    category: TemplateCategory,
    count: Int,
    isPersian: Boolean,
    onClick: () -> Unit
) {
    val bg = dashboardCategoryContainer(category)
    val tint = dashboardCategoryTint(category)

    StudioCard(
        onClick = onClick,
        contentPadding = 14,
        modifier = Modifier
            .width(156.dp)
            .testTag("dashboard_category_${category.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
            ) {
                Icon(
                    imageVector = dashboardCategoryIcon(category),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            StatusPill(
                text = formatDashboardNumber(count, isPersian),
                containerColor = bg,
                contentColor = tint
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isPersian) category.labelFa else category.labelEn,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (isPersian) category.subtitleFa else category.subtitleEn,
            style = MaterialTheme.typography.bodySmall,
            color = PromptYarTheme.colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    StudioCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = 12
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PromptYarTheme.colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RecentPromptsSection(
    prompts: List<PromptRecord>,
    onOpenPrompt: (PromptRecord) -> Unit,
    onViewAll: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = strings.recentPrompts,
            actionLabel = if (isFa) "مشاهده همه" else "See all",
            onAction = onViewAll
        )
        if (prompts.isEmpty()) {
            StudioCard {
                Text(strings.emptyPrompts, style = MaterialTheme.typography.bodySmall, color = PromptYarTheme.colors.textSecondary)
            }
        } else {
            prompts.take(3).forEach { prompt ->
                StudioCard(onClick = { onOpenPrompt(prompt) }, contentPadding = 14) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prompt.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${PromptyarRegistry.toolById(prompt.destinationToolId).name} · v${prompt.activeVersionNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PromptYarTheme.colors.textSecondary
                            )
                        }
                        QualityScoreBadge(score = prompt.qualityScore.toInt())
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentProjectsSection(
    projects: List<Project>,
    onOpenProject: (String) -> Unit,
    onViewAll: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = strings.recentProjects,
            actionLabel = if (isFa) "مدیریت" else "Manage",
            onAction = onViewAll
        )
        if (projects.isEmpty()) {
            StudioCard {
                Text(strings.emptyProjects, style = MaterialTheme.typography.bodySmall, color = PromptYarTheme.colors.textSecondary)
            }
        } else {
            projects.take(3).forEach { project ->
                StudioCard(onClick = { onOpenProject(project.id) }, contentPadding = 14) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(project.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (isFa) "${formatDashboardNumber(project.promptCount.toInt(), true)} پرامپت" else "${project.promptCount} prompts",
                                style = MaterialTheme.typography.bodySmall,
                                color = PromptYarTheme.colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteTemplatesSection(
    onUseTemplate: (StarterTemplate) -> Unit,
    onViewAll: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val spotlight = remember {
        listOfNotNull(
            PromptyarRegistry.starterTemplates.firstOrNull { it.category == TemplateCategory.CODING },
            PromptyarRegistry.starterTemplates.firstOrNull { it.category == TemplateCategory.MARKETING },
            PromptyarRegistry.starterTemplates.firstOrNull { it.category == TemplateCategory.CREATIVE_WRITING }
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = strings.favoriteTemplates,
            actionLabel = if (isFa) "همه قالب‌ها" else "All templates",
            onAction = onViewAll
        )
        spotlight.forEach { tpl ->
            StudioCard(onClick = { onUseTemplate(tpl) }, contentPadding = 14) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(if (isFa) tpl.titleFa else tpl.titleEn, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isFa) tpl.descriptionFa else tpl.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = PromptYarTheme.colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = if (isFa) tpl.category.labelFa else tpl.category.labelEn,
                        containerColor = dashboardCategoryContainer(tpl.category),
                        contentColor = dashboardCategoryTint(tpl.category)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsSection(onNavigate: (NavDestination) -> Unit) {
    val strings = appStrings()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(strings.quickActions, style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioCard(onClick = { onNavigate(NavDestination.EXPERTS) }, modifier = Modifier.weight(1f), contentPadding = 12) {
                Icon(Icons.Outlined.Groups, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(if (strings.isPersian) "متخصصان" else "AI Experts", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            StudioCard(onClick = { onNavigate(NavDestination.CONTEXT) }, modifier = Modifier.weight(1f), contentPadding = 12) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = BrandMint, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.contextTitle, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            StudioCard(onClick = { onNavigate(NavDestination.TEMPLATES) }, modifier = Modifier.weight(1f), contentPadding = 12) {
                Icon(Icons.Outlined.ViewCarousel, contentDescription = null, tint = BrandAiBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.templatesTitle, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

private fun dashboardCategoryIcon(category: TemplateCategory): ImageVector = when (category) {
    TemplateCategory.CODING -> Icons.Outlined.Code
    TemplateCategory.MARKETING -> Icons.Outlined.Campaign
    TemplateCategory.CREATIVE_WRITING -> Icons.Outlined.AutoStories
    TemplateCategory.DESIGN_VISUAL -> Icons.Outlined.Palette
    TemplateCategory.AI_RESEARCH -> Icons.Outlined.Psychology
}

@Composable
private fun dashboardCategoryContainer(category: TemplateCategory): Color = when (category) {
    TemplateCategory.CODING -> PromptYarTheme.colors.aiBlueContainer
    TemplateCategory.MARKETING -> PromptYarTheme.colors.amberContainer
    TemplateCategory.CREATIVE_WRITING -> MaterialTheme.colorScheme.primaryContainer
    TemplateCategory.DESIGN_VISUAL -> PromptYarTheme.colors.mintContainer
    TemplateCategory.AI_RESEARCH -> PromptYarTheme.colors.surfaceSubtle
}

@Composable
private fun dashboardCategoryTint(category: TemplateCategory): Color = when (category) {
    TemplateCategory.CODING -> PromptYarTheme.colors.aiBlue
    TemplateCategory.MARKETING -> PromptYarTheme.colors.amber
    TemplateCategory.CREATIVE_WRITING -> MaterialTheme.colorScheme.primary
    TemplateCategory.DESIGN_VISUAL -> PromptYarTheme.colors.mint
    TemplateCategory.AI_RESEARCH -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun formatDashboardNumber(number: Int, isPersian: Boolean): String {
    val raw = number.toString()
    if (!isPersian) return raw
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(persianDigits[ch - '0']) else append(ch)
        }
    }
}
