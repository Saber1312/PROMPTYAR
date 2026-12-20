package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.Project
import com.example.domain.model.PromptRecord
import com.example.domain.model.PromptTagHelper
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.UiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.QualityScoreBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    promptsState: UiState<List<PromptRecord>>,
    projects: List<Project>,
    initialProjectFilterId: String?,
    workspaceViewModel: WorkspaceViewModel,
    onOpenPrompt: (PromptRecord) -> Unit,
    onOpenStudio: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var selectedDomain by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var selectedProjectId by remember(initialProjectFilterId) { mutableStateOf(initialProjectFilterId) }
    var deleteTarget by remember { mutableStateOf<PromptRecord?>(null) }
    var tagEditorTarget by remember { mutableStateOf<PromptRecord?>(null) }

    val prompts = (promptsState as? UiState.Success)?.data.orEmpty()
    val favoritesCount = remember(prompts) { prompts.count { it.favorite } }
    val allTags = remember(prompts) { PromptTagHelper.collectUniqueTags(prompts) }

    val filtered = remember(prompts, query, favoritesOnly, selectedDomain, selectedTag, selectedProjectId) {
        prompts.filter { p ->
            (!favoritesOnly || p.favorite) &&
                (selectedDomain == null || p.domainId == selectedDomain) &&
                (selectedProjectId == null || p.projectId == selectedProjectId) &&
                (selectedTag == null || p.tags.any { it.equals(selectedTag, ignoreCase = true) }) &&
                PromptTagHelper.matchesPromptQuery(p, query)
        }
    }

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
                Text(strings.libraryTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                when (promptsState) {
                    is UiState.Loading -> StatusPill(
                        text = if (isFa) "در حال همگام‌سازی…" else "Syncing…",
                        containerColor = PromptYarTheme.colors.aiBlueContainer,
                        contentColor = PromptYarTheme.colors.aiBlue
                    )
                    is UiState.Error -> StatusPill(
                        text = if (isFa) "خطای همگام‌سازی" else "Sync Error",
                        containerColor = PromptYarTheme.colors.dangerContainer,
                        contentColor = PromptYarTheme.colors.danger
                    )
                    is UiState.Success -> StatusPill(
                        text = if (isFa) "ابری · ${prompts.size} پرامپت" else "Cloud Live · ${prompts.size}",
                        containerColor = PromptYarTheme.colors.mintContainer,
                        contentColor = PromptYarTheme.colors.mint
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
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
                    .testTag("library_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Quick Filter Row: Favorites + Project + All 10 Domains
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    leadingIcon = {
                        Icon(
                            imageVector = if (favoritesOnly) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    },
                    label = {
                        Text(if (isFa) "محبوب‌ها ($favoritesCount)" else "Favorites ($favoritesCount)", maxLines = 1)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PromptYarTheme.colors.amberContainer,
                        selectedLabelColor = PromptYarTheme.colors.amber,
                        selectedLeadingIconColor = PromptYarTheme.colors.amber
                    ),
                    modifier = Modifier.testTag("library_favorites_chip")
                )
                if (selectedProjectId != null) {
                    val projName = projects.firstOrNull { it.id == selectedProjectId }?.name
                        ?: if (isFa) "پروژه" else "Project"
                    FilterChip(
                        selected = true,
                        onClick = { selectedProjectId = null },
                        label = { Text("$projName ✕", maxLines = 1) }
                    )
                }
                PromptyarRegistry.domains.forEach { domain ->
                    FilterChip(
                        selected = selectedDomain == domain.id,
                        onClick = { selectedDomain = if (selectedDomain == domain.id) null else domain.id },
                        label = { Text(if (isFa) domain.nameFa else domain.nameEn, maxLines = 1) }
                    )
                }
            }

            // Custom Tag Quick Filters
            if (allTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    allTags.forEach { tag ->
                        val active = selectedTag.equals(tag, ignoreCase = true)
                        FilterChip(
                            selected = active,
                            onClick = { selectedTag = if (active) null else tag },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Label,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            },
                            label = { Text("#$tag", maxLines = 1) },
                            modifier = Modifier.testTag("library_tag_chip_$tag")
                        )
                    }
                }
            }
        }

        when (promptsState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
            is UiState.Error -> item {
                ErrorBanner(
                    message = promptsState.message,
                    onRetry = { workspaceViewModel.retrySync() }
                )
            }
            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        val hasFilters = query.isNotBlank() || favoritesOnly || selectedDomain != null || selectedTag != null || selectedProjectId != null
                        EmptyStateCard(
                            icon = Icons.Outlined.AutoAwesomeMosaic,
                            title = if (hasFilters) strings.templatesNoMatchesTitle else strings.libraryTitle,
                            message = if (hasFilters) {
                                if (isFa) "فیلترها را پاک کنید تا همه پرامپت‌های ذخیره‌شده نمایش داده شوند."
                                else "Clear active filters to see all saved prompts."
                            } else strings.emptyPrompts,
                            actionLabel = if (hasFilters) strings.templatesResetFilters else strings.createProfessionalPrompt,
                            onAction = {
                                if (hasFilters) {
                                    query = ""
                                    favoritesOnly = false
                                    selectedDomain = null
                                    selectedTag = null
                                    selectedProjectId = null
                                } else {
                                    onOpenStudio()
                                }
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { prompt ->
                        val domain = PromptyarRegistry.domainById(prompt.domainId)
                        val tool = PromptyarRegistry.toolById(prompt.destinationToolId)
                        StudioCard(onClick = { onOpenPrompt(prompt) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        text = prompt.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = prompt.rawIdea,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PromptYarTheme.colors.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        StatusPill(
                                            text = if (isFa) domain.nameFa else domain.nameEn,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                        StatusPill(
                                            text = "${tool.name} · v${prompt.activeVersionNumber}",
                                            containerColor = PromptYarTheme.colors.surfaceSubtle,
                                            contentColor = PromptYarTheme.colors.textSecondary
                                        )
                                        QualityScoreBadge(score = prompt.qualityScore.toInt())
                                    }
                                    if (prompt.tags.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            prompt.tags.forEach { tag ->
                                                StatusPill(
                                                    text = "#$tag",
                                                    containerColor = PromptYarTheme.colors.aiBlueContainer,
                                                    contentColor = PromptYarTheme.colors.aiBlue
                                                )
                                            }
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row {
                                        IconButton(onClick = { workspaceViewModel.togglePromptFavorite(prompt) }) {
                                            Icon(
                                                imageVector = if (prompt.favorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                                contentDescription = if (isFa) "علاقه‌مندی" else "Favorite",
                                                tint = if (prompt.favorite) PromptYarTheme.colors.amber else PromptYarTheme.colors.textSecondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { tagEditorTarget = prompt },
                                            modifier = Modifier.testTag("library_edit_tags_${prompt.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Label,
                                                contentDescription = strings.editTagsTitle,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { deleteTarget = prompt }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = strings.delete,
                                                tint = PromptYarTheme.colors.danger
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

    tagEditorTarget?.let { target ->
        TagEditorDialog(
            initialTags = target.tags,
            existingSuggestions = allTags,
            onSave = { updated ->
                workspaceViewModel.updatePromptTags(target.id, updated)
                tagEditorTarget = null
            },
            onDismiss = { tagEditorTarget = null }
        )
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.delete,
            message = if (isFa) "پرامپت «${target.title}» و نسخه‌هایش حذف شوند؟" else "Delete '${target.title}' and all its versions?",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = { workspaceViewModel.deletePrompt(target.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagEditorDialog(
    initialTags: List<String>,
    existingSuggestions: List<String>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var inputText by remember(initialTags) { mutableStateOf(initialTags.joinToString(", ")) }
    val parsedTags = remember(inputText) { PromptTagHelper.parseInput(inputText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editTagsTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.editTagsHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = PromptYarTheme.colors.textSecondary
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text(strings.tagsLabel) },
                    singleLine = false,
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_tags_editor_input")
                )
                if (existingSuggestions.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        existingSuggestions.take(10).forEach { suggestion ->
                            val selected = parsedTags.any { it.equals(suggestion, ignoreCase = true) }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    val next = if (selected) {
                                        parsedTags.filterNot { it.equals(suggestion, ignoreCase = true) }
                                    } else {
                                        PromptTagHelper.normalize(parsedTags + suggestion)
                                    }
                                    inputText = next.joinToString(", ")
                                },
                                label = { Text("#$suggestion", maxLines = 1) }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
        confirmButton = {
            Button(
                onClick = { onSave(parsedTags) },
                modifier = Modifier.testTag("library_tags_save_button")
            ) {
                Text(strings.save)
            }
        }
    )
}
