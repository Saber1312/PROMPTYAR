package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.data.ai.AiGatewayRouter
import com.example.data.ai.ModelRegistry
import com.example.data.ai.ProviderExecutionMode
import com.example.data.preferences.UserPreferences
import com.example.domain.model.AppLanguage
import com.example.domain.model.OutputLanguage
import com.example.domain.model.ThemeMode
import com.example.domain.model.WorkflowMode
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    displayName: String,
    email: String,
    preferences: UserPreferences,
    promptCount: Int,
    usageCount: Int,
    workspaceViewModel: WorkspaceViewModel,
    aiRouter: AiGatewayRouter,
    onSignOut: () -> Unit,
    onToast: (String) -> Unit
) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val colors = PromptYarTheme.colors
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pendingBackupJson by remember { mutableStateOf("") }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && pendingBackupJson.isNotEmpty()) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(pendingBackupJson.toByteArray(Charsets.UTF_8))
                }
                onToast(if (isFa) "فایل پشتیبان ذخیره شد" else "Backup exported as JSON")
            } catch (e: Exception) {
                onToast(e.localizedMessage ?: "Export failed")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall)

        // Account & Cloud Sync Card
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(displayName.ifBlank { if (isFa) "کاربر پرامپت‌یار" else "PROMPTYAR User" }, style = MaterialTheme.typography.titleMedium)
                    if (email.isNotBlank()) {
                        Text(email, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
                StatusPill(
                    text = if (isFa) "همگام ابری" else "Cloud Sync",
                    containerColor = colors.mintContainer,
                    contentColor = colors.mint
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFa) "پروژه‌ها، کتابخانه پرامپت، نسخه‌ها، قالب‌ها و تنظیمات شما با Cloud Firestore روی همه دستگاه‌هایتان همگام‌سازی می‌شوند (تغییرات آفلاین پس از اتصال ارسال می‌شوند)."
                else "Your projects, prompt library, versions, templates, and preferences sync across devices via Cloud Firestore (offline changes sync automatically when online).",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp).testTag("settings_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.signOut)
            }
        }

        // Language & Theme
        StudioCard {
            Text(if (isFa) "زبان رابط کاربری و جهت چیدمان" else "UI Language & Direction", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = preferences.uiLanguage == lang,
                        onClick = { workspaceViewModel.setLanguage(lang) },
                        label = { Text(if (lang == AppLanguage.EN) "English (LTR)" else "فارسی (RTL)") },
                        modifier = Modifier.testTag("settings_lang_${lang.code.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(if (isFa) "ظاهر" else "Appearance", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = preferences.themeMode == ThemeMode.LIGHT,
                    onClick = { workspaceViewModel.setThemeMode(ThemeMode.LIGHT) },
                    label = { Text(strings.themeLight) },
                    modifier = Modifier.testTag("settings_theme_light")
                )
                FilterChip(
                    selected = preferences.themeMode == ThemeMode.DARK,
                    onClick = { workspaceViewModel.setThemeMode(ThemeMode.DARK) },
                    label = { Text(strings.themeDark) },
                    modifier = Modifier.testTag("settings_theme_dark")
                )
            }
        }

        // Studio Defaults
        StudioCard {
            Text(strings.outputLanguageLabel, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutputLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = preferences.defaultOutputLanguage == lang,
                        onClick = { workspaceViewModel.setDefaultOutputLanguage(lang) },
                        label = { Text(if (isFa) lang.labelFa else lang.labelEn) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(strings.workflowModeLabel, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkflowMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.defaultWorkflowMode == mode,
                        onClick = { workspaceViewModel.setDefaultWorkflowMode(mode) },
                        label = { Text(if (isFa) mode.labelFa else mode.labelEn) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.autoDetectDomain, style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = preferences.autoDetectDomain,
                    onCheckedChange = { workspaceViewModel.setAutoDetectDomain(it) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isFa) "اعلان‌های وضعیت تولید" else "Status notifications", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = preferences.notificationsEnabled,
                    onCheckedChange = { workspaceViewModel.setNotificationsEnabled(it) }
                )
            }
        }

        // Multi-Provider AI Gateway & Routing Registry
        StudioCard {
            Text(strings.providersSectionTitle, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.localExecutionNote,
                style = MaterialTheme.typography.bodySmall,
                color = colors.amber
            )
            Spacer(modifier = Modifier.height(12.dp))
            aiRouter.healthList().forEachIndexed { idx, health ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (health.mode == ProviderExecutionMode.LOCAL) Icons.Outlined.Memory else Icons.Outlined.Cloud,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (health.configured) colors.mint else colors.textSecondary
                            )
                            Text(health.displayName, style = MaterialTheme.typography.titleSmall)
                        }
                        StatusPill(
                            text = if (isFa) health.statusFa else health.statusEn,
                            containerColor = if (health.configured) colors.mintContainer else colors.surfaceSubtle,
                            contentColor = if (health.configured) colors.mint else colors.textSecondary
                        )
                    }
                    Text(
                        text = if (isFa) health.detailFa else health.detailEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                if (idx < aiRouter.healthList().lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.border)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = (if (isFa) "مدل‌های فعال: " else "Active models: ") +
                    ModelRegistry.entries.filter { it.configured }.joinToString(" → ") { it.modelId },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Usage & Privacy Controls
        StudioCard {
            Text(strings.usageSummary, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFa) "$promptCount پرامپت ذخیره‌شده · $usageCount گزارش فعالیت ثبت‌شده"
                else "$promptCount saved prompts · $usageCount recorded workflow events",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    workspaceViewModel.exportBackupJson { json ->
                        pendingBackupJson = json
                        backupLauncher.launch("promptyar_backup.json")
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.exportBackupJson)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.danger),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_delete_all_button")
            ) {
                Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.deleteAllData)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        ConfirmActionDialog(
            title = strings.deleteAllData,
            message = if (isFa) "تمام پروژه‌ها، پروفایل‌های زمینه، پرامپت‌ها، نسخه‌ها و لاگ‌ها به‌طور دائمی حذف می‌شوند."
            else "This permanently deletes all projects, context profiles, prompts, versions, templates, and usage logs from Firestore.",
            confirmLabel = strings.delete,
            destructive = true,
            onConfirm = {
                workspaceViewModel.deleteAllData {
                    onToast(if (isFa) "داده‌ها حذف شدند" else "Cloud workspace cleared")
                }
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
