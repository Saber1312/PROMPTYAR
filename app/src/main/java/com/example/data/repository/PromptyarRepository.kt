package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.domain.model.ContextItem
import com.example.domain.model.ContextItemType
import com.example.domain.model.ContextProfile
import com.example.domain.model.DetailLevel
import com.example.domain.model.GeneratedPromptResult
import com.example.domain.model.OutputLanguage
import com.example.domain.model.Project
import com.example.domain.model.PromptRecord
import com.example.domain.model.PromptVersion
import com.example.domain.model.UsageAction
import com.example.domain.model.UsageLog
import com.example.domain.model.UsageStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserTemplate
import com.example.domain.model.WorkflowMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class PromptyarRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> observeSubcollection(
        collectionName: String,
        clazz: Class<T>,
        sorter: (List<T>) -> List<T> = { it }
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            userDoc(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    sorter(snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProjects(): Flow<List<Project>> =
        observeSubcollection("projects", Project::class.java) { list ->
            list.sortedWith(
                compareByDescending<Project> { it.pinned }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
        }

    fun observeContextProfiles(): Flow<List<ContextProfile>> =
        observeSubcollection("contextProfiles", ContextProfile::class.java) { list ->
            list.sortedWith(
                compareBy<ContextProfile> { it.archived }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
        }

    fun observeContextItems(): Flow<List<ContextItem>> =
        observeSubcollection("contextItems", ContextItem::class.java) { list ->
            list.sortedWith(
                compareBy<ContextItem> { it.archived }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
        }

    fun observePrompts(): Flow<List<PromptRecord>> =
        observeSubcollection("prompts", PromptRecord::class.java) { list ->
            list.sortedWith(
                compareByDescending<PromptRecord> { it.favorite }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
        }

    fun observePromptVersions(promptId: String): Flow<List<PromptVersion>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/prompts/$promptId/versions"
        emitAll(
            userDoc(uid).collection("prompts").document(promptId).collection("versions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PromptVersion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.versionNumber }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserTemplates(): Flow<List<UserTemplate>> =
        observeSubcollection("templates", UserTemplate::class.java) { list ->
            list.sortedWith(
                compareByDescending<UserTemplate> { it.favorite }
                    .thenByDescending { it.updatedAt?.seconds ?: 0L }
            )
        }

    fun observeUsageLogs(): Flow<List<UsageLog>> =
        observeSubcollection("usageLogs", UsageLog::class.java) { list ->
            list.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(100)
        }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = userDoc(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf<String, Any?>(
                    "userId" to user.uid,
                    "displayName" to (user.displayName?.take(120)?.ifBlank { null } ?: "PROMPTYAR Creator"),
                    "email" to user.email?.take(200),
                    "photoUrl" to user.photoUrl?.toString()?.take(600),
                    "preferredLanguage" to "FA",
                    "themeMode" to "LIGHT",
                    "defaultOutputLanguage" to OutputLanguage.FA.code,
                    "defaultWorkflowMode" to WorkflowMode.GUIDED.code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf<String, Any?>(
                        "displayName" to (user.displayName?.take(120)?.ifBlank { null } ?: "PROMPTYAR Creator"),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        preferredLanguage: String? = null,
        themeMode: String? = null,
        defaultOutputLanguage: String? = null,
        defaultWorkflowMode: String? = null
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val updates = mapOf<String, Any?>(
                "preferredLanguage" to preferredLanguage,
                "themeMode" to themeMode,
                "defaultOutputLanguage" to defaultOutputLanguage,
                "defaultWorkflowMode" to defaultWorkflowMode,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Projects ---
    suspend fun saveProject(
        existingId: String?,
        name: String,
        description: String,
        primaryDomainId: String,
        defaultToolId: String,
        defaultContextProfileId: String,
        pinned: Boolean = false
    ): Result<String> {
        var path = "users/unauthenticated/projects"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(120)
            require(cleanName.isNotEmpty()) { "Project name is required." }
            val ref = if (existingId.isNullOrBlank()) {
                userDoc(uid).collection("projects").document()
            } else {
                userDoc(uid).collection("projects").document(existingId)
            }
            path = ref.path
            if (existingId.isNullOrBlank()) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "name" to cleanName,
                    "description" to description.trim().take(1000),
                    "primaryDomainId" to primaryDomainId.take(64),
                    "defaultToolId" to defaultToolId.take(64),
                    "defaultContextProfileId" to defaultContextProfileId.take(128).ifBlank { null },
                    "pinned" to pinned,
                    "promptCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val updates = mapOf<String, Any?>(
                    "name" to cleanName,
                    "description" to description.trim().take(1000),
                    "primaryDomainId" to primaryDomainId.take(64),
                    "defaultToolId" to defaultToolId.take(64),
                    "defaultContextProfileId" to defaultContextProfileId.take(128),
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updates).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleProjectPinned(projectId: String, pinned: Boolean): Result<Unit> =
        partialUpdate("projects", projectId, mapOf("pinned" to pinned))

    suspend fun deleteProject(projectId: String): Result<Unit> =
        deleteDoc("projects", projectId)

    // --- Context Profiles & Items ---
    suspend fun saveContextProfile(
        existingId: String?,
        name: String,
        categoryLabel: String,
        description: String,
        archived: Boolean = false
    ): Result<String> {
        var path = "users/unauthenticated/contextProfiles"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(100)
            val cleanCat = categoryLabel.trim().take(60).ifBlank { "General" }
            require(cleanName.isNotEmpty()) { "Profile name is required." }
            val ref = if (existingId.isNullOrBlank()) {
                userDoc(uid).collection("contextProfiles").document()
            } else {
                userDoc(uid).collection("contextProfiles").document(existingId)
            }
            path = ref.path
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "categoryLabel" to cleanCat,
                        "description" to description.trim().take(600),
                        "archived" to archived,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to cleanName,
                        "categoryLabel" to cleanCat,
                        "description" to description.trim().take(600),
                        "archived" to archived,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setContextProfileArchived(profileId: String, archived: Boolean): Result<Unit> =
        partialUpdate("contextProfiles", profileId, mapOf("archived" to archived))

    suspend fun deleteContextProfile(profileId: String): Result<Unit> = try {
        val uid = requireUserId()
        val items = userDoc(uid).collection("contextItems")
            .whereEqualTo("profileId", profileId)
            .get()
            .await()
        val batch = db.batch()
        items.documents.forEach { batch.delete(it.reference) }
        batch.delete(userDoc(uid).collection("contextProfiles").document(profileId))
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "contextProfiles/$profileId")
        Result.failure(e)
    }

    suspend fun saveContextItem(
        existingId: String?,
        profileId: String,
        itemType: ContextItemType,
        label: String,
        content: String,
        archived: Boolean = false
    ): Result<String> {
        var path = "users/unauthenticated/contextItems"
        return try {
            val uid = requireUserId()
            require(profileId.isNotBlank()) { "Profile is required." }
            val cleanLabel = label.trim().take(120)
            val cleanContent = content.trim().take(4000)
            require(cleanLabel.isNotEmpty() && cleanContent.isNotEmpty()) { "Label and content are required." }
            val ref = if (existingId.isNullOrBlank()) {
                userDoc(uid).collection("contextItems").document()
            } else {
                userDoc(uid).collection("contextItems").document(existingId)
            }
            path = ref.path
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "profileId" to profileId,
                        "itemType" to itemType.code,
                        "label" to cleanLabel,
                        "content" to cleanContent,
                        "archived" to archived,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "profileId" to profileId,
                        "itemType" to itemType.code,
                        "label" to cleanLabel,
                        "content" to cleanContent,
                        "archived" to archived,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setContextItemArchived(itemId: String, archived: Boolean): Result<Unit> =
        partialUpdate("contextItems", itemId, mapOf("archived" to archived))

    suspend fun deleteContextItem(itemId: String): Result<Unit> =
        deleteDoc("contextItems", itemId)

    // --- Prompts & Versions ---
    suspend fun saveGeneratedPrompt(
        existingPromptId: String?,
        existingVersionNumber: Long,
        rawIdea: String,
        domainId: String,
        subcategoryId: String,
        destinationToolId: String,
        detailLevel: DetailLevel,
        outputLanguage: OutputLanguage,
        projectId: String,
        contextProfileId: String,
        result: GeneratedPromptResult
    ): Result<Pair<String, Long>> {
        var path = "users/unauthenticated/prompts"
        return try {
            val uid = requireUserId()
            val promptRef = if (existingPromptId.isNullOrBlank()) {
                userDoc(uid).collection("prompts").document()
            } else {
                userDoc(uid).collection("prompts").document(existingPromptId)
            }
            path = promptRef.path
            val newVersionNum = if (existingPromptId.isNullOrBlank()) 1L else (existingVersionNumber + 1L)
            val versionRef = promptRef.collection("versions").document("v$newVersionNum")

            val batch = db.batch()
            if (existingPromptId.isNullOrBlank()) {
                val promptPayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "title" to result.title.trim().take(180).ifBlank { "Untitled Prompt" },
                    "rawIdea" to rawIdea.trim().take(8000),
                    "domainId" to domainId.take(64),
                    "subcategoryId" to subcategoryId.take(80),
                    "destinationToolId" to destinationToolId.take(64),
                    "detailLevel" to detailLevel.code,
                    "outputLanguage" to outputLanguage.code,
                    "projectId" to projectId.take(128).ifBlank { null },
                    "contextProfileId" to contextProfileId.take(128).ifBlank { null },
                    "activeVersionNumber" to newVersionNum,
                    "qualityScore" to result.qualityReview.overallScore.coerceIn(0, 100).toLong(),
                    "favorite" to false,
                    "lastSummary" to result.summary.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                batch.set(promptRef, promptPayload)

                if (projectId.isNotBlank()) {
                    val projectRef = userDoc(uid).collection("projects").document(projectId)
                    // Guard against cross-device race where the linked project was deleted elsewhere.
                    val projectSnap = projectRef.get().await()
                    if (projectSnap.exists()) {
                        batch.update(
                            projectRef,
                            mapOf(
                                "promptCount" to FieldValue.increment(1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            } else {
                batch.update(
                    promptRef,
                    mapOf<String, Any?>(
                        "title" to result.title.trim().take(180).ifBlank { "Untitled Prompt" },
                        "activeVersionNumber" to newVersionNum,
                        "qualityScore" to result.qualityReview.overallScore.coerceIn(0, 100).toLong(),
                        "lastSummary" to result.summary.trim().take(400),
                        "projectId" to projectId.take(128),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val versionPayload = mapOf<String, Any?>(
                "userId" to uid,
                "versionNumber" to newVersionNum,
                "promptEnglish" to result.promptEnglish.take(40000),
                "promptPersian" to result.promptPersian.take(40000),
                "approvedContextIds" to result.approvedContextIds.take(50),
                "approvedContextLabels" to result.approvedContextLabels.take(50),
                "assumptions" to result.assumptions.take(40),
                "warnings" to result.warnings.take(40),
                "qualityScore" to result.qualityReview.overallScore.coerceIn(0, 100).toLong(),
                "dimensionScores" to result.qualityReview.dimensionScores,
                "suggestions" to result.qualityReview.suggestions.take(30),
                "providerId" to result.providerId.take(40),
                "modelId" to result.modelId.take(80),
                "workflowMode" to result.workflowMode.code,
                "stagesExecuted" to result.stagesExecuted.take(20),
                "createdAt" to FieldValue.serverTimestamp()
            )
            batch.set(versionRef, versionPayload)
            batch.commit().await()
            Result.success(promptRef.id to newVersionNum)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEditedVersion(
        promptId: String,
        currentVersionNumber: Long,
        baseVersion: PromptVersion,
        editedEnglish: String,
        editedPersian: String,
        editNote: String
    ): Result<Long> {
        var path = "users/unauthenticated/prompts/$promptId/versions"
        return try {
            val uid = requireUserId()
            val promptRef = userDoc(uid).collection("prompts").document(promptId)
            val newVersionNum = currentVersionNumber + 1L
            val versionRef = promptRef.collection("versions").document("v$newVersionNum")
            path = versionRef.path

            val batch = db.batch()
            batch.set(
                versionRef,
                mapOf(
                    "userId" to uid,
                    "versionNumber" to newVersionNum,
                    "promptEnglish" to editedEnglish.take(40000),
                    "promptPersian" to editedPersian.take(40000),
                    "approvedContextIds" to baseVersion.approvedContextIds.take(50),
                    "approvedContextLabels" to baseVersion.approvedContextLabels.take(50),
                    "assumptions" to baseVersion.assumptions.take(40),
                    "warnings" to baseVersion.warnings.take(40),
                    "qualityScore" to baseVersion.qualityScore,
                    "dimensionScores" to baseVersion.dimensionScores,
                    "suggestions" to baseVersion.suggestions.take(30),
                    "providerId" to baseVersion.providerId.ifBlank { "gemini" },
                    "modelId" to baseVersion.modelId.ifBlank { "manual-edit" },
                    "workflowMode" to baseVersion.workflowMode.ifBlank { WorkflowMode.GUIDED.code },
                    "stagesExecuted" to (baseVersion.stagesExecuted + "User Edit").take(20),
                    "editNote" to editNote.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                promptRef,
                mapOf(
                    "activeVersionNumber" to newVersionNum,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newVersionNum)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePromptFavorite(promptId: String, favorite: Boolean): Result<Unit> =
        partialUpdate("prompts", promptId, mapOf("favorite" to favorite))

    suspend fun updatePromptTags(promptId: String, tags: List<String>): Result<Unit> {
        val cleaned = tags.map { it.trim().take(32) }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }.take(15)
        return partialUpdate("prompts", promptId, mapOf("tags" to cleaned))
    }

    suspend fun attachPromptToProject(promptId: String, projectId: String): Result<Unit> =
        partialUpdate("prompts", promptId, mapOf("projectId" to projectId.take(128)))

    suspend fun deletePrompt(promptId: String): Result<Unit> = try {
        val uid = requireUserId()
        val promptRef = userDoc(uid).collection("prompts").document(promptId)
        val promptSnap = promptRef.get().await()
        val linkedProjectId = promptSnap.getString("projectId").orEmpty()
        val versions = promptRef.collection("versions").get().await()
        val batch = db.batch()
        versions.documents.forEach { batch.delete(it.reference) }
        batch.delete(promptRef)
        if (linkedProjectId.isNotBlank()) {
            val projectRef = userDoc(uid).collection("projects").document(linkedProjectId)
            val projectSnap = projectRef.get().await()
            val currentCount = (projectSnap.get("promptCount") as? Number)?.toLong() ?: 0L
            if (projectSnap.exists() && currentCount > 0L) {
                batch.update(
                    projectRef,
                    mapOf(
                        "promptCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "prompts/$promptId")
        Result.failure(e)
    }

    // --- User Templates ---
    suspend fun saveUserTemplate(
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
    ): Result<String> {
        var path = "users/unauthenticated/templates"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanText = templateText.trim().take(10000)
            require(cleanTitle.isNotEmpty() && cleanText.isNotEmpty()) { "Title and template text are required." }
            val ref = if (existingId.isNullOrBlank()) {
                userDoc(uid).collection("templates").document()
            } else {
                userDoc(uid).collection("templates").document(existingId)
            }
            path = ref.path
            val cleanTags = tags.map { it.trim().take(30) }.filter { it.isNotEmpty() }.take(15)
            if (existingId.isNullOrBlank()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "description" to description.trim().take(600),
                        "domainId" to domainId.take(64),
                        "subcategoryId" to subcategoryId.take(80),
                        "destinationToolId" to destinationToolId.take(64),
                        "detailLevel" to detailLevel.code,
                        "outputLanguage" to outputLanguage.code,
                        "templateText" to cleanText,
                        "tags" to cleanTags,
                        "version" to 1L,
                        "favorite" to favorite,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to description.trim().take(600),
                        "domainId" to domainId.take(64),
                        "subcategoryId" to subcategoryId.take(80),
                        "destinationToolId" to destinationToolId.take(64),
                        "detailLevel" to detailLevel.code,
                        "outputLanguage" to outputLanguage.code,
                        "templateText" to cleanText,
                        "tags" to cleanTags,
                        "version" to (currentVersion + 1L),
                        "favorite" to favorite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTemplateFavorite(templateId: String, favorite: Boolean): Result<Unit> =
        partialUpdate("templates", templateId, mapOf("favorite" to favorite))

    suspend fun deleteUserTemplate(templateId: String): Result<Unit> =
        deleteDoc("templates", templateId)

    // --- Non-sensitive Usage Logs ---
    suspend fun logUsageEvent(
        action: UsageAction,
        domainId: String,
        destinationToolId: String,
        providerId: String,
        modelId: String,
        status: UsageStatus,
        promptId: String = "",
        qualityScore: Int? = null
    ): Result<Unit> {
        var path = "users/unauthenticated/usageLogs"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("usageLogs").document()
            path = ref.path
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "action" to action.code,
                "domainId" to domainId.take(64).ifBlank { "general" },
                "destinationToolId" to destinationToolId.take(64).ifBlank { "gemini" },
                "providerId" to providerId.take(40).ifBlank { "gemini" },
                "modelId" to modelId.take(80).ifBlank { "unknown" },
                "status" to status.code,
                "promptId" to promptId.take(128).ifBlank { null },
                "qualityScore" to qualityScore?.coerceIn(0, 100)?.toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun exportAllDataJson(): Result<String> = try {
        val uid = requireUserId()
        val root = JSONObject().apply {
            put("app", "PROMPTYAR")
            put("exportVersion", 1)
            put("userId", uid)
        }
        val collections = listOf("projects", "contextProfiles", "contextItems", "prompts", "templates", "usageLogs")
        for (name in collections) {
            val snap = userDoc(uid).collection(name).get().await()
            val arr = JSONArray()
            for (doc in snap.documents) {
                val obj = JSONObject()
                obj.put("id", doc.id)
                doc.data?.forEach { (k, v) -> obj.put(k, v?.toString() ?: JSONObject.NULL) }
                if (name == "prompts") {
                    val vSnap = doc.reference.collection("versions").get().await()
                    val vArr = JSONArray()
                    for (vDoc in vSnap.documents) {
                        val vObj = JSONObject().put("id", vDoc.id)
                        vDoc.data?.forEach { (k, v) -> vObj.put(k, v?.toString() ?: JSONObject.NULL) }
                        vArr.put(vObj)
                    }
                    obj.put("versions", vArr)
                }
                arr.put(obj)
            }
            root.put(name, arr)
        }
        Result.success(root.toString(2))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/export")
        Result.failure(e)
    }

    suspend fun deleteAllUserData(): Result<Unit> = try {
        val uid = requireUserId()
        val promptsSnap = userDoc(uid).collection("prompts").get().await()
        for (pDoc in promptsSnap.documents) {
            val versions = pDoc.reference.collection("versions").get().await()
            val vb = db.batch()
            versions.documents.forEach { vb.delete(it.reference) }
            vb.delete(pDoc.reference)
            vb.commit().await()
        }
        val otherCollections = listOf("projects", "contextProfiles", "contextItems", "templates", "usageLogs")
        for (name in otherCollections) {
            val snap = userDoc(uid).collection(name).get().await()
            if (!snap.isEmpty) {
                val batch = db.batch()
                snap.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
        }
        userDoc(uid).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/deleteAll")
        Result.failure(e)
    }

    private suspend fun partialUpdate(collection: String, docId: String, fields: Map<String, Any?>): Result<Unit> {
        var path = "users/unauthenticated/$collection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            val ref = userDoc(uid).collection(collection).document(docId)
            path = ref.path
            val payload = fields.filterValues { it != null } + ("updatedAt" to FieldValue.serverTimestamp())
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun deleteDoc(collection: String, docId: String): Result<Unit> {
        var path = "users/unauthenticated/$collection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank())
            val ref = userDoc(uid).collection(collection).document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
