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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.PromptyarRegistry
import com.example.domain.model.UiState
import com.example.domain.model.UsageAction
import com.example.domain.model.UsageLog
import com.example.domain.model.UsageStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.QualityScoreBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    logsState: UiState<List<UsageLog>>,
    onOpenPromptById: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    var selectedAction by remember { mutableStateOf<String?>(null) }
    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    val logs = (logsState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(logs, selectedAction) {
        if (selectedAction == null) logs
        else logs.filter { it.action == selectedAction }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(strings.historyTitle, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = if (isFa) "گزارش غیرحساس از اجراها بدون ذخیره متن خام پرامپت" else "Non-sensitive audit log of runs (raw prompt bodies are not duplicated here).",
                style = MaterialTheme.typography.bodySmall,
                color = PromptYarTheme.colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedAction == null,
                    onClick = { selectedAction = null },
                    label = { Text(if (isFa) "همه" else "All") }
                )
                listOf(UsageAction.INTERVIEW, UsageAction.GENERATE, UsageAction.REGENERATE, UsageAction.EDIT_VERSION).forEach { act ->
                    FilterChip(
                        selected = selectedAction == act.code,
                        onClick = { selectedAction = if (selectedAction == act.code) null else act.code },
                        label = { Text(if (isFa) act.labelFa else act.labelEn) }
                    )
                }
            }
        }

        when (logsState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.padding(24.dp)) }
            is UiState.Error -> item { ErrorBanner(message = logsState.message) }
            is UiState.Success -> {
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Outlined.History,
                            title = strings.historyTitle,
                            message = strings.emptyHistory
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { log ->
                        val act = UsageAction.fromCode(log.action)
                        val isOk = UsageStatus.fromCode(log.status) == UsageStatus.SUCCESS
                        val domain = PromptyarRegistry.domainById(log.domainId)
                        val tool = PromptyarRegistry.toolById(log.destinationToolId)
                        val dateText = log.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Just now"

                        StudioCard(
                            onClick = if (log.promptId.isNotBlank()) ({ onOpenPromptById(log.promptId) }) else null,
                            contentPadding = 14
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill(
                                            text = if (isFa) act.labelFa else act.labelEn,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                        StatusPill(
                                            text = if (isOk) "OK" else "Error",
                                            containerColor = if (isOk) PromptYarTheme.colors.mintContainer else PromptYarTheme.colors.dangerContainer,
                                            contentColor = if (isOk) PromptYarTheme.colors.mint else PromptYarTheme.colors.danger
                                        )
                                    }
                                    Text(
                                        text = "${if (isFa) domain.nameFa else domain.nameEn} · ${tool.name}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "$dateText · ${log.modelId}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PromptYarTheme.colors.textSecondary
                                    )
                                }
                                if (log.qualityScore > 0) {
                                    QualityScoreBadge(score = log.qualityScore.toInt())
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
