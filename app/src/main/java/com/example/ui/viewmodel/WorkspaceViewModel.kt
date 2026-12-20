package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.PromptyarRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.ContextItem
import com.example.domain.model.ContextItemType
import com.example.domain.model.ContextProfile
import com.example.domain.model.DetailLevel
import com.example.domain.model.OutputLanguage
import com.example.domain.model.Project
import com.example.domain.model.PromptRecord
import com.example.domain.model.ThemeMode
import com.example.domain.model.UiState
import com.example.domain.model.UsageLog
import com.example.domain.model.UserTemplate
import com.example.domain.model.WorkflowMode
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkspaceViewModel(
    val repository: PromptyarRepository,
    private val preferencesStore: UserPreferencesStore,
    private val currentUser: FirebaseUser
) : ViewModel() {

    private val syncRetryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> syncedListState(
        fallbackError: String,
        sourceFactory: () -> Flow<List<T>>
    ): StateFlow<UiState<List<T>>> =
        syncRetryTrigger.flatMapLatest {
            sourceFactory()
                .map<List<T>, UiState<List<T>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    emit(UiState.Error(root.message ?: fallbackError))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    val projectsState: StateFlow<UiState<List<Project>>> =
        syncedListState("خطا در بارگذاری پروژه‌ها.") { repository.observeProjects() }

    val contextProfilesState: StateFlow<UiState<List<ContextProfile>>> =
        syncedListState("خطا در بارگذاری پروفایل‌های زمینه.") { repository.observeContextProfiles() }

    val contextItemsState: StateFlow<UiState<List<ContextItem>>> =
        syncedListState("خطا در بارگذاری موارد زمینه.") { repository.observeContextItems() }

    val promptsState: StateFlow<UiState<List<PromptRecord>>> =
        syncedListState("خطا در بارگذاری کتابخانه پرامپت.") { repository.observePrompts() }

    val userTemplatesState: StateFlow<UiState<List<UserTemplate>>> =
        syncedListState("خطا در بارگذاری قالب‌های شخصی.") { repository.observeUserTemplates() }

    val usageLogsState: StateFlow<UiState<List<UsageLog>>> =
        syncedListState("خطا در بارگذاری تاریخچه.") { repository.observeUsageLogs() }

    val preferences: StateFlow<UserPreferences> = preferencesStore.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserPreferences()
        )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
            repository.observeUserProfile()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { remote ->
                    if (remote != null) {
                        val local = preferencesStore.preferencesFlow.first()
                        val remoteLang = AppLanguage.fromCode(remote.preferredLanguage)
                        val remoteTheme = ThemeMode.fromCode(remote.themeMode)
                        val remoteOutput = OutputLanguage.fromCode(remote.defaultOutputLanguage)
                        val remoteWorkflow = WorkflowMode.fromCode(remote.defaultWorkflowMode)
                        if (remoteLang != local.uiLanguage) {
                            preferencesStore.setUiLanguage(remoteLang)
                        }
                        if (remoteTheme != local.themeMode) {
                            preferencesStore.setThemeMode(remoteTheme)
                        }
                        if (remoteOutput != local.defaultOutputLanguage) {
                            preferencesStore.setDefaultOutputLanguage(remoteOutput)
                        }
                        if (remoteWorkflow != local.defaultWorkflowMode) {
                            preferencesStore.setDefaultWorkflowMode(remoteWorkflow)
                        }
                    }
                }
        }
    }

    fun retrySync() {
        syncRetryTrigger.value += 1
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearError() {
        _actionError.value = null
    }

    fun postToast(message: String) {
        _toastMessage.value = message
    }

    // --- Preferences ---
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setUiLanguage(language)
            repository.updateProfilePreferences(preferredLanguage = language.code)
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesStore.setThemeMode(themeMode)
            repository.updateProfilePreferences(themeMode = themeMode.code)
        }
    }

    fun setDefaultOutputLanguage(outputLanguage: OutputLanguage) {
        viewModelScope.launch {
            preferencesStore.setDefaultOutputLanguage(outputLanguage)
            repository.updateProfilePreferences(defaultOutputLanguage = outputLanguage.code)
        }
    }

    fun setDefaultWorkflowMode(mode: WorkflowMode) {
        viewModelScope.launch {
            preferencesStore.setDefaultWorkflowMode(mode)
            repository.updateProfilePreferences(defaultWorkflowMode = mode.code)
        }
    }

    fun setAutoDetectDomain(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setAutoDetectDomain(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesStore.setNotificationsEnabled(enabled) }
    }

    fun setPreferredProvider(providerId: String) {
        viewModelScope.launch { preferencesStore.setPreferredProvider(providerId) }
    }

    private fun tr(fa: String, en: String): String =
        if (preferences.value.uiLanguage == AppLanguage.FA) fa else en

    // --- Projects ---
    fun saveProject(
        existingId: String?,
        name: String,
        description: String,
        primaryDomainId: String,
        defaultToolId: String,
        defaultContextProfileId: String,
        pinned: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveProject(existingId, name, description, primaryDomainId, defaultToolId, defaultContextProfileId, pinned)
                .onSuccess { _toastMessage.value = tr("پروژه ذخیره شد.", "Project saved.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در ذخیره پروژه.", "Failed to save project.") }
        }
    }

    fun toggleProjectPinned(project: Project) {
        viewModelScope.launch {
            repository.toggleProjectPinned(project.id, !project.pinned)
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در به‌روزرسانی پروژه.", "Failed to update project.") }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
                .onSuccess { _toastMessage.value = tr("پروژه حذف شد.", "Project deleted.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف پروژه.", "Failed to delete project.") }
        }
    }

    // --- Context ---
    fun saveContextProfile(
        existingId: String?,
        name: String,
        categoryLabel: String,
        description: String,
        archived: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveContextProfile(existingId, name, categoryLabel, description, archived)
                .onSuccess { _toastMessage.value = tr("پروفایل زمینه ذخیره شد.", "Context profile saved.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در ذخیره پروفایل زمینه.", "Failed to save context profile.") }
        }
    }

    fun setProfileArchived(profileId: String, archived: Boolean) {
        viewModelScope.launch {
            repository.setContextProfileArchived(profileId, archived)
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در به‌روزرسانی پروفایل.", "Failed to update profile.") }
        }
    }

    fun deleteContextProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteContextProfile(profileId)
                .onSuccess { _toastMessage.value = tr("پروفایل زمینه حذف شد.", "Context profile deleted.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف پروفایل زمینه.", "Failed to delete context profile.") }
        }
    }

    fun saveContextItem(
        existingId: String?,
        profileId: String,
        itemType: ContextItemType,
        label: String,
        content: String,
        archived: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveContextItem(existingId, profileId, itemType, label, content, archived)
                .onSuccess { _toastMessage.value = tr("مورد زمینه ذخیره شد.", "Context item saved.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در ذخیره مورد زمینه.", "Failed to save context item.") }
        }
    }

    fun setContextItemArchived(itemId: String, archived: Boolean) {
        viewModelScope.launch {
            repository.setContextItemArchived(itemId, archived)
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در به‌روزرسانی مورد.", "Failed to update item.") }
        }
    }

    fun deleteContextItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteContextItem(itemId)
                .onSuccess { _toastMessage.value = tr("مورد زمینه حذف شد.", "Context item deleted.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف مورد.", "Failed to delete item.") }
        }
    }

    // --- Prompts ---
    fun togglePromptFavorite(prompt: PromptRecord) {
        viewModelScope.launch {
            repository.togglePromptFavorite(prompt.id, !prompt.favorite)
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در تغییر علاقه‌مندی.", "Failed to update favorite.") }
        }
    }

    fun updatePromptTags(promptId: String, tags: List<String>) {
        viewModelScope.launch {
            repository.updatePromptTags(promptId, tags)
                .onSuccess { _toastMessage.value = tr("برچسب‌ها به‌روزرسانی شدند.", "Tags updated.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در ذخیره برچسب‌ها.", "Failed to update tags.") }
        }
    }

    fun deletePrompt(promptId: String) {
        viewModelScope.launch {
            repository.deletePrompt(promptId)
                .onSuccess { _toastMessage.value = tr("پرامپت حذف شد.", "Prompt deleted.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف پرامپت.", "Failed to delete prompt.") }
        }
    }

    // --- Templates ---
    fun saveUserTemplate(
        existingId: String?,
        title: String,
        description: String,
        domainId: String,
        subcategoryId: String,
        destinationToolId: String,
        detailLevel: DetailLevel,
        outputLanguage: OutputLanguage,
        templateText: String,
        tags: List<String>,
        currentVersion: Long = 1L,
        favorite: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveUserTemplate(
                existingId, title, description, domainId, subcategoryId,
                destinationToolId, detailLevel, outputLanguage, templateText,
                tags, currentVersion, favorite
            )
                .onSuccess { _toastMessage.value = tr("قالب ذخیره شد.", "Template saved.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در ذخیره قالب.", "Failed to save template.") }
        }
    }

    fun toggleTemplateFavorite(template: UserTemplate) {
        viewModelScope.launch {
            repository.toggleTemplateFavorite(template.id, !template.favorite)
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در به‌روزرسانی قالب.", "Failed to update template.") }
        }
    }

    fun deleteUserTemplate(templateId: String) {
        viewModelScope.launch {
            repository.deleteUserTemplate(templateId)
                .onSuccess { _toastMessage.value = tr("قالب حذف شد.", "Template deleted.") }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف قالب.", "Failed to delete template.") }
        }
    }

    // --- Privacy Export & Delete ---
    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            repository.exportAllDataJson()
                .onSuccess { json -> onReady(json) }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در خروجی گرفتن از داده‌ها.", "Failed to export data.") }
        }
    }

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllUserData()
                .onSuccess {
                    _toastMessage.value = tr("تمام داده‌های ابری حذف شدند.", "All cloud workspace data deleted.")
                    onComplete()
                }
                .onFailure { _actionError.value = it.localizedMessage ?: tr("خطا در حذف داده‌ها.", "Failed to delete data.") }
        }
    }
}
