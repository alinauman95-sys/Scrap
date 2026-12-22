package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.authStateFlow
import com.example.data.repository.PreferencesManager
import com.example.ui.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.StartupCrashGuard
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    private val scrapViewModel: ScrapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StartupCrashGuard.install(applicationContext)
        runCatching { enableEdgeToEdge() }

        val pendingCrashReport = StartupCrashGuard.getPendingCrashReport(applicationContext)
        if (pendingCrashReport != null) {
            renderRecoveryScreen(pendingCrashReport)
            return
        }

        runCatching { FirebaseApp.initializeApp(applicationContext) }
            .onFailure { Log.e("MainActivity", "FirebaseApp init skipped", it) }
        runCatching { com.example.util.configureAppCheck(this, intent) }
            .onFailure { Log.e("MainActivity", "AppCheck init skipped", it) }

        val vmResult = runCatching { scrapViewModel }
        val activeViewModel = vmResult.getOrNull()
        if (activeViewModel == null) {
            val initError = vmResult.exceptionOrNull()?.stackTraceToString()
                ?: "Unknown ViewModel startup failure"
            renderRecoveryScreen(initError)
            return
        }

        runCatching { activeViewModel.loadLocalPreferences(this) }
            .onFailure { Log.e("MainActivity", "Local preferences init failed", it) }
        runCatching { activeViewModel.handleLaunchIntent(this, intent) }
            .onFailure { Log.e("MainActivity", "Launch intent routing skipped", it) }

        setContent {
            val isDarkMode by activeViewModel.isDarkMode.collectAsStateWithLifecycle()
            val textScaleFactor by activeViewModel.textScaleFactor.collectAsStateWithLifecycle()
            val displayScaleFactor by activeViewModel.displayScaleFactor.collectAsStateWithLifecycle()
            val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
            val authStateFlow = remember(firebaseAuth) { firebaseAuth?.authStateFlow() }
            val currentUser by if (authStateFlow != null) {
                authStateFlow.collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)
            } else {
                remember { mutableStateOf<FirebaseUser?>(null) }
            }

            LaunchedEffect(currentUser?.uid) {
                runCatching {
                    activeViewModel.onAuthStateChanged(this@MainActivity, currentUser)
                }.onFailure {
                    Log.e("MainActivity", "Auth state sync skipped", it)
                }
            }

            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density * displayScaleFactor,
                    fontScale = baseDensity.fontScale * textScaleFactor
                )
            ) {
                MyApplicationTheme(darkTheme = isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MainScreen(viewModel = activeViewModel)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        runCatching { scrapViewModel.handleLaunchIntent(this, intent) }
            .onFailure { Log.e("MainActivity", "New intent routing skipped", it) }
    }

    private fun renderRecoveryScreen(report: String) {
        // Render a standalone recovery screen with zero dependency on custom fonts,
        // ViewModels, Firebase, or MainScreen so a second startup crash cannot hide it.
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF059669),
                    background = Color(0xFFF8FAFC),
                    surface = Color.White,
                    surfaceVariant = Color(0xFFF1F5F9),
                    onSurface = Color(0xFF0F172A),
                    onSurfaceVariant = Color(0xFF475569)
                )
            ) {
                StandaloneStartupRecoveryScreen(
                    report = report,
                    onCopyError = {
                        runCatching {
                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("Malik Mobile IC Crash", report)
                            )
                            Toast.makeText(
                                this@MainActivity,
                                "Error details copied",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onResetCacheAndReopen = {
                        StartupCrashGuard.clearCrashReport(applicationContext)
                        PreferencesManager.clearRecoverableCaches(applicationContext)
                        Toast.makeText(
                            this@MainActivity,
                            "Cache reset. Reopening app...",
                            Toast.LENGTH_SHORT
                        ).show()
                        recreate()
                    },
                    onContinueAnyway = {
                        StartupCrashGuard.clearCrashReport(applicationContext)
                        recreate()
                    }
                )
            }
        }
    }
}

@Composable
private fun StandaloneStartupRecoveryScreen(
    report: String,
    onCopyError: () -> Unit,
    onResetCacheAndReopen: () -> Unit,
    onContinueAnyway: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("startup_crash_recovery_dialog"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Recovery",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "App Recovery / ایپ ریکوری",
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Malik Mobile IC Safe Mode",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Text(
                        text = "Pichli dafa app khulne par error aya tha. Copy Error dabakar details bhej dein ya Reset Cache try karein.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 240.dp)
                    ) {
                        Text(
                            text = report,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Color(0xFF0F172A),
                            modifier = Modifier
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("startup_crash_report_text")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCopyError,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crash_recovery_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Error",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Copy Error", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = onResetCacheAndReopen,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crash_recovery_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Cache",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Reset Cache", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    TextButton(
                        onClick = onContinueAnyway,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("crash_recovery_continue_button")
                    ) {
                        Text("Try Opening App Again / دوبارہ کھولیں", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
