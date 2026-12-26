package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private const val TAG = "Auth"

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (e: Exception) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No authorized Google credential for silent sign-in: ${e.message}")
            onUnauthenticated()
        } catch (e: Exception) {
            Log.d(TAG, "Silent auto sign-in unavailable: ${e.message}")
            onUnauthenticated()
        }
    }
}

fun getAppSigningSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val pkg = context.packageName
    val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = info.signingInfo ?: return@runCatching null
        val sig = if (signingInfo.hasMultipleSigners()) {
            signingInfo.apkContentsSigners.firstOrNull()
        } else {
            signingInfo.signingCertificateHistory.firstOrNull()
        }
        sig?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return@runCatching null
    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

private fun isSha1ConfigError(rawMessage: String): Boolean {
    val lower = rawMessage.lowercase()
    return "28444" in lower ||
        "developer console" in lower ||
        "developer_error" in lower ||
        "apiexception: 10" in lower ||
        "code 10" in lower ||
        "reauth failed" in lower ||
        "sha-1" in lower ||
        "sha1" in lower
}

private fun formatSignInError(context: Context, error: Throwable): String {
    val raw = error.localizedMessage ?: error.message.orEmpty()
    if (error is FirebaseNetworkException || "network" in raw.lowercase() || "unable to resolve host" in raw.lowercase()) {
        return "Internet connection error. Network check karein aur dobara koshish karein."
    }
    if (error is FirebaseAuthException) {
        when (error.errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                return "Google Sign-In is disabled in Firebase Console (Authentication → Sign-in method → Google enable karein)."
            "ERROR_USER_DISABLED" ->
                return "Yeh Google account disabled hai."
        }
    }
    if (isSha1ConfigError(raw)) {
        val sha1 = getAppSigningSha1(context)
        return if (!sha1.isNullOrBlank()) {
            "Google Sign-In setup error (SHA-1 mismatch / 28444). Is app ka SHA-1 Firebase Console → Project Settings → Android App mein add karein:\n$sha1"
        } else {
            "Google Sign-In setup error (SHA-1 mismatch / 28444). Release APK keystore SHA-1 Firebase Console mein add karein."
        }
    }
    if (error is GetCredentialUnsupportedException || error is GetCredentialProviderConfigurationException) {
        return "Google Play Services Sign-In is device par available nahi hai. Play Services update karein aur Google account add karein."
    }
    return raw.ifBlank { "Google Sign-In failed. Baraye meherbani dobara koshish karein." }
}

private fun isUserInitiatedCancel(rawMessage: String): Boolean {
    val lower = rawMessage.lowercase().trim()
    if (lower.isEmpty()) return true
    return "activity is cancelled by the user" in lower ||
        "activity is canceled by the user" in lower ||
        "user canceled" in lower ||
        "user cancelled" in lower ||
        "cancelled by the user" in lower ||
        "canceled by the user" in lower ||
        "dismissed" in lower
}

private fun handleCredentialCancellation(
    context: Context,
    error: GetCredentialCancellationException,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    val combinedMsg = listOfNotNull(
        error.errorMessage?.toString()?.takeIf { it.isNotBlank() },
        error.message?.takeIf { it.isNotBlank() }
    ).distinct().joinToString(" | ")
    Log.w(TAG, "Google Sign-In flow cancelled or dismissed: type=${error.type}, msg=$combinedMsg", error)
    when {
        isSha1ConfigError(combinedMsg) -> onAuthError(formatSignInError(context, error))
        !isUserInitiatedCancel(combinedMsg) -> {
            val sha1 = getAppSigningSha1(context)
            val shaSuffix = if (!sha1.isNullOrBlank()) "\nApp SHA-1: $sha1" else ""
            onAuthError("Google Sign-In stopped: $combinedMsg$shaSuffix")
        }
        else -> onAuthCancelled()
    }
}

private suspend fun completeGoogleCredentialSignIn(credential: androidx.credentials.Credential): Result<Unit> {
    return if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        Result.success(Unit)
    } else {
        Result.failure(IllegalStateException("Unexpected credential type returned by Google Sign-In"))
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (e: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id is empty")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        val activityContext = context.findActivity()
        if (activityContext == null) {
            onAuthError("Google Sign-In requires an Activity context.")
            return@launch
        }
        val activeCredentialManager = runCatching { CredentialManager.create(activityContext) }
            .getOrDefault(credentialManager)

        try {
            val result = activeCredentialManager.getCredential(activityContext, request)
            val signInResult = completeGoogleCredentialSignIn(result.credential)
            if (signInResult.isSuccess) {
                onAuthSuccess()
            } else {
                onAuthError(signInResult.exceptionOrNull()?.localizedMessage ?: "Unexpected credential type returned by Google Sign-In")
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: GetCredentialCancellationException) {
            handleCredentialCancellation(context, e, onAuthError, onAuthCancelled)
        } catch (primaryFallbackError: Exception) {
            val primaryMsg = primaryFallbackError.localizedMessage ?: primaryFallbackError.message.orEmpty()
            val shouldFallback = !isSha1ConfigError(primaryMsg) && (
                primaryFallbackError is NoCredentialException ||
                    primaryFallbackError is GetCredentialUnsupportedException ||
                    primaryFallbackError is GetCredentialProviderConfigurationException
                )
            if (!shouldFallback) {
                Log.e(TAG, "Google Sign-In failed", primaryFallbackError)
                onAuthError(formatSignInError(context, primaryFallbackError))
                return@launch
            }
            Log.w(TAG, "Primary Google Sign-In unavailable (${primaryFallbackError::class.simpleName}); trying GetGoogleIdOption fallback", primaryFallbackError)
            try {
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                val fallbackResult = activeCredentialManager.getCredential(activityContext, fallbackRequest)
                val signInResult = completeGoogleCredentialSignIn(fallbackResult.credential)
                if (signInResult.isSuccess) {
                    onAuthSuccess()
                } else {
                    onAuthError(signInResult.exceptionOrNull()?.localizedMessage ?: "Unexpected credential type returned by Google Sign-In")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (fe: GetCredentialCancellationException) {
                handleCredentialCancellation(context, fe, onAuthError, onAuthCancelled)
            } catch (fe: NoCredentialException) {
                Log.w(TAG, "No Google account/credential available on device (fallback): ${fe.message}", fe)
                onAuthError("Is phone/emulator mein koi Google account nahi mila. Settings → Accounts mein Google account add karein aur dobara koshish karein.")
            } catch (fe: Exception) {
                Log.e(TAG, "Google Sign-In fallback failed", fe)
                onAuthError(formatSignInError(context, fe))
            }
        }
    }
}

fun signOutFromGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onBeforeSignOut: (suspend () -> Unit)? = null,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                onBeforeSignOut?.invoke()
            } catch (e: Exception) {
                Log.w(TAG, "Pre-sign-out hook failed: ${e.message}")
            }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
