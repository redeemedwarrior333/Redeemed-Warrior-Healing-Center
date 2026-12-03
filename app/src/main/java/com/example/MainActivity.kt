package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.PreferencesRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.ui.navigation.WarriorSanctuaryApp
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.WarriorCrownCrest
import com.example.ui.theme.WarriorTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST be configured before any Firebase or ViewModel call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val appContext = context.applicationContext
            val preferencesRepository = remember(appContext) { PreferencesRepository(appContext) }
            val darkSanctuaryMode by preferencesRepository.darkSanctuaryMode
                .collectAsStateWithLifecycle(initialValue = false)

            val currentUser by Firebase.auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            val credentialManager = remember(context) { CredentialManager.create(context) }
            val scope = rememberCoroutineScope()
            var isCheckingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

            LaunchedEffect(Unit) {
                if (Firebase.auth.currentUser == null) {
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { isCheckingAutoSignIn = false },
                        onUnauthenticated = { isCheckingAutoSignIn = false },
                        scope = scope
                    )
                } else {
                    isCheckingAutoSignIn = false
                }
            }

            WarriorTheme(darkTheme = darkSanctuaryMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val user = currentUser
                    when {
                        user == null && isCheckingAutoSignIn -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    WarriorCrownCrest(size = 44.dp, tint = ChampagneGold)
                                    Spacer(Modifier.height(12.dp))
                                    CircularProgressIndicator(color = DeepMagenta)
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "Opening your sanctuary...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        user == null -> {
                            WelcomeAuthScreen(
                                onAuthSuccess = { isCheckingAutoSignIn = false }
                            )
                        }
                        else -> {
                            key(user.uid) {
                                WarriorSanctuaryApp(
                                    currentUser = user,
                                    preferencesRepository = preferencesRepository
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
