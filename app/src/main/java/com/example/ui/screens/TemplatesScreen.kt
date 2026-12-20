package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.CustomizedTemplateDraft
import com.example.domain.model.DetailLevel
import com.example.domain.model.OutputLanguage
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.StarterTemplate
import com.example.domain.model.TemplateCatalog
import com.example.domain.model.TemplateCategory
import com.example.domain.model.TemplatePlaceholderHelper
import com.example.domain.model.UiState
import com.example.domain.model.UserTemplate
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemplatesScreen(
    userTemplatesState: UiState<List<UserTemplate>>,
    workspaceViewModel: WorkspaceViewModel,
    onUseStarter: (StarterTemplate) -> Unit,
    onUseCustom: (UserTemplate) -> Unit,
    onLoadCustomized: (CustomizedTemplateDraft) -> Unit = {},
    initialCategory: TemplateCategory? = null
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var editingTemplate by remember { mutableStateOf<UserTemplate?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<UserTemplate?>(null) }
    var customizeTarget by remember { mutableStateOf<TemplateSheetTarget?>(null) }

    val customTemplates = (userTemplatesState as? UiState.Success)?.data.orEmpty()
    val allStarter = PromptyarRegistry.starterTemplates

    val categoryCounts = remember(allStarter, customTemplates) {
        TemplateCatalog.countsByCategory(allStarter, customTemplates)
    }
    val totalCount = allStarter.size + customTemplates.size

    val filteredCustom = remember(customTemplates, query, selectedCategory) {
        customTemplates.filter { tpl ->
            (selectedCategory == null || TemplateCatalog.categoryOf(tpl) == selectedCategory) &&
                TemplateCatalog.matchesCustom(tpl, query)
        }
    }

    val filteredStarter = remember(allStarter, query, selectedCategory) {
        allStarter.filter { tpl ->
            (selectedCategory == null || tpl.category == selectedCategory) &&
                TemplateCatalog.matchesStarter(tpl, query)
        }
    }

    val groupedStarter = remember(filteredStarter) {
        TemplateCategory.entries.mapNotNull { cat ->
            val items = filteredStarter.filter { it.category == cat }
            if (items.isEmpty()) null else cat to items
        }
    }

    val showGroupedSections = selectedCategory == null && query.isBlank()
    val hasNoMatches = filteredCustom.isEmpty() && filteredStarter.isEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.templatesTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        StatusPill(
                            text = formatTemplateCount(totalCount, isFa),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = strings.templatesSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        editingTemplate = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("new_template_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.newTemplate, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("templates_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable Category Filter Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = {
                        Text(
                            text = "${strings.templatesAllCategory} (${formatTemplateCount(totalCount, isFa)})",
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("template_category_chip_all")
                )

                TemplateCategory.entries.forEach { cat ->
                    val count = categoryCounts[cat] ?: 0
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = if (isSelected) null else cat },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        },
                        label = {
                            Text(
                                text = "${if (isFa) cat.labelFa else cat.labelEn} (${formatTemplateCount(count, isFa)})",
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = categoryContainerColor(cat),
                            selectedLabelColor = categoryTintColor(cat),
                            selectedLeadingIconColor = categoryTintColor(cat)
                        ),
                        modifier = Modifier.testTag("template_category_chip_${cat.id}")
                    )
                }
            }
        }

        // Empty Search / Filter State
        if (hasNoMatches) {
            item {
                StudioCard(containerColor = PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.6f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = PromptYarTheme.colors.textSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = strings.templatesNoMatchesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = strings.templatesNoMatchesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = PromptYarTheme.colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                query = ""
                                selectedCategory = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(strings.templatesResetFilters)
                        }
                    }
                }
            }
        }

        // User's Custom Templates Section
        if (filteredCustom.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.templatesMyTemplatesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(
                        text = formatTemplateCount(filteredCustom.size, isFa),
                        containerColor = PromptYarTheme.colors.mintContainer,
                        contentColor = PromptYarTheme.colors.mint
                    )
                }
            }
            items(filteredCustom, key = { "custom_${it.id}" }) { tpl ->
                CustomTemplateCard(
                    template = tpl,
                    onCustomize = {
                        customizeTarget = TemplateSheetTarget(
                            id = "custom_${tpl.id}",
                            title = tpl.title,
                            description = tpl.description,
                            baseText = tpl.templateText,
                            category = TemplateCatalog.categoryOf(tpl),
                            domainId = tpl.domainId,
                            subcategoryId = tpl.subcategoryId,
                            destinationToolId = tpl.destinationToolId,
                            detailLevel = DetailLevel.fromCode(tpl.detailLevel),
                            outputLanguage = OutputLanguage.fromCode(tpl.outputLanguage),
                            tags = tpl.tags
                        )
                    },
                    onQuickLoad = { onUseCustom(tpl) },
                    onToggleFavorite = { workspaceViewModel.toggleTemplateFavorite(tpl) },
                    onEdit = {
                        editingTemplate = tpl
                        showEditor = true
                    },
                    onDelete = { deleteTarget = tpl }
                )
            }
        }

        // Curated Templates (Grouped by Category or Flat Filtered List)
        if (showGroupedSections) {
            groupedStarter.forEach { (category, templates) ->
                item(key = "header_${category.id}") {
                    CategorySectionHeader(
                        category = category,
                        count = templates.size,
                        isPersian = isFa
                    )
                }
                items(templates, key = { it.id }) { tpl ->
                    StarterTemplateCard(
                        template = tpl,
                        isPersian = isFa,
                        onCustomize = {
                            customizeTarget = TemplateSheetTarget(
                                id = tpl.id,
                                title = if (isFa) tpl.titleFa else tpl.titleEn,
                                description = if (isFa) tpl.descriptionFa else tpl.descriptionEn,
                                baseText = if (isFa) tpl.templateTextFa else tpl.templateTextEn,
                                category = tpl.category,
                                domainId = tpl.domainId,
                                subcategoryId = tpl.subcategoryId,
                                destinationToolId = tpl.destinationToolId,
                                detailLevel = tpl.detailLevel,
                                outputLanguage = tpl.outputLanguage,
                                tags = tpl.tags
                            )
                        },
                        onQuickLoad = { onUseStarter(tpl) },
                        onClone = {
                            workspaceViewModel.saveUserTemplate(
                                existingId = null,
                                title = if (isFa) tpl.titleFa else tpl.titleEn,
                                description = if (isFa) tpl.descriptionFa else tpl.descriptionEn,
                                domainId = tpl.domainId,
                                subcategoryId = tpl.subcategoryId,
                                destinationToolId = tpl.destinationToolId,
                                detailLevel = tpl.detailLevel,
                                outputLanguage = tpl.outputLanguage,
                                templateText = if (isFa) tpl.templateTextFa else tpl.templateTextEn,
                                tags = tpl.tags
                            )
                            workspaceViewModel.postToast(strings.templatesCopiedToLibrary)
                        }
                    )
                }
            }
        } else if (filteredStarter.isNotEmpty()) {
            item {
                val activeCat = selectedCategory
                if (activeCat != null) {
                    CategorySectionHeader(
                        category = activeCat,
                        count = filteredStarter.size,
                        isPersian = isFa
                    )
                } else {
                    Text(
                        text = strings.curatedBadge,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            items(filteredStarter, key = { it.id }) { tpl ->
                StarterTemplateCard(
                    template = tpl,
                    isPersian = isFa,
                    onCustomize = {
                        customizeTarget = TemplateSheetTarget(
                            id = tpl.id,
                            title = if (isFa) tpl.titleFa else tpl.titleEn,
                            description = if (isFa) tpl.descriptionFa else tpl.descriptionEn,
                            baseText = if (isFa) tpl.templateTextFa else tpl.templateTextEn,
                            category = tpl.category,
                            domainId = tpl.domainId,
                            subcategoryId = tpl.subcategoryId,
                            destinationToolId = tpl.destinationToolId,
                            detailLevel = tpl.detailLevel,
                            outputLanguage = tpl.outputLanguage,
                            tags = tpl.tags
                        )
                    },
                    onQuickLoad = { onUseStarter(tpl) },
                    onClone = {
                        workspaceViewModel.saveUserTemplate(
                            existingId = null,
                            title = if (isFa) tpl.titleFa else tpl.titleEn,
                            description = if (isFa) tpl.descriptionFa else tpl.descriptionEn,
                            domainId = tpl.domainId,
                            subcategoryId = tpl.subcategoryId,
                            destinationToolId = tpl.destinationToolId,
                            detailLevel = tpl.detailLevel,
                            outputLanguage = tpl.outputLanguage,
                            templateText = if (isFa) tpl.templateTextFa else tpl.templateTextEn,
                            tags = tpl.tags
                        )
                        workspaceViewModel.postToast(strings.templatesCopiedToLibrary)
                    }
                )
            }
        }
    }

    customizeTarget?.let { target ->
        TemplateCustomizeSheet(
            target = target,
            onLoadInStudio = { draft ->
                customizeTarget = null
                onLoadCustomized(draft)
            },
            onSaveCustomCopy = { draft ->
                workspaceViewModel.saveUserTemplate(
                    existingId = null,
                    title = draft.title,
                    description = draft.description,
                    domainId = draft.domainId,
                    subcategoryId = draft.subcategoryId,
                    destinationToolId = draft.destinationToolId,
                    detailLevel = draft.detailLevel,
                    outputLanguage = draft.outputLanguage,
                    templateText = draft.customizedText,
                    tags = draft.tags
                )
                workspaceViewModel.postToast(strings.templatesCopiedToLibrary)
                customizeTarget = null
            },
            onDismiss = { customizeTarget = null }
        )
    }

    if (showEditor) {
        TemplateEditorDialog(
            initial = editingTemplate,
            onSave = { title, desc, domainId, toolId, text ->
                val d = PromptyarRegistry.domainById(domainId)
                workspaceViewModel.saveUserTemplate(
                    existingId = editingTemplate?.id,
                    title = title,
                    description = desc,
                    domainId = d.id,
                    subcategoryId = d.subcategories.first().id,
                    destinationToolId = toolId,
                    detailLevel = DetailLevel.fromCode(editingTemplate?.detailLevel),
                    outputLanguage = OutputLanguage.fromCode(editingTemplate?.outputLanguage),
                    templateText = text,
                    tags = editingTemplate?.tags ?: listOf(d.id),
                    currentVersion = editingTemplate?.version ?: 1L,
                    favorite = editingTemplate?.favorite ?: false
                )
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.delete,
            message = if (isFa) "قالب «${target.title}» حذف شود؟" else "Delete template '${target.title}'?",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = { workspaceViewModel.deleteUserTemplate(target.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun CategorySectionHeader(
    category: TemplateCategory,
    count: Int,
    isPersian: Boolean
) {
    val bg = categoryContainerColor(category)
    val tint = categoryTintColor(category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg)
        ) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isPersian) category.labelFa else category.labelEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    text = formatTemplateCount(count, isPersian),
                    containerColor = bg,
                    contentColor = tint
                )
            }
            Text(
                text = if (isPersian) category.subtitleFa else category.subtitleEn,
                style = MaterialTheme.typography.bodySmall,
                color = PromptYarTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarterTemplateCard(
    template: StarterTemplate,
    isPersian: Boolean,
    onCustomize: () -> Unit,
    onQuickLoad: () -> Unit,
    onClone: () -> Unit
) {
    val strings = appStrings()
    val tool = PromptyarRegistry.toolById(template.destinationToolId)
    val text = if (isPersian) template.templateTextFa else template.templateTextEn
    val placeholderCount = remember(template.id, isPersian) {
        TemplatePlaceholderHelper.extractPlaceholders(text).size
    }

    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCustomize() }
            .testTag("starter_template_card_${template.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    text = if (isPersian) template.category.labelFa else template.category.labelEn,
                    containerColor = categoryContainerColor(template.category),
                    contentColor = categoryTintColor(template.category)
                )
                StatusPill(
                    text = tool.name,
                    containerColor = PromptYarTheme.colors.surfaceSubtle,
                    contentColor = PromptYarTheme.colors.textSecondary
                )
                if (placeholderCount > 0) {
                    StatusPill(
                        text = "${formatTemplateCount(placeholderCount, isPersian)} ${strings.templatesPlaceholderHint}",
                        containerColor = PromptYarTheme.colors.aiBlueContainer,
                        contentColor = PromptYarTheme.colors.aiBlue
                    )
                }
            }
            IconButton(
                onClick = onClone,
                modifier = Modifier.testTag("template_clone_${template.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = strings.templatesSaveCopyAction,
                    tint = PromptYarTheme.colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isPersian) template.titleFa else template.titleEn,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isPersian) template.descriptionFa else template.descriptionEn,
            style = MaterialTheme.typography.bodySmall,
            color = PromptYarTheme.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCustomize,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("template_customize_${template.id}")
            ) {
                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.templatesCustomizeAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onQuickLoad,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("template_quick_load_${template.id}")
            ) {
                Text(strings.templatesQuickLoadAction, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomTemplateCard(
    template: UserTemplate,
    onCustomize: () -> Unit,
    onQuickLoad: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val category = TemplateCatalog.categoryOf(template)
    val tool = PromptyarRegistry.toolById(template.destinationToolId)

    StudioCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCustomize() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = "${strings.customBadge} · v${template.version}",
                        containerColor = PromptYarTheme.colors.mintContainer,
                        contentColor = PromptYarTheme.colors.mint
                    )
                    StatusPill(
                        text = if (isFa) category.labelFa else category.labelEn,
                        containerColor = categoryContainerColor(category),
                        contentColor = categoryTintColor(category)
                    )
                    StatusPill(
                        text = tool.name,
                        containerColor = PromptYarTheme.colors.surfaceSubtle,
                        contentColor = PromptYarTheme.colors.textSecondary
                    )
                }
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = template.templateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = PromptYarTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (template.favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (template.favorite) PromptYarTheme.colors.amber else PromptYarTheme.colors.textSecondary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.editAction)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.delete, tint = PromptYarTheme.colors.danger)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCustomize,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.templatesCustomizeAction, maxLines = 1)
            }
            OutlinedButton(
                onClick = onQuickLoad,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.templatesQuickLoadAction, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateEditorDialog(
    initial: UserTemplate?,
    onSave: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var domainId by remember { mutableStateOf(initial?.domainId ?: "software") }
    var toolId by remember { mutableStateOf(initial?.destinationToolId ?: "gemini") }
    var text by remember { mutableStateOf(initial?.templateText.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.newTemplate else strings.editAction) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isFa) "عنوان" else "Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(if (isFa) "توضیح" else "Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = strings.domainLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PromptyarRegistry.domains.forEach { d ->
                        FilterChip(
                            selected = domainId == d.id,
                            onClick = { domainId = d.id },
                            label = { Text(if (isFa) d.nameFa else d.nameEn, maxLines = 1) }
                        )
                    }
                }
                Text(
                    text = strings.destinationToolLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PromptyarRegistry.destinationTools.forEach { t ->
                        FilterChip(
                            selected = toolId == t.id,
                            onClick = { toolId = t.id },
                            label = { Text(t.name, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(if (isFa) "متن قالب (برای متغیر از [نام] استفاده کنید)" else "Template body (use [name] for placeholders)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
        confirmButton = {
            Button(
                onClick = { onSave(title, desc, domainId, toolId, text) },
                enabled = title.isNotBlank() && text.isNotBlank()
            ) {
                Text(strings.save)
            }
        }
    )
}

private fun categoryIcon(category: TemplateCategory): ImageVector = when (category) {
    TemplateCategory.CODING -> Icons.Outlined.Code
    TemplateCategory.MARKETING -> Icons.Outlined.Campaign
    TemplateCategory.CREATIVE_WRITING -> Icons.Outlined.AutoStories
    TemplateCategory.DESIGN_VISUAL -> Icons.Outlined.Palette
    TemplateCategory.AI_RESEARCH -> Icons.Outlined.Psychology
}

@Composable
private fun categoryContainerColor(category: TemplateCategory): Color = when (category) {
    TemplateCategory.CODING -> PromptYarTheme.colors.aiBlueContainer
    TemplateCategory.MARKETING -> PromptYarTheme.colors.amberContainer
    TemplateCategory.CREATIVE_WRITING -> MaterialTheme.colorScheme.primaryContainer
    TemplateCategory.DESIGN_VISUAL -> PromptYarTheme.colors.mintContainer
    TemplateCategory.AI_RESEARCH -> PromptYarTheme.colors.surfaceSubtle
}

@Composable
private fun categoryTintColor(category: TemplateCategory): Color = when (category) {
    TemplateCategory.CODING -> PromptYarTheme.colors.aiBlue
    TemplateCategory.MARKETING -> PromptYarTheme.colors.amber
    TemplateCategory.CREATIVE_WRITING -> MaterialTheme.colorScheme.primary
    TemplateCategory.DESIGN_VISUAL -> PromptYarTheme.colors.mint
    TemplateCategory.AI_RESEARCH -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun formatTemplateCount(count: Int, isPersian: Boolean): String {
    val raw = count.toString()
    if (!isPersian) return raw
    val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(persianDigits[ch - '0']) else append(ch)
        }
    }
}
