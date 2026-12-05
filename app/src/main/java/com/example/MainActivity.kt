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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
        runCatching { FirebaseApp.initializeApp(applicationContext) }
            .onFailure { Log.e("MainActivity", "FirebaseApp init skipped", it) }
        runCatching { com.example.util.configureAppCheck(this, intent) }
            .onFailure { Log.e("MainActivity", "AppCheck init skipped", it) }
        enableEdgeToEdge()
        runCatching { scrapViewModel.loadLocalPreferences(this) }
            .onFailure { Log.e("MainActivity", "Local preferences init failed", it) }
        setContent {
            val isDarkMode by scrapViewModel.isDarkMode.collectAsStateWithLifecycle()
            val textScaleFactor by scrapViewModel.textScaleFactor.collectAsStateWithLifecycle()
            var pendingCrashReport by remember {
                mutableStateOf(StartupCrashGuard.getPendingCrashReport(applicationContext))
            }
            val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
            val currentUser by if (firebaseAuth != null) {
                firebaseAuth.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)
            } else {
                remember { mutableStateOf<FirebaseUser?>(null) }
            }

            LaunchedEffect(currentUser?.uid) {
                runCatching {
                    scrapViewModel.onAuthStateChanged(this@MainActivity, currentUser)
                }.onFailure {
                    Log.e("MainActivity", "Auth state sync skipped", it)
                }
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

                        pendingCrashReport?.let { crashReport ->
                            StartupRecoveryDialog(
                                report = crashReport,
                                onCopyError = {
                                    runCatching {
                                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(
                                            ClipData.newPlainText("Malik Mobile IC Crash", crashReport)
                                        )
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Error details copied",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onResetCache = {
                                    StartupCrashGuard.clearCrashReport(applicationContext)
                                    PreferencesManager.clearRecoverableCaches(applicationContext)
                                    runCatching { scrapViewModel.loadLocalPreferences(this@MainActivity) }
                                    pendingCrashReport = null
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Cache reset successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onDismiss = {
                                    StartupCrashGuard.clearCrashReport(applicationContext)
                                    pendingCrashReport = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StartupRecoveryDialog(
    report: String,
    onCopyError: () -> Unit,
    onResetCache: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("startup_crash_recovery_dialog"),
        title = {
            Text(
                text = "App Recovery / ایپ ریکوری",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "A previous launch error was caught. You can reset cached data or copy details to report it.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                ) {
                    Text(
                        text = report,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyError,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crash_recovery_copy_button")
                    ) {
                        Text("Copy Error", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onResetCache,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crash_recovery_reset_button")
                    ) {
                        Text("Reset Cache", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("crash_recovery_continue_button")
            ) {
                Text("Continue")
            }
        }
    )
}
