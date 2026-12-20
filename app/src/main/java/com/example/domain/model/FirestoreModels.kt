package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val preferredLanguage: String = AppLanguage.FA.code,
    val themeMode: String = ThemeMode.LIGHT.code,
    val defaultOutputLanguage: String = OutputLanguage.FA.code,
    val defaultWorkflowMode: String = WorkflowMode.GUIDED.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Project(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val primaryDomainId: String = "software",
    val defaultToolId: String = "gemini",
    val defaultContextProfileId: String = "",
    val pinned: Boolean = false,
    val promptCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContextProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val categoryLabel: String = "",
    val description: String = "",
    val archived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContextItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileId: String = "",
    val itemType: String = ContextItemType.PROJECT_REQUIREMENT.code,
    val label: String = "",
    val content: String = "",
    val archived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromptRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val rawIdea: String = "",
    val domainId: String = "software",
    val subcategoryId: String = "",
    val destinationToolId: String = "gemini",
    val detailLevel: String = DetailLevel.PROFESSIONAL.code,
    val outputLanguage: String = OutputLanguage.BILINGUAL.code,
    val projectId: String = "",
    val contextProfileId: String = "",
    val activeVersionNumber: Long = 1L,
    val qualityScore: Long = 0L,
    val favorite: Boolean = false,
    val lastSummary: String = "",
    val tags: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromptVersion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val versionNumber: Long = 1L,
    val promptEnglish: String = "",
    val promptPersian: String = "",
    val approvedContextIds: List<String> = emptyList(),
    val approvedContextLabels: List<String> = emptyList(),
    val assumptions: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
    val qualityScore: Long = 0L,
    val dimensionScores: Map<String, Long> = emptyMap(),
    val suggestions: List<String> = emptyList(),
    val providerId: String = "gemini",
    val modelId: String = "",
    val workflowMode: String = WorkflowMode.GUIDED.code,
    val stagesExecuted: List<String> = emptyList(),
    val editNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val domainId: String = "software",
    val subcategoryId: String = "",
    val destinationToolId: String = "gemini",
    val detailLevel: String = DetailLevel.PROFESSIONAL.code,
    val outputLanguage: String = OutputLanguage.BILINGUAL.code,
    val templateText: String = "",
    val tags: List<String> = emptyList(),
    val version: Long = 1L,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UsageLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val action: String = UsageAction.GENERATE.code,
    val domainId: String = "general",
    val destinationToolId: String = "gemini",
    val providerId: String = "gemini",
    val modelId: String = "",
    val status: String = UsageStatus.SUCCESS.code,
    val promptId: String = "",
    val qualityScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
