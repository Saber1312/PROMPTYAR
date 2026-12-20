package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.CustomizedTemplateDraft
import com.example.domain.model.DetailLevel
import com.example.domain.model.OutputLanguage
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.TemplateCategory
import com.example.domain.model.TemplatePlaceholderHelper
import com.example.ui.components.StatusPill
import com.example.ui.theme.PromptYarTheme

data class TemplateSheetTarget(
    val id: String,
    val title: String,
    val description: String,
    val baseText: String,
    val category: TemplateCategory,
    val domainId: String,
    val subcategoryId: String,
    val destinationToolId: String,
    val detailLevel: DetailLevel,
    val outputLanguage: OutputLanguage,
    val tags: List<String>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TemplateCustomizeSheet(
    target: TemplateSheetTarget,
    onLoadInStudio: (CustomizedTemplateDraft) -> Unit,
    onSaveCustomCopy: (CustomizedTemplateDraft) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val placeholders = remember(target.id, target.baseText) {
        TemplatePlaceholderHelper.extractPlaceholders(target.baseText)
    }
    val placeholderValues = remember(target.id) { mutableStateMapOf<String, String>() }
    var manualBodyOverride by remember(target.id) { mutableStateOf<String?>(null) }

    var selectedToolId by remember(target.id) { mutableStateOf(target.destinationToolId) }
    var selectedDetail by remember(target.id) { mutableStateOf(target.detailLevel) }
    var selectedLanguage by remember(target.id) { mutableStateOf(target.outputLanguage) }

    val domain = remember(target.domainId) { PromptyarRegistry.domainById(target.domainId) }
    val resolvedBody = manualBodyOverride ?: TemplatePlaceholderHelper.applyPlaceholders(
        templateText = target.baseText,
        values = placeholderValues
    )

    val toolOrder = remember(domain.id, target.destinationToolId) {
        val recommended = (listOf(target.destinationToolId) + domain.recommendedTools).distinct()
        recommended.map { PromptyarRegistry.toolById(it) } +
            PromptyarRegistry.destinationTools.filter { it.id !in recommended }
    }

    fun buildDraft(): CustomizedTemplateDraft = CustomizedTemplateDraft(
        title = target.title,
        description = target.description,
        customizedText = resolvedBody.trim().ifBlank { target.baseText },
        domainId = target.domainId,
        subcategoryId = target.subcategoryId,
        destinationToolId = selectedToolId,
        detailLevel = selectedDetail,
        outputLanguage = selectedLanguage,
        tags = target.tags
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusPill(
                                text = if (isFa) target.category.labelFa else target.category.labelEn,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            StatusPill(
                                text = if (isFa) domain.nameFa else domain.nameEn,
                                containerColor = PromptYarTheme.colors.surfaceSubtle,
                                contentColor = PromptYarTheme.colors.textSecondary
                            )
                        }
                        Text(
                            text = target.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (target.description.isNotBlank()) {
                            Text(
                                text = target.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = PromptYarTheme.colors.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("template_sheet_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = strings.cancel
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PromptYarTheme.colors.border)

                // Scrollable customization form
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (placeholders.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PromptYarTheme.colors.surfaceSubtle.copy(alpha = 0.7f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.templatesFillPlaceholdersTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = strings.templatesFillPlaceholdersHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = PromptYarTheme.colors.textSecondary
                            )
                            placeholders.forEachIndexed { idx, token ->
                                OutlinedTextField(
                                    value = placeholderValues[token].orEmpty(),
                                    onValueChange = { newValue ->
                                        placeholderValues[token] = newValue
                                        manualBodyOverride = null
                                    },
                                    label = { Text(token) },
                                    placeholder = { Text("[$token]") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("template_placeholder_input_$idx")
                                )
                            }
                        }
                    }

                    // Live editable prompt preview
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.templatesLivePreviewLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (manualBodyOverride != null) {
                                TextButton(
                                    onClick = { manualBodyOverride = null },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isFa) "بازنشانی" else "Reset")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = resolvedBody,
                            onValueChange = { manualBodyOverride = it },
                            minLines = 3,
                            maxLines = 7,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("template_live_preview_input")
                        )
                    }

                    // Destination Tool
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.destinationToolLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            toolOrder.take(6).forEach { tool ->
                                FilterChip(
                                    selected = selectedToolId == tool.id,
                                    onClick = { selectedToolId = tool.id },
                                    label = { Text(tool.name, maxLines = 1) }
                                )
                            }
                        }
                    }

                    // Detail Level
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.detailLevelLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DetailLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedDetail == level,
                                    onClick = { selectedDetail = level },
                                    label = { Text(if (isFa) level.labelFa else level.labelEn, maxLines = 1) }
                                )
                            }
                        }
                    }

                    // Output Language
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.outputLanguageLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutputLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(if (isFa) lang.labelFa else lang.labelEn, maxLines = 1) }
                                )
                            }
                        }
                    }
                }

                // Bottom action row
                HorizontalDivider(color = PromptYarTheme.colors.border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onSaveCustomCopy(buildDraft()) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("template_save_custom_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.templatesSaveCopyAction, maxLines = 1)
                    }

                    Button(
                        onClick = { onLoadInStudio(buildDraft()) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("template_load_in_studio_button")
                    ) {
                        Text(
                            text = strings.templatesLoadInStudioAction,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
