package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.data.FirebaseBackendConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.Locale

private const val AUTH_TAG = "Auth"
private const val DETACHED_AUTH_MESSAGE =
    "Firebase Auth is not configured. Add google-services.json to enable Google Sign-In."
private const val MISSING_OAUTH_CLIENT_MESSAGE =
    "Google Sign-In OAuth client is missing in google-services.json. Add your SHA-1 fingerprint and enable Google Sign-In in Firebase Console, then update google-services.json."

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    val auth = FirebaseBackendConfig.authOrNull(context)
    val clientId = FirebaseBackendConfig.defaultWebClientIdOrNull(context)
    if (auth == null || clientId == null) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }

    val activity = context.findActivity()
    if (activity == null) {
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
    val promptContext = MutableContextWrapper(activity)

    scope.launch {
        try {
            val cred = credentialManager.getCredential(promptContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onUnauthenticated()
                }
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(AUTH_TAG, "Auto sign-in skipped: ${e.message}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String) -> Unit = {},
) {
    val auth = FirebaseBackendConfig.authOrNull(context)
    if (auth == null) {
        onAuthError(DETACHED_AUTH_MESSAGE)
        return
    }
    val clientId = FirebaseBackendConfig.defaultWebClientIdOrNull(context)
    if (clientId == null) {
        onAuthError(MISSING_OAUTH_CLIENT_MESSAGE)
        return
    }

    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In from this context.")
        return
    }

    val promptContext = MutableContextWrapper(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val credResult = try {
                credentialManager.getCredential(promptContext, primaryRequest)
            } catch (primaryEx: NoCredentialException) {
                Log.w(AUTH_TAG, "GetSignInWithGoogleOption returned NoCredentialException; trying GetGoogleIdOption", primaryEx)
                requestWithGoogleIdFallback(credentialManager, promptContext, clientId)
            } catch (primaryEx: GetCredentialUnsupportedException) {
                Log.w(AUTH_TAG, "GetSignInWithGoogleOption unsupported; trying GetGoogleIdOption", primaryEx)
                requestWithGoogleIdFallback(credentialManager, promptContext, clientId)
            }

            val cred = credResult.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdCredential = GoogleIdTokenCredential.createFrom(cred.data)
                val token = googleIdCredential.idToken
                if (token.isBlank()) {
                    onAuthError("Google returned an empty ID token. Please try another account.")
                    return@launch
                }
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("Firebase Authentication completed without an active user session. Please try again.")
                }
            } else {
                onAuthError("Unexpected credential type returned (${cred.type}).")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            val detail = extractCredentialErrorDetail(e)
            Log.w(AUTH_TAG, "Google Sign-In cancelled/aborted: type=${e.type}, detail=$detail", e)
            val sha1Hint = getSigningSha1Fingerprint(context)
            if (looksLikeTechnicalCredentialAbort(detail)) {
                onAuthError(
                    buildSha1ConfigErrorMessage(
                        reason = detail,
                        packageName = context.packageName,
                        sha1 = sha1Hint,
                    )
                )
            } else {
                val suffix = if (detail.isNotBlank()) " ($detail)" else ""
                val shaLine = if (sha1Hint != null) {
                    " App SHA-1: $sha1Hint."
                } else {
                    ""
                }
                onAuthCancelled(
                    "Google Sign-In did not complete$suffix. If you selected an email and registration failed, ensure Google Sign-In is enabled in Firebase Console and this build's SHA-1 is registered.$shaLine"
                )
            }
        } catch (e: NoCredentialException) {
            val detail = extractCredentialErrorDetail(e)
            Log.w(AUTH_TAG, "No Google credential available: $detail", e)
            onAuthError(
                "No Google account credential could be used${if (detail.isNotBlank()) " ($detail)" else ""}. Make sure a Google account is signed in on your device and 'Sign in with Google' prompts are enabled in Google settings."
            )
        } catch (e: GetCredentialInterruptedException) {
            val detail = extractCredentialErrorDetail(e)
            Log.w(AUTH_TAG, "Google Sign-In interrupted: $detail", e)
            onAuthError("Google Sign-In was interrupted${if (detail.isNotBlank()) " ($detail)" else ""}. Please tap again to retry.")
        } catch (e: GetCredentialProviderConfigurationException) {
            val detail = extractCredentialErrorDetail(e)
            Log.e(AUTH_TAG, "Credential provider configuration error: $detail", e)
            onAuthError("Google Play Services Credential Manager is unavailable or outdated on this device${if (detail.isNotBlank()) " ($detail)" else ""}.")
        } catch (e: GetCredentialCustomException) {
            val detail = extractCredentialErrorDetail(e)
            val sha1Hint = getSigningSha1Fingerprint(context)
            Log.e(AUTH_TAG, "Custom credential error type=${e.type}: $detail", e)
            onAuthError(
                buildSha1ConfigErrorMessage(
                    reason = "${e.type}${if (detail.isNotBlank()) ": $detail" else ""}",
                    packageName = context.packageName,
                    sha1 = sha1Hint,
                )
            )
        } catch (e: GetCredentialException) {
            val detail = extractCredentialErrorDetail(e)
            val sha1Hint = getSigningSha1Fingerprint(context)
            Log.e(AUTH_TAG, "Credential Manager error type=${e.type}: $detail", e)
            onAuthError(
                buildSha1ConfigErrorMessage(
                    reason = detail.ifBlank { e.type },
                    packageName = context.packageName,
                    sha1 = sha1Hint,
                )
            )
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(AUTH_TAG, "Failed to parse Google ID token", e)
            onAuthError("Could not verify the Google ID token returned by your device (${e.localizedMessage ?: "invalid format"}). Update Google Play Services and try again.")
        } catch (e: FirebaseAuthException) {
            Log.e(AUTH_TAG, "Firebase Auth signInWithCredential failed: code=${e.errorCode}", e)
            onAuthError(mapFirebaseAuthError(e))
        } catch (e: FirebaseNetworkException) {
            Log.e(AUTH_TAG, "Firebase network error during sign-in", e)
            onAuthError("Network error while registering with Firebase. Check your internet connection and try again.")
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

private suspend fun requestWithGoogleIdFallback(
    credentialManager: CredentialManager,
    promptContext: Context,
    clientId: String,
) = credentialManager.getCredential(
    promptContext,
    GetCredentialRequest.Builder()
        .addCredentialOption(
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(false)
                .build()
        )
        .build()
)

private fun extractCredentialErrorDetail(e: GetCredentialException): String {
    return (e.errorMessage?.toString() ?: e.message.orEmpty()).trim()
}

private fun looksLikeTechnicalCredentialAbort(detail: String): Boolean {
    if (detail.isBlank()) return false
    val lower = detail.lowercase(Locale.US)
    if (lower.contains("developer") ||
        lower.contains("caller") ||
        lower.contains("unauthorized") ||
        lower.contains("reauth") ||
        lower.contains("sync account") ||
        lower.contains("configuration") ||
        lower.contains("internal error") ||
        lower.contains("network") ||
        lower.contains("timeout") ||
        lower.contains("failed") ||
        lower.contains("28444") ||
        lower.contains("[16]") ||
        lower.contains("[10]") ||
        lower.contains("16:") ||
        lower.contains("10:")
    ) {
        return true
    }
    return false
}

private fun buildSha1ConfigErrorMessage(
    reason: String,
    packageName: String,
    sha1: String?,
): String {
    val cleanReason = reason.ifBlank { "Google OAuth authorization failed" }
    val shaLine = if (sha1 != null) {
        "\nPackage: $packageName\nCurrent APK SHA-1: $sha1"
    } else {
        "\nPackage: $packageName"
    }
    return "Google Sign-In failed ($cleanReason). Ensure Google Sign-In is enabled in Firebase Console and this APK's SHA-1 fingerprint is added to Firebase Project Settings.$shaLine"
}

private fun mapFirebaseAuthError(e: FirebaseAuthException): String {
    return when (e.errorCode) {
        "ERROR_OPERATION_NOT_ALLOWED" ->
            "Google Sign-In is disabled in Firebase Console. Enable Google under Authentication > Sign-in method."
        "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_USER_TOKEN" ->
            "Firebase rejected the Google credential (${e.errorCode}). Check your Web Client ID and SHA-1 settings in Firebase Console."
        "ERROR_USER_DISABLED" ->
            "This Google account has been disabled in Firebase Authentication."
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
            "An account already exists with this email using a different sign-in provider."
        else ->
            "Firebase Auth failed (${e.errorCode}): ${e.localizedMessage ?: "Please try again."}"
    }
}

@Suppress("DEPRECATION")
private fun getSigningSha1Fingerprint(context: Context): String? {
    return runCatching {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.let { signingInfo ->
                if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            }
        } else {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            info.signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return@runCatching null
        val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
        digest.joinToString(":") { byte -> "%02X".format(byte) }
    }.getOrNull()
}

fun performSignOut(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                FirebaseBackendConfig.authOrNull(context)?.signOut()
                onSignOutComplete()
            }
        }
    }
}
