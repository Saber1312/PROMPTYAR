package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.data.firebase.configureAppCheck
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.ui.AuthenticatedAppShell
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.PromptYarTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val preferencesStore = remember(context) { UserPreferencesStore(context.applicationContext) }
            val prefs by preferencesStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())

            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            val isDark = prefs.themeMode == ThemeMode.DARK
            val isPersian = prefs.uiLanguage == AppLanguage.FA

            CompositionLocalProvider(LocalAppStrings provides stringsFor(prefs.uiLanguage)) {
                PromptYarTheme(darkTheme = isDark, isPersian = isPersian) {
                    val user = currentUser
                    if (user == null) {
                        AuthScreen(
                            isDarkTheme = isDark,
                            currentLanguage = prefs.uiLanguage,
                            onToggleTheme = {
                                scope.launch {
                                    preferencesStore.setThemeMode(
                                        if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                                    )
                                }
                            },
                            onToggleLanguage = {
                                scope.launch {
                                    preferencesStore.setUiLanguage(
                                        if (isPersian) AppLanguage.EN else AppLanguage.FA
                                    )
                                }
                            },
                            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                        )
                    } else {
                        key(user.uid) {
                            AuthenticatedAppShell(
                                currentUser = user,
                                preferencesStore = preferencesStore,
                                onSignedOut = { currentUser = null }
                            )
                        }
                    }
                }
            }
        }
    }
}
