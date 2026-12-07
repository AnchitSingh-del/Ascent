package com.example.ui

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.components.AscentButton
import com.example.ui.components.AscentButtonStyle
import com.example.ui.components.AscentCard
import com.example.ui.components.AscentInput
import com.example.ui.components.BadgeTone
import com.example.ui.components.CrestBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAscentTokens
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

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
    } catch (_: Exception) {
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
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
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
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val activity = context as? Activity
            if (activity == null) {
                onAuthError("Unable to launch Google Sign-In sheet from non-Activity context.")
                return@launch
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed")
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onAuthSuccess: (ageGroup: String, parentEmail: String, parentConsent: Boolean) -> Unit,
    onEnterPreviewGuestView: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val tokens = LocalAscentTokens.current

    var selectedAgeGroup by rememberSaveable { mutableStateOf("UNDER_18") }
    var parentGuardianEmail by rememberSaveable { mutableStateOf("") }
    var parentConsentChecked by rememberSaveable { mutableStateOf(false) }
    var privacyAccepted by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    val canProceedWithSignIn = privacyAccepted &&
        (selectedAgeGroup == "ADULT_18_PLUS" || (parentConsentChecked && parentGuardianEmail.contains("@")))

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                onAuthSuccess(selectedAgeGroup, parentGuardianEmail, parentConsentChecked)
            },
            onUnauthenticated = {},
            scope = scope
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = tokens.screenMargin, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar with Theme Toggle & Privacy Link
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CrestBadge(
                        text = "COLLEGIATE EDITION",
                        tone = BadgeTone.BRASS_CREST,
                        showCrestIcon = true
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { showPrivacyDialog = true },
                            modifier = Modifier.testTag("open_privacy_policy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Policy,
                                contentDescription = "Plain-language privacy policy",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Privacy Policy", style = MaterialTheme.typography.labelLarge)
                        }
                        IconButton(
                            onClick = onToggleDarkTheme,
                            modifier = Modifier.testTag("auth_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = "Toggle light and dark theme"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Ascent Heraldic Crest Logo + Serif Wordmark
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(2.dp, tokens.brassAccent, RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ascent_crest_icon_1796578083131),
                        contentDescription = "Ascent collegiate crest mark",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Ascent",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "A calm, structured sanctuary for your college applications.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(
                    modifier = Modifier.width(84.dp),
                    thickness = 1.5.dp,
                    color = tokens.brassAccent
                )
                Spacer(Modifier.height(22.dp))

                // Age Gate & Minor Protection Card (DPDP Act & Global Minor Safety)
                AscentCard(
                    accentTopRule = true,
                    testTagName = "age_gate_consent_card"
                ) {
                    SectionHeader(title = "1. Student Age Verification & DPDP Consent")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Because many applicants are under 18, Ascent enforces strict data minimization: zero ads, zero third-party trackers, and never selling student data.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    // Under 18 vs 18+ selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedAgeGroup = "UNDER_18" }
                            .padding(vertical = 6.dp)
                    ) {
                        RadioButton(
                            selected = selectedAgeGroup == "UNDER_18",
                            onClick = { selectedAgeGroup = "UNDER_18" }
                        )
                        Column {
                            Text(
                                text = "I am under 18 years old (High School Applicant)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Requires verifiable parent/guardian consent under India's DPDP Act & minor privacy standards.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedAgeGroup = "ADULT_18_PLUS" }
                            .padding(vertical = 6.dp)
                    ) {
                        RadioButton(
                            selected = selectedAgeGroup == "ADULT_18_PLUS",
                            onClick = { selectedAgeGroup = "ADULT_18_PLUS" }
                        )
                        Column {
                            Text(
                                text = "I am 18 or older (Student, Parent, or Counselor)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Can self-authorize account storage and optional AI Mentor settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (selectedAgeGroup == "UNDER_18") {
                        Spacer(Modifier.height(10.dp))
                        AscentInput(
                            value = parentGuardianEmail,
                            onValueChange = { parentGuardianEmail = it },
                            label = "Parent or Guardian Email (Required for Under-18)",
                            placeholder = "parent.guardian@example.com",
                            helperText = "Used solely to record verifiable parental consent; never shared with AI or marketers.",
                            testTagName = "parent_email_input"
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { parentConsentChecked = !parentConsentChecked }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(
                                checked = parentConsentChecked,
                                onCheckedChange = { parentConsentChecked = it },
                                modifier = Modifier.testTag("parent_consent_checkbox")
                            )
                            Text(
                                text = "My parent/guardian has reviewed Ascent's Plain-Language Privacy Policy and consents to storing my college plan.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { privacyAccepted = !privacyAccepted }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = privacyAccepted,
                            onCheckedChange = { privacyAccepted = it },
                            modifier = Modifier.testTag("privacy_terms_checkbox")
                        )
                        Text(
                            text = "I agree to minimal data collection (no ads, no tracking SDKs; AI Mentor remains OFF until I explicitly opt in).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Google Sign-In & Cloud Sync Card
                AscentCard(testTagName = "google_signin_card") {
                    SectionHeader(title = "2. Authenticate & Enable Cloud Sync")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Sign in with Google to synchronize your roadmap across devices with per-user Row-Level Security (only you can read or write your rows).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))

                    if (!canProceedWithSignIn) {
                        Text(
                            text = if (selectedAgeGroup == "UNDER_18") {
                                "Please enter a valid parent/guardian email and check both consent boxes above to enable Sign-In."
                            } else {
                                "Please check the privacy agreement box above to enable Sign-In."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.statusSoon
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    if (isLoading) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                    } else {
                        AscentButton(
                            text = "Sign in with Google",
                            leadingIcon = Icons.Outlined.VerifiedUser,
                            enabled = canProceedWithSignIn,
                            onClick = {
                                authError = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess(selectedAgeGroup, parentGuardianEmail, parentConsentChecked)
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        authError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "google_sign_in_button"
                        )
                    }

                    if (authError != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = tokens.hairlineBorder)
                    Spacer(Modifier.height(12.dp))

                    // Interactive Design Review Mode button so the user can inspect Login, Onboarding & Home Dashboard immediately even on an emulator without a Google Account configured
                    AscentButton(
                        text = "Preview Guided Onboarding & Home Dashboard",
                        leadingIcon = Icons.Outlined.AccountBalance,
                        style = AscentButtonStyle.OUTLINE,
                        onClick = onEnterPreviewGuestView,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "preview_dashboard_button"
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showPrivacyDialog) {
        PlainLanguagePrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
fun PlainLanguagePrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Ascent Plain-Language Privacy Policy",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CrestBadge(
                    text = "DPDP ACT & MINOR SAFETY COMPLIANT",
                    tone = BadgeTone.DONE_SAGE,
                    showCrestIcon = true
                )
                Text(
                    text = "1. What We Collect & Why: We store only the academic profile, deadlines, projects, and essay drafts you enter so you can organize your college applications.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "2. Zero Ads, Zero Trackers, Never Sold: Ascent includes no advertising SDKs, no third-party behavioral trackers, and never sells or rents student data.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "3. Under-18 & DPDP Act Protections: For applicants under 18, verifiable parent/guardian consent is required at sign-up and before enabling the AI Mentor.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "4. Opt-In AI Processing & Disclosed Service Provider: AI Mentor is OFF by default. When you opt in, only the minimum data matching your chosen Data-Sharing Level (Minimal, Plan-Only, or Full) is sent. Your email, phone number, school name, and address are never automatically attached. In cloud deployments, AI requests are processed by our disclosed AI provider (Firebase AI Logic / Gemini or Anthropic Claude via server Edge Function under your deployment setup) without training on your personal application essays.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "5. Full Data Portability & Permanent Deletion: You can export 100% of your data (including AI chat history) as JSON or permanently delete your account and all cloud records anytime in Profile & Settings.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            AscentButton(
                text = "Close",
                onClick = onDismiss
            )
        }
    )
}
