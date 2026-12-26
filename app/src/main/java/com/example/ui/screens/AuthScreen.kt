package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.auth.authStateFlow
import com.example.data.auth.getAppSigningSha1
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.signOutFromGoogle
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.ScrapViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

@Composable
fun AdminAuthDialog(
    viewModel: ScrapViewModel,
    isDarkMode: Boolean = false,
    isUrdu: Boolean = false
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
    val isVerifyingAdmin by viewModel.isVerifyingAdmin.collectAsState()
    val adminAuthError by viewModel.adminAuthError.collectAsState()
    val firebaseAuth = remember { runCatching { Firebase.auth }.getOrNull() }
    val authFlow = remember(firebaseAuth) { firebaseAuth?.authStateFlow() }
    val currentUser by if (authFlow != null) {
        authFlow.collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)
    } else {
        remember { mutableStateOf<FirebaseUser?>(null) }
    }

    var isSigningIn by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val existingUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (existingUser != null && !isVerifyingAdmin && adminAuthError == null) {
            viewModel.onAuthStateChanged(context, existingUser)
        }
    }

    val appSha1 by produceState<String?>(initialValue = null, context) {
        value = withContext(Dispatchers.Default) { getAppSigningSha1(context) }
    }

    val cardBg = if (isDarkMode) Color(0xFF0F172A) else Color.White
    val titleColor = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val subColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF475569)
    val combinedError = adminAuthError ?: localError
    val busy = isSigningIn || isVerifyingAdmin

    Dialog(
        onDismissRequest = { viewModel.dismissAdminAuthDialog() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(
                1.dp,
                if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 24.dp)
                .testTag("admin_auth_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header row with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin Google Login",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isUrdu) "ایڈمن پینل لاگ ان" else "ADMIN PANEL LOGIN",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.4.sp
                                ),
                                color = titleColor
                            )
                            Text(
                                text = if (isUrdu)
                                    "صرف ڈیلر و ایڈمن کے لیے • کسٹمرز کے لیے لاگ ان نہیں"
                                else
                                    "Admin / Dealer only • Customers do not need to sign in",
                                fontSize = 11.sp,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.dismissAdminAuthDialog() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("admin_auth_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = subColor
                        )
                    }
                }

                Text(
                    text = if (isUrdu)
                        "لائیو منڈی ریٹس اپڈیٹ کرنے، کسٹمر کھاتہ کھولنے اور ایڈمن پینل استعمال کرنے کے لیے ایڈمن گوگل اکاؤنٹ سے سائن ان کریں:"
                    else
                        "Sign in with your authorized Admin Google account to edit live mandi rates, manage Customer Khata, and access the Admin Control Center:",
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    lineHeight = 17.sp
                )

                AuthFeatureRow(
                    icon = Icons.Default.PriceChange,
                    title = if (isUrdu) "لائیو منڈی ریٹس کنٹرول" else "Live Cloud Rates & Announcements",
                    subtitle = if (isUrdu)
                        "اپڈیٹ کیے گئے ریٹس تمام کسٹمرز کو فوراً نظر آئیں گے"
                    else
                        "Rate changes push immediately to all customers without login",
                    titleColor = titleColor,
                    subColor = subColor
                )
                AuthFeatureRow(
                    icon = Icons.Default.ReceiptLong,
                    title = if (isUrdu) "محفوظ ایڈمن کھاتہ و انوائسز" else "Protected Admin Khata & POS Ledger",
                    subtitle = if (isUrdu)
                        "ادھار اور کسٹمرز کا ریکارڈ صرف ایڈمن گوگل آئی ڈی میں محفوظ"
                    else
                        "Customer balances and invoices stay private to your Admin login",
                    titleColor = titleColor,
                    subColor = subColor
                )
                AuthFeatureRow(
                    icon = Icons.Default.Lock,
                    title = if (isUrdu) "پن کوڈ کی جگہ محفوظ گوگل سیکیورٹی" else "Verified Google Security (No PIN Leak)",
                    subtitle = if (isUrdu)
                        "کوئی کسٹمر یا غیر مجاز شخص ریٹس یا کھاتہ تبدیل نہیں کر سکتا"
                    else
                        "Replaces static PIN codes with verified Google Admin protection",
                    titleColor = titleColor,
                    subColor = subColor
                )

                if (!combinedError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = combinedError,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                            val activeUser = currentUser
                            val sha1ForError = appSha1
                            if (activeUser == null && !sha1ForError.isNullOrBlank() &&
                                (combinedError.contains("SHA-1", ignoreCase = true) || combinedError.contains("28444"))
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        if (cm != null) {
                                            cm.setPrimaryClip(ClipData.newPlainText("App SHA-1", sha1ForError))
                                            Toast.makeText(context, "SHA-1 copied!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy SHA-1", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (activeUser != null) {
                                Text(
                                    text = "Account: ${activeUser.email ?: activeUser.uid}",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            if (cm != null) {
                                                cm.setPrimaryClip(ClipData.newPlainText("Admin UID", activeUser.uid))
                                                Toast.makeText(context, "UID copied!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy UID", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            localError = null
                                            if (credentialManager != null) {
                                                signOutFromGoogle(
                                                    credentialManager = credentialManager,
                                                    scope = coroutineScope,
                                                    onBeforeSignOut = {
                                                        com.example.data.repository.CustomerAnalyticsManager
                                                            .detachSignedInUserBeforeSignOut(context)
                                                    }
                                                )
                                            } else {
                                                runCatching { Firebase.auth.signOut() }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Logout,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isUrdu) "اکاؤنٹ بدلیں" else "Switch Account",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (credentialManager == null) {
                            localError = "Google Sign-In service is unavailable on this device."
                            return@Button
                        }
                        val previousUid = currentUser?.uid
                        isSigningIn = true
                        localError = null
                        viewModel.clearAdminAuthError()
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                                val signedInUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                                if (signedInUser != null && signedInUser.uid == previousUid) {
                                    viewModel.onAuthStateChanged(context, signedInUser)
                                }
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                localError = msg
                            },
                            scope = coroutineScope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !busy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isVerifyingAdmin) {
                                if (isUrdu) "ایڈمن تصدیق ہو رہی ہے..." else "Verifying Admin Access..."
                            } else {
                                if (isUrdu) "سائن ان ہو رہا ہے..." else "Signing in..."
                            },
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isUrdu) "گوگل کے ساتھ ایڈمن سائن ان کریں" else "Sign in with Google",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = if (isUrdu)
                        "نوٹ: عام کسٹمرز بغیر لاگ ان کے ریٹس اور آئی سی چیکر استعمال کر سکتے ہیں"
                    else
                        "Customers use all live rates & IC tools freely with no login required.",
                    fontSize = 10.5.sp,
                    color = subColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                val dialogSha1 = appSha1
                if (!dialogSha1.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("App SHA-1", dialogSha1))
                                Toast.makeText(context, "SHA-1 copied: $dialogSha1", Toast.LENGTH_LONG).show()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, subColor.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("copy_app_sha1_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy App SHA-1",
                            tint = subColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "لاگ ان مسئلہ؟ ایپ SHA-1 کاپی کریں" else "Login issue? Copy App SHA-1",
                            fontSize = 11.sp,
                            color = subColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color,
    subColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(EmeraldPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = titleColor
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = subColor,
                lineHeight = 15.sp
            )
        }
    }
}
