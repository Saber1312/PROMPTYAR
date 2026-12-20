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
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.ContextItem
import com.example.domain.model.ContextItemType
import com.example.domain.model.ContextProfile
import com.example.domain.model.UiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContextScreen(
    profilesState: UiState<List<ContextProfile>>,
    itemsState: UiState<List<ContextItem>>,
    workspaceViewModel: WorkspaceViewModel
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var selectedProfileId by remember { mutableStateOf<String?>(null) }
    var showArchived by remember { mutableStateOf(false) }

    var editingProfile by remember { mutableStateOf<ContextProfile?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ContextItem?>(null) }
    var showItemDialog by remember { mutableStateOf(false) }
    var deleteProfileTarget by remember { mutableStateOf<ContextProfile?>(null) }
    var deleteItemTarget by remember { mutableStateOf<ContextItem?>(null) }

    val profiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val items = (itemsState as? UiState.Success)?.data.orEmpty()

    val visibleProfiles = remember(profiles, showArchived) {
        profiles.filter { showArchived || !it.archived }
    }
    val activeProfileId = selectedProfileId?.takeIf { id -> visibleProfiles.any { it.id == id } }
        ?: visibleProfiles.firstOrNull()?.id

    val visibleItems = remember(items, activeProfileId, showArchived) {
        items.filter { it.profileId == activeProfileId && (showArchived || !it.archived) }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.contextTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (isFa) "حافظه قابل استفاده مجدد با تأیید صریح برای هر تولید" else "Consent-based memory profiles injected only after explicit approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PromptYarTheme.colors.textSecondary
                    )
                }
                Button(
                    onClick = {
                        editingProfile = null
                        showProfileDialog = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp).testTag("new_context_profile_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.newProfile)
                }
            }
        }

        if (profilesState is UiState.Error) {
            item { ErrorBanner(message = profilesState.message) }
        } else if (profilesState is UiState.Loading) {
            item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
        } else if (visibleProfiles.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Shield,
                    title = strings.contextTitle,
                    message = strings.emptyContext,
                    actionLabel = strings.newProfile,
                    onAction = {
                        editingProfile = null
                        showProfileDialog = true
                    }
                )
            }
        } else {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    visibleProfiles.forEach { profile ->
                        FilterChip(
                            selected = activeProfileId == profile.id,
                            onClick = { selectedProfileId = profile.id },
                            label = {
                                Text(profile.name + if (profile.archived) " (${strings.archive})" else "")
                            }
                        )
                    }
                    FilterChip(
                        selected = showArchived,
                        onClick = { showArchived = !showArchived },
                        label = { Text(if (isFa) "نمایش بایگانی" else "Show archived") }
                    )
                }
            }

            val currentProfile = visibleProfiles.firstOrNull { it.id == activeProfileId }
            if (currentProfile != null) {
                item {
                    StudioCard(borderColor = PromptYarTheme.colors.mint.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = currentProfile.categoryLabel,
                                    containerColor = PromptYarTheme.colors.mintContainer,
                                    contentColor = PromptYarTheme.colors.mint
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(currentProfile.name, style = MaterialTheme.typography.titleMedium)
                                if (currentProfile.description.isNotBlank()) {
                                    Text(
                                        text = currentProfile.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PromptYarTheme.colors.textSecondary
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    editingProfile = currentProfile
                                    showProfileDialog = true
                                }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit profile")
                                }
                                IconButton(onClick = {
                                    workspaceViewModel.setProfileArchived(currentProfile.id, !currentProfile.archived)
                                }) {
                                    Icon(
                                        if (currentProfile.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                        contentDescription = "Archive toggle"
                                    )
                                }
                                IconButton(onClick = { deleteProfileTarget = currentProfile }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete profile", tint = PromptYarTheme.colors.danger)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                editingItem = null
                                showItemDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("new_context_item_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.newContextItem)
                        }
                    }
                }

                items(visibleItems, key = { it.id }) { item ->
                    val type = ContextItemType.fromCode(item.itemType)
                    StudioCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                StatusPill(
                                    text = if (isFa) type.labelFa else type.labelEn,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                                Text(item.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = item.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PromptYarTheme.colors.textSecondary
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingItem = item
                                    showItemDialog = true
                                }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit item")
                                }
                                IconButton(onClick = {
                                    workspaceViewModel.setContextItemArchived(item.id, !item.archived)
                                }) {
                                    Icon(
                                        if (item.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                        contentDescription = "Archive item"
                                    )
                                }
                                IconButton(onClick = { deleteItemTarget = item }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete item", tint = PromptYarTheme.colors.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showProfileDialog) {
        ProfileEditorDialog(
            initial = editingProfile,
            onSave = { name, cat, desc ->
                workspaceViewModel.saveContextProfile(editingProfile?.id, name, cat, desc, editingProfile?.archived ?: false)
                showProfileDialog = false
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    if (showItemDialog && activeProfileId != null) {
        ContextItemEditorDialog(
            initial = editingItem,
            onSave = { type, label, content ->
                workspaceViewModel.saveContextItem(editingItem?.id, activeProfileId, type, label, content, editingItem?.archived ?: false)
                showItemDialog = false
            },
            onDismiss = { showItemDialog = false }
        )
    }

    deleteProfileTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.delete,
            message = if (isFa) "پروفایل «${target.name}» و تمام موارد آن حذف می‌شوند." else "Delete '${target.name}' and all its items?",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = { workspaceViewModel.deleteContextProfile(target.id) },
            onDismiss = { deleteProfileTarget = null }
        )
    }

    deleteItemTarget?.let { target ->
        ConfirmActionDialog(
            title = strings.delete,
            message = if (isFa) "مورد «${target.label}» حذف شود؟" else "Delete context item '${target.label}'?",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = { workspaceViewModel.deleteContextItem(target.id) },
            onDismiss = { deleteItemTarget = null }
        )
    }
}

@Composable
private fun ProfileEditorDialog(
    initial: ContextProfile?,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var category by remember { mutableStateOf(initial?.categoryLabel ?: if (strings.isPersian) "استودیو" else "Studio") }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.newProfile else strings.editAction) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (strings.isPersian) "نام پروفایل" else "Profile name") },
                    placeholder = { Text(if (strings.isPersian) "استودیو معماری" else "Architecture Studio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text(if (strings.isPersian) "دسته" else "Category") },
                    placeholder = { Text(if (strings.isPersian) "برند / محصول / تیم" else "Brand / Product / Team") },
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
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
        confirmButton = {
            Button(
                onClick = { onSave(name, category, description) },
                enabled = name.isNotBlank()
            ) { Text(strings.save) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContextItemEditorDialog(
    initial: ContextItem?,
    onSave: (ContextItemType, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    var itemType by remember { mutableStateOf(ContextItemType.fromCode(initial?.itemType)) }
    var label by remember { mutableStateOf(initial?.label.orEmpty()) }
    var content by remember { mutableStateOf(initial?.content.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.newContextItem else strings.editAction) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContextItemType.entries.forEach { t ->
                        FilterChip(
                            selected = itemType == t,
                            onClick = { itemType = t },
                            label = { Text(if (strings.isPersian) t.labelFa else t.labelEn) }
                        )
                    }
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(if (strings.isPersian) "عنوان" else "Label") },
                    placeholder = { Text(if (strings.isPersian) "ترجیح نورپردازی" else "Lighting preference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(if (strings.isPersian) "محتوا" else "Content") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } },
        confirmButton = {
            Button(
                onClick = { onSave(itemType, label, content) },
                enabled = label.isNotBlank() && content.isNotBlank()
            ) { Text(strings.save) }
        }
    )
}
