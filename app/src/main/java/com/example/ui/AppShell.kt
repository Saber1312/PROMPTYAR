package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.i18n.appStrings
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.PromptyarRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.NavDestination
import com.example.domain.model.TemplateCategory
import com.example.domain.model.ThemeMode
import com.example.domain.model.UiState
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.BrandMarkVariant
import com.example.ui.components.PromptyarWordmark
import com.example.ui.screens.ContextScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpertsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.PromptStudioScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.PromptYarTheme
import com.example.ui.viewmodel.PromptStudioViewModel
import com.example.ui.viewmodel.WorkspaceViewModel
import com.google.firebase.auth.FirebaseUser

private fun navIcon(dest: NavDestination, selected: Boolean): ImageVector = when (dest) {
    NavDestination.DASHBOARD -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    NavDestination.STUDIO -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    NavDestination.EXPERTS -> Icons.Outlined.Groups
    NavDestination.CONTEXT -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
    NavDestination.PROJECTS -> Icons.Outlined.Folder
    NavDestination.LIBRARY -> if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks
    NavDestination.TEMPLATES -> Icons.Outlined.ViewCarousel
    NavDestination.HISTORY -> Icons.Outlined.History
    NavDestination.SETTINGS -> Icons.Outlined.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthenticatedAppShell(
    currentUser: FirebaseUser,
    preferencesStore: UserPreferencesStore,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val repository = remember(context, currentUser.uid) { PromptyarRepository(context) }

    val workspaceVm: WorkspaceViewModel = viewModel(
        key = "ws_${currentUser.uid}",
        factory = viewModelFactory {
            initializer { WorkspaceViewModel(repository, preferencesStore, currentUser) }
        }
    )
    val studioVm: PromptStudioViewModel = viewModel(
        key = "studio_${currentUser.uid}",
        factory = viewModelFactory {
            initializer { PromptStudioViewModel(repository) }
        }
    )

    val preferences by workspaceVm.preferences.collectAsStateWithLifecycle()
    val projectsState by workspaceVm.projectsState.collectAsStateWithLifecycle()
    val profilesState by workspaceVm.contextProfilesState.collectAsStateWithLifecycle()
    val itemsState by workspaceVm.contextItemsState.collectAsStateWithLifecycle()
    val promptsState by workspaceVm.promptsState.collectAsStateWithLifecycle()
    val userTemplatesState by workspaceVm.userTemplatesState.collectAsStateWithLifecycle()
    val usageLogsState by workspaceVm.usageLogsState.collectAsStateWithLifecycle()
    val studioState by studioVm.state.collectAsStateWithLifecycle()
    val toastMsg by workspaceVm.toastMessage.collectAsStateWithLifecycle()
    val actionErr by workspaceVm.actionError.collectAsStateWithLifecycle()

    LaunchedEffect(preferences.defaultOutputLanguage, preferences.defaultWorkflowMode, preferences.autoDetectDomain) {
        studioVm.applyDefaults(
            preferences.defaultOutputLanguage,
            preferences.defaultWorkflowMode,
            preferences.autoDetectDomain
        )
    }

    var currentDestination by remember { mutableStateOf(NavDestination.DASHBOARD) }
    var libraryProjectFilterId by remember { mutableStateOf<String?>(null) }
    var templatesInitialCategory by remember { mutableStateOf<TemplateCategory?>(null) }
    var showMoreSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            workspaceVm.clearToast()
        }
    }
    LaunchedEffect(actionErr) {
        actionErr?.let {
            snackbarHostState.showSnackbar(it)
            workspaceVm.clearError()
        }
    }
    LaunchedEffect(studioState.snackbarMessage) {
        studioState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            studioVm.clearSnackbar()
        }
    }

    if (currentDestination != NavDestination.DASHBOARD) {
        BackHandler { currentDestination = NavDestination.DASHBOARD }
    }

    val strings = appStrings()
    val isFa = strings.isPersian
    LaunchedEffect(isFa) {
        studioVm.preferredPersian = isFa
    }
    val isDark = preferences.themeMode == ThemeMode.DARK
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val profiles = (profilesState as? UiState.Success)?.data.orEmpty()
    val items = (itemsState as? UiState.Success)?.data.orEmpty()
    val prompts = (promptsState as? UiState.Success)?.data.orEmpty()
    val logs = (usageLogsState as? UiState.Success)?.data.orEmpty()

    val primaryBottomTabs = listOf(
        NavDestination.DASHBOARD,
        NavDestination.STUDIO,
        NavDestination.CONTEXT,
        NavDestination.LIBRARY
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val isTablet = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isTablet) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, PromptYarTheme.colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PromptyarWordmark(variant = BrandMarkVariant.COMPACT, showDescriptor = false, showPersianPair = false)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        workspaceVm.setLanguage(if (isFa) AppLanguage.EN else AppLanguage.FA)
                                    },
                                    modifier = Modifier.testTag("header_language_toggle")
                                ) {
                                    Icon(Icons.Outlined.Translate, contentDescription = "Toggle Language")
                                }
                                IconButton(
                                    onClick = {
                                        workspaceVm.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                                    },
                                    modifier = Modifier.testTag("header_theme_toggle")
                                ) {
                                    Icon(
                                        if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                        contentDescription = "Toggle Theme"
                                    )
                                }
                                IconButton(
                                    onClick = { showMoreSheet = true },
                                    modifier = Modifier.testTag("header_more_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "All tools")
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!isTablet) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryBottomTabs.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (dest == NavDestination.LIBRARY) libraryProjectFilterId = null
                                    if (dest == NavDestination.TEMPLATES) templatesInitialCategory = null
                                    currentDestination = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = navIcon(dest, selected),
                                        contentDescription = if (isFa) dest.labelFa else dest.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isFa) dest.labelFa else when (dest) {
                                            NavDestination.DASHBOARD -> "Home"
                                            NavDestination.STUDIO -> "Studio"
                                            NavDestination.CONTEXT -> "Context"
                                            NavDestination.LIBRARY -> "Library"
                                            else -> dest.labelEn
                                        },
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("bottom_nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTablet) {
                    // Persistent Sidebar (all 9 destinations) for Tablets / Foldables / Desktop-like view
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(if (isExpanded) 236.dp else 80.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                                if (isExpanded) {
                                    PromptyarWordmark(variant = BrandMarkVariant.COMPACT, showDescriptor = false, showPersianPair = isFa)
                                } else {
                                    com.example.ui.components.PromptyarGlyph(size = 28.dp, variant = BrandMarkVariant.COMPACT)
                                }
                            }
                            HorizontalDivider(color = PromptYarTheme.colors.border, modifier = Modifier.padding(vertical = 6.dp))
                            NavDestination.entries.forEach { dest ->
                                val selected = currentDestination == dest
                                Surface(
                                    onClick = {
                                        if (dest == NavDestination.LIBRARY) libraryProjectFilterId = null
                                        if (dest == NavDestination.TEMPLATES) templatesInitialCategory = null
                                        currentDestination = dest
                                    },
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("rail_nav_${dest.route}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = if (isExpanded) Arrangement.Start else Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = navIcon(dest, selected),
                                            contentDescription = if (isFa) dest.labelFa else dest.labelEn,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        if (isExpanded) {
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = if (isFa) dest.labelFa else dest.labelEn,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isFa || selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            HorizontalDivider(color = PromptYarTheme.colors.border, modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(onClick = { workspaceVm.setLanguage(if (isFa) AppLanguage.EN else AppLanguage.FA) }) {
                                    Icon(Icons.Outlined.Translate, contentDescription = "Language")
                                }
                                IconButton(onClick = { workspaceVm.setThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK) }) {
                                    Icon(if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode, contentDescription = "Theme")
                                }
                            }
                        }
                    }
                    VerticalDivider(color = PromptYarTheme.colors.border)
                }

                // Main Content Area
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.fillMaxSize().widthIn(max = 1040.dp)) {
                        when (currentDestination) {
                            NavDestination.DASHBOARD -> DashboardScreen(
                                displayName = currentUser.displayName.orEmpty(),
                                projects = projects,
                                prompts = prompts,
                                contextProfileCount = profiles.count { !it.archived },
                                onStartPromptWithIdea = { idea, domainId ->
                                    studioVm.seedIdeaAndDomain(idea, domainId)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onOpenPrompt = { prompt ->
                                    studioVm.openSavedPrompt(prompt)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onUseTemplate = { tpl ->
                                    studioVm.applyStarterTemplate(tpl, isFa)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onOpenTemplateCategory = { category ->
                                    templatesInitialCategory = category
                                    currentDestination = NavDestination.TEMPLATES
                                },
                                onNavigate = { dest ->
                                    if (dest == NavDestination.TEMPLATES) templatesInitialCategory = null
                                    currentDestination = dest
                                },
                                onOpenProjectInLibrary = { projId ->
                                    libraryProjectFilterId = projId
                                    currentDestination = NavDestination.LIBRARY
                                },
                                onToast = { workspaceVm.postToast(it) }
                            )
                            NavDestination.STUDIO -> PromptStudioScreen(
                                studioState = studioState,
                                studioViewModel = studioVm,
                                projects = projects,
                                contextProfiles = profiles,
                                contextItems = items,
                                preferredProviderId = preferences.preferredProviderId,
                                onToast = { workspaceVm.postToast(it) },
                                onOpenContextManager = { currentDestination = NavDestination.CONTEXT },
                                onOpenProjectsManager = { currentDestination = NavDestination.PROJECTS }
                            )
                            NavDestination.EXPERTS -> ExpertsScreen(
                                onOpenStudio = { currentDestination = NavDestination.STUDIO }
                            )
                            NavDestination.CONTEXT -> ContextScreen(
                                profilesState = profilesState,
                                itemsState = itemsState,
                                workspaceViewModel = workspaceVm
                            )
                            NavDestination.PROJECTS -> ProjectsScreen(
                                projectsState = projectsState,
                                contextProfiles = profiles,
                                workspaceViewModel = workspaceVm,
                                onOpenProjectInLibrary = { projId ->
                                    libraryProjectFilterId = projId
                                    currentDestination = NavDestination.LIBRARY
                                }
                            )
                            NavDestination.LIBRARY -> LibraryScreen(
                                promptsState = promptsState,
                                projects = projects,
                                initialProjectFilterId = libraryProjectFilterId,
                                workspaceViewModel = workspaceVm,
                                onOpenPrompt = { prompt ->
                                    studioVm.openSavedPrompt(prompt)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onOpenStudio = { currentDestination = NavDestination.STUDIO }
                            )
                            NavDestination.TEMPLATES -> TemplatesScreen(
                                userTemplatesState = userTemplatesState,
                                workspaceViewModel = workspaceVm,
                                onUseStarter = { tpl ->
                                    studioVm.applyStarterTemplate(tpl, isFa)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onUseCustom = { tpl ->
                                    studioVm.applyUserTemplate(tpl)
                                    currentDestination = NavDestination.STUDIO
                                },
                                onLoadCustomized = { draft ->
                                    studioVm.applyCustomizedTemplate(draft)
                                    currentDestination = NavDestination.STUDIO
                                },
                                initialCategory = templatesInitialCategory
                            )
                            NavDestination.HISTORY -> HistoryScreen(
                                logsState = usageLogsState,
                                onOpenPromptById = { promptId ->
                                    val found = prompts.firstOrNull { it.id == promptId }
                                    if (found != null) {
                                        studioVm.openSavedPrompt(found)
                                        currentDestination = NavDestination.STUDIO
                                    } else {
                                        workspaceVm.postToast(if (isFa) "پرامپت یافت نشد" else "Prompt no longer exists")
                                    }
                                }
                            )
                            NavDestination.SETTINGS -> SettingsScreen(
                                displayName = currentUser.displayName.orEmpty(),
                                email = currentUser.email.orEmpty(),
                                preferences = preferences,
                                promptCount = prompts.size,
                                usageCount = logs.size,
                                workspaceViewModel = workspaceVm,
                                aiRouter = studioVm.aiRouter,
                                onSignOut = {
                                    signOutFromGoogle(credentialManager, scope) {
                                        onSignedOut()
                                    }
                                },
                                onToast = { workspaceVm.postToast(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMoreSheet) {
        ModalBottomSheet(onDismissRequest = { showMoreSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = strings.moreDestinations,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )
                NavDestination.entries.forEach { dest ->
                    val selected = currentDestination == dest
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clickable {
                                if (dest == NavDestination.LIBRARY) libraryProjectFilterId = null
                                if (dest == NavDestination.TEMPLATES) templatesInitialCategory = null
                                currentDestination = dest
                                showMoreSheet = false
                            }
                            .testTag("more_nav_${dest.route}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = navIcon(dest, selected),
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isFa) dest.labelFa else dest.labelEn,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isFa || selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
