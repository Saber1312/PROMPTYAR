package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.ContextProfile
import com.example.domain.model.Project
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.UiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.WorkspaceViewModel

@Composable
fun ProjectsScreen(
    projectsState: UiState<List<Project>>,
    contextProfiles: List<ContextProfile>,
    workspaceViewModel: WorkspaceViewModel,
    onOpenProjectInLibrary: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var query by remember { mutableStateOf("") }
    var editingProject by remember { mutableStateOf<Project?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Project?>(null) }

    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(projects, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) projects
        else projects.filter { it.name.lowercase().contains(q) || it.description.lowercase().contains(q) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.projectsTitle, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        editingProject = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp).testTag("new_project_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.newProject)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        when (projectsState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
            is UiState.Error -> item { ErrorBanner(message = projectsState.message) }
            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.Folder,
                            title = strings.projectsTitle,
                            message = strings.emptyProjects,
                            actionLabel = strings.newProject,
                            onAction = {
                                editingProject = null
                                showEditor = true
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { project ->
                        val domain = PromptyarRegistry.domainById(project.primaryDomainId)
                        val tool = PromptyarRegistry.toolById(project.defaultToolId)
                        StudioCard(
                            onClick = { onOpenProjectInLibrary(project.id) },
                            borderColor = if (project.pinned) MaterialTheme.colorScheme.primary else PromptYarTheme.colors.border
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(project.name, style = MaterialTheme.typography.titleMedium)
                                    if (project.description.isNotBlank()) {
                                        Text(
                                            text = project.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PromptYarTheme.colors.textSecondary
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = if (isFa) domain.nameFa else domain.nameEn,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                        StatusPill(
                                            text = tool.name,
                                            containerColor = PromptYarTheme.colors.aiBlueContainer,
                                            contentColor = PromptYarTheme.colors.aiBlue
                                        )
                                        StatusPill(
                                            text = "${project.promptCount} prompts",
                                            containerColor = PromptYarTheme.colors.surfaceSubtle,
                                            contentColor = PromptYarTheme.colors.textSecondary
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { workspaceViewModel.toggleProjectPinned(project) }) {
                                        Icon(
                                            Icons.Outlined.PushPin,
                                            contentDescription = "Pin project",
                                            tint = if (project.pinned) MaterialTheme.colorScheme.primary else PromptYarTheme.colors.textSecondary
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingProject = project
                                        showEditor = true
                                    }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit project")
                                    }
                                    IconButton(onClick = { deleteTarget = project }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete project", tint = PromptYarTheme.colors.danger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showEditor) {
        ProjectEditorDialog(
            initial = editingProject,
            contextProfiles = contextProfiles.filter { !it.archived },
            onSave = { name, desc, domainId, toolId, profileId ->
                workspaceViewModel.saveProject(
                    existingId = editingProject?.id,
                    name = name,
                    description = desc,
                    primaryDomainId = domainId,
                    defaultToolId = toolId,
                    defaultContextProfileId = profileId,
                    pinned = editingProject?.pinned ?: false
                )
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    deleteTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.delete,
            message = if (isFa) "پروژه «${target.name}» حذف شود؟" else "Delete project '${target.name}'?",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = { workspaceViewModel.deleteProject(target.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectEditorDialog(
    initial: Project?,
    contextProfiles: List<ContextProfile>,
    onSave: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var domainId by remember { mutableStateOf(initial?.primaryDomainId ?: "software") }
    var toolId by remember { mutableStateOf(initial?.defaultToolId ?: "gemini") }
    var profileId by remember { mutableStateOf(initial?.defaultContextProfileId.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.newProject else strings.editAction) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (strings.isPersian) "نام پروژه" else "Project name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (strings.isPersian) "توضیح" else "Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.domainLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PromptyarRegistry.domains.take(6).forEach { d ->
                        FilterChip(
                            selected = domainId == d.id,
                            onClick = { domainId = d.id },
                            label = { Text(if (strings.isPersian) d.nameFa else d.nameEn, maxLines = 1) }
                        )
                    }
                }
                Text(strings.destinationToolLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PromptyarRegistry.destinationTools.take(6).forEach { t ->
                        FilterChip(
                            selected = toolId == t.id,
                            onClick = { toolId = t.id },
                            label = { Text(t.name, maxLines = 1) }
                        )
                    }
                }
                if (contextProfiles.isNotEmpty()) {
                    Text(strings.contextProfileOptional, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = profileId.isBlank(),
                            onClick = { profileId = "" },
                            label = { Text(strings.noneSelected) }
                        )
                        contextProfiles.forEach { p ->
                            FilterChip(
                                selected = profileId == p.id,
                                onClick = { profileId = p.id },
                                label = { Text(p.name, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
        confirmButton = {
            Button(onClick = { onSave(name, description, domainId, toolId, profileId) }, enabled = name.isNotBlank()) {
                Text(strings.save)
            }
        }
    )
}
