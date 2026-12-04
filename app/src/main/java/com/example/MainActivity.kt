package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.authStateFlow
import com.example.ui.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    private val scrapViewModel: ScrapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { FirebaseApp.initializeApp(applicationContext) }
        com.example.util.configureAppCheck(this, intent)
        enableEdgeToEdge()
        scrapViewModel.loadLocalPreferences(this)
        setContent {
            val isDarkMode by scrapViewModel.isDarkMode.collectAsStateWithLifecycle()
            val textScaleFactor by scrapViewModel.textScaleFactor.collectAsStateWithLifecycle()
            val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
            val currentUser by if (firebaseAuth != null) {
                firebaseAuth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)
            } else {
                remember { mutableStateOf<FirebaseUser?>(null) }
            }

            LaunchedEffect(currentUser?.uid) {
                scrapViewModel.onAuthStateChanged(this@MainActivity, currentUser)
            }

            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density,
                    fontScale = baseDensity.fontScale * textScaleFactor
                )
            ) {
                MyApplicationTheme(darkTheme = isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MainScreen(viewModel = scrapViewModel)
                    }
                }
            }
        }
    }
}
