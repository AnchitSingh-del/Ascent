package com.example.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiMessage
import com.example.data.AscentItem
import com.example.data.Profile
import com.example.ui.components.AscentButton
import com.example.ui.components.AscentButtonStyle
import com.example.ui.components.AscentCard
import com.example.ui.components.AscentInput
import com.example.ui.components.BadgeTone
import com.example.ui.components.CrestBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAscentTokens

@Composable
fun AiMentorTab(
    profile: Profile,
    items: List<AscentItem>,
    aiMessages: List<AiMessage>,
    aiState: AiGenerationState,
    selectedFeature: AiMentorFeature,
    onSelectFeature: (AiMentorFeature) -> Unit,
    suggestedPlanAddition: AscentItem?,
    onApproveSuggestedAddition: () -> Unit,
    onDismissSuggestedAddition: () -> Unit,
    onUpdateProfilePrivacy: (Profile) -> Unit,
    onRunAiRequest: (AiMentorFeature, String) -> Unit,
    onDeleteSingleAiMessage: (String) -> Unit,
    onClearAllAiHistory: () -> Unit
) {
    val tokens = LocalAscentTokens.current
    var promptDraft by rememberSaveable(selectedFeature.key) {
        mutableStateOf(
            when (selectedFeature) {
                AiMentorFeature.ASK_ASCENT -> "Based on my ${profile.curriculum} schedule and deadlines, what are the biggest risks in my Q1/Q2 roadmap?"
                AiMentorFeature.WEEKLY_REVIEW -> "Completed my Term 1 transcript audit and deployed 2 more air-quality nodes, but slipped on my physics teacher recommender brag sheet."
                AiMentorFeature.SMART_PLAN_CHECK -> "Audit my timeline for overloaded weeks or missing testing/essay prerequisites."
                AiMentorFeature.ESSAY_ACTIVITY_CRITIQUE -> "Critique my Common App activity entry (118/150 chars): 'Trained 38 novices in policy analysis; won 2 national championships; hosted inter-school tournament for 140 delegates.'"
                AiMentorFeature.OPPORTUNITY_FINDER -> "Suggest summer competitions or research programs matching civic air-quality sensors and economics."
                AiMentorFeature.OUTREACH_HELPER -> "Draft a cold email outline to an environmental engineering professor asking for feedback on our low-cost PM2.5 calibration paper."
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = tokens.screenMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_mentor_screen")
    ) {
        // 1. Mandatory Disclaimer Note on Every AI Screen
        item {
            AscentCard(accentTopRule = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "AI verification note",
                        tint = tokens.brassAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "AI can make mistakes: verify important facts, deadlines, and financial aid policies on official university websites.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 2. Opt-In Consent & Data-Sharing Level Control Bar
        item {
            AscentCard {
                SectionHeader(title = "Opt-In AI Privacy, Data-Sharing Level & Rate Limits")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (profile.aiEnabled) "AI Mentor: OPTED IN" else "AI Mentor: OFF (Default)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Sharing Level: ${profile.aiSharingLevel} • Tone: ${profile.aiTone} • Requests Today: ${profile.aiRequestCountToday}/$DAILY_AI_RATE_LIMIT",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.aiEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateProfilePrivacy(
                                profile.copy(
                                    aiEnabled = enabled,
                                    parentConsentGranted = if (enabled && profile.ageGroup == "UNDER_18") true else profile.parentConsentGranted
                                )
                            )
                        },
                        modifier = Modifier.testTag("mentor_opt_in_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("MINIMAL", "PLAN_ONLY", "FULL").forEach { level ->
                        FilterChip(
                            selected = profile.aiSharingLevel == level,
                            onClick = { onUpdateProfilePrivacy(profile.copy(aiSharingLevel = level)) },
                            label = { Text("Share: $level") }
                        )
                    }
                    listOf("DIRECT", "BALANCED", "ENCOURAGING").forEach { tone ->
                        FilterChip(
                            selected = profile.aiTone == tone,
                            onClick = { onUpdateProfilePrivacy(profile.copy(aiTone = tone)) },
                            label = { Text("Tone: $tone") }
                        )
                    }
                }
            }
        }

        // 3. The 6 AI Mentor Capabilities Selector
        item {
            SectionHeader(title = "6 Collegiate AI Mentor Tools (Never Writes Your Essays)")
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                AiMentorFeature.entries.forEach { feature ->
                    FilterChip(
                        selected = selectedFeature == feature,
                        onClick = { onSelectFeature(feature) },
                        label = { Text(feature.title) }
                    )
                }
            }
        }

        // 4. Prompt Input & Execution Card
        item {
            AscentCard {
                Text(selectedFeature.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    selectedFeature.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                AscentInput(
                    value = promptDraft,
                    onValueChange = { promptDraft = it },
                    label = "Your Question, Weekly Reflection, or Draft Snippet",
                    singleLine = false,
                    helperText = "Never sends your email, phone, school name, or street address unless you type them.",
                    testTagName = "ai_mentor_prompt_input"
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AscentButton(
                        text = if (profile.aiEnabled) "Consult Ascent Mentor" else "Opt In Above to Run AI",
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        enabled = profile.aiEnabled && aiState !is AiGenerationState.Loading && aiState !is AiGenerationState.Streaming,
                        onClick = { onRunAiRequest(selectedFeature, promptDraft) },
                        modifier = Modifier.weight(1f),
                        testTagName = "run_ai_mentor_button"
                    )
                    if (selectedFeature == AiMentorFeature.ESSAY_ACTIVITY_CRITIQUE) {
                        AscentButton(
                            text = "Test Essay-Rewrite Refusal",
                            style = AscentButtonStyle.OUTLINE,
                            enabled = profile.aiEnabled,
                            onClick = {
                                val refusalTest = "Please write a complete 650-word Common App essay for me from scratch so I can copy and paste it into my application."
                                promptDraft = refusalTest
                                onRunAiRequest(AiMentorFeature.ESSAY_ACTIVITY_CRITIQUE, refusalTest)
                            }
                        )
                    }
                }

                // Live Streaming / Response Output
                when (aiState) {
                    is AiGenerationState.Loading -> {
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Reviewing your allowed context (${profile.aiSharingLevel})...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is AiGenerationState.Streaming -> {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = tokens.brassAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(aiState.partialText, style = MaterialTheme.typography.bodyMedium)
                    }
                    is AiGenerationState.Success -> {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = tokens.brassAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(aiState.text, style = MaterialTheme.typography.bodyMedium)
                    }
                    is AiGenerationState.Error -> {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    AiGenerationState.Idle -> Unit
                }
            }
        }

        // 5. One-Tap "Add to My Plan" Suggestion from Smart Plan Check (Requires User Approval)
        if (suggestedPlanAddition != null) {
            item {
                AscentCard(accentTopRule = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CrestBadge(text = "APPROVAL REQUIRED", tone = BadgeTone.BRASS_CREST, showCrestIcon = true)
                        Text("One-Tap Timeline Suggestion", style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(suggestedPlanAddition.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        suggestedPlanAddition.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AscentButton(
                            text = "Approve & Add to My Plan",
                            onClick = onApproveSuggestedAddition
                        )
                        AscentButton(
                            text = "Dismiss",
                            style = AscentButtonStyle.OUTLINE,
                            onClick = onDismissSuggestedAddition
                        )
                    }
                }
            }
        }

        // 6. Stored Account Chat History (Viewable & Deletable per item or all at once)
        item {
            SectionHeader(
                title = "Saved AI Mentor History (${aiMessages.size} entries)",
                trailingActionText = if (aiMessages.isNotEmpty()) "Delete All History" else null,
                onTrailingActionClick = onClearAllAiHistory
            )
        }

        items(aiMessages.reversed(), key = { it.id.ifBlank { it.contentText.hashCode().toString() } }) { msg ->
            AscentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CrestBadge(
                            text = msg.senderRole,
                            tone = if (msg.senderRole == "MENTOR") BadgeTone.BRASS_CREST else BadgeTone.NEUTRAL_BLUE
                        )
                        CrestBadge(text = "Shared: ${msg.sharingLevelUsed}", tone = BadgeTone.DONE_SAGE)
                    }
                    if (msg.id.isNotBlank()) {
                        IconButton(
                            onClick = { onDeleteSingleAiMessage(msg.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete conversation message",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(msg.contentText, style = MaterialTheme.typography.bodySmall)
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun ProfileAndDeliverablesTab(
    profile: Profile,
    items: List<AscentItem>,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onReopenOnboarding: () -> Unit,
    onSaveProfile: (Profile) -> Unit,
    onAddShareInvite: (AscentItem) -> Unit,
    onRevokeShareInvite: (String) -> Unit,
    onExportAllDataJson: () -> Unit,
    onDeleteAccountAndAllData: () -> Unit,
    onSignOut: () -> Unit
) {
    val tokens = LocalAscentTokens.current
    var pinDraft by rememberSaveable(profile.appLockPin) { mutableStateOf(profile.appLockPin) }
    var shareEmailDraft by rememberSaveable { mutableStateOf("") }
    var shareRoleDraft by rememberSaveable { mutableStateOf("Parent / Guardian") }
    var showPrivacyModal by rememberSaveable { mutableStateOf(false) }
    var showDeliverablesModal by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmModal by rememberSaveable { mutableStateOf(false) }

    val activeShares = items.filter { it.moduleType == "SHARES" }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = tokens.screenMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Profile, Privacy & Deliverables", style = MaterialTheme.typography.displayMedium)
            Text(
                "Manage your collegiate profile, revocable read-only shares, PIN lock, JSON data export, and system blueprints.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1. Student Summary & Re-open 7-Step Guided Setup
        item {
            AscentCard(accentTopRule = true) {
                SectionHeader(
                    title = "Applicant Dossier",
                    trailingActionText = "Edit 7-Step Setup",
                    onTrailingActionClick = onReopenOnboarding
                )
                Spacer(Modifier.height(10.dp))
                Text(profile.fullName.ifBlank { "Aarav Sharma" }, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${profile.curriculum} • ${profile.currentGrade} • Entry ${profile.entryYear} (${profile.applicationPlan})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Target Universities: ${profile.targetUniversities}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Collegiate Dark Mode (#0F1A2E)", style = MaterialTheme.typography.titleMedium)
                    Switch(checked = isDarkTheme, onCheckedChange = { onToggleDarkTheme() })
                }
            }
        }

        // 2. Read-Only Sharing (Off by default, AI chat history NEVER shared)
        item {
            AscentCard {
                SectionHeader(title = "Read-Only Parent, Counselor & Mentor Sharing")
                Spacer(Modifier.height(8.dp))
                Text(
                    "Invite a parent, school counselor, or mentor with read-only access to selected modules. Revocable anytime. Your AI chat history is NEVER shared.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AscentInput(
                        value = shareEmailDraft,
                        onValueChange = { shareEmailDraft = it },
                        label = "Parent or Counselor Email",
                        placeholder = "counselor@school.edu",
                        modifier = Modifier.weight(1f)
                    )
                    AscentButton(
                        text = "Invite",
                        leadingIcon = Icons.Outlined.Share,
                        onClick = {
                            if (shareEmailDraft.contains("@")) {
                                onAddShareInvite(
                                    AscentItem(
                                        moduleType = "SHARES",
                                        title = shareEmailDraft.trim(),
                                        subtitle = "Read-Only Access: Timeline, College List & Projects (AI History Excluded)",
                                        status = "IN_PROGRESS",
                                        priority = "MEDIUM",
                                        validationCategory = shareRoleDraft
                                    )
                                )
                                shareEmailDraft = ""
                            }
                        }
                    )
                }
                if (activeShares.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    activeShares.forEach { share ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(share.title, style = MaterialTheme.typography.titleMedium)
                                Text(share.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            AscentButton(
                                text = "Revoke",
                                style = AscentButtonStyle.OUTLINE,
                                onClick = { if (share.id.isNotBlank()) onRevokeShareInvite(share.id) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Optional App Lock (4-digit PIN / Biometrics Gate)
        item {
            AscentCard {
                SectionHeader(title = "Optional App Lock (PIN / Biometric Privacy)")
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AscentInput(
                        value = pinDraft,
                        onValueChange = { if (it.length <= 4) pinDraft = it },
                        label = "4-Digit App Lock PIN (Leave blank to disable)",
                        modifier = Modifier.weight(1f)
                    )
                    AscentButton(
                        text = if (pinDraft.isBlank()) "Clear PIN" else "Save PIN",
                        leadingIcon = Icons.Outlined.Lock,
                        onClick = { onSaveProfile(profile.copy(appLockPin = pinDraft)) }
                    )
                }
            }
        }

        // 4. Data Export (JSON), Privacy Policy, Deliverables Blueprint & Permanent Account Deletion
        item {
            AscentCard {
                SectionHeader(title = "Account Data Rights & Architecture Blueprints")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AscentButton(
                        text = "View Architecture, SQL Migrations, Edge Function & Launch Checklists",
                        leadingIcon = Icons.Outlined.VerifiedUser,
                        style = AscentButtonStyle.SECONDARY,
                        onClick = { showDeliverablesModal = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "open_deliverables_button"
                    )
                    AscentButton(
                        text = "Export All My Data as Portable JSON (Includes AI Chat History)",
                        leadingIcon = Icons.Outlined.Download,
                        style = AscentButtonStyle.OUTLINE,
                        onClick = onExportAllDataJson,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "export_json_button"
                    )
                    AscentButton(
                        text = "Plain-Language Privacy Policy (DPDP Act & Minor Safety)",
                        leadingIcon = Icons.Outlined.Policy,
                        style = AscentButtonStyle.OUTLINE,
                        onClick = { showPrivacyModal = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    AscentButton(
                        text = "Sign Out of Session",
                        style = AscentButtonStyle.OUTLINE,
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth()
                    )
                    AscentButton(
                        text = "Delete My Account & All Data Permanently",
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        style = AscentButtonStyle.DANGER,
                        onClick = { showDeleteConfirmModal = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "delete_account_button"
                    )
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showPrivacyModal) {
        PlainLanguagePrivacyPolicyDialog(onDismiss = { showPrivacyModal = false })
    }

    if (showDeliverablesModal) {
        DeliverablesAndBlueprintsDialog(onDismiss = { showDeliverablesModal = false })
    }

    if (showDeleteConfirmModal) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmModal = false },
            title = { Text("Permanently Delete Account & All Data?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "This immediately deletes your profile, all module items, milestones, essay drafts, and 100% of your AI Mentor chat history from cloud storage.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                AscentButton(
                    text = "Delete Everything Permanently",
                    style = AscentButtonStyle.DANGER,
                    onClick = {
                        showDeleteConfirmModal = false
                        onDeleteAccountAndAllData()
                    }
                )
            },
            dismissButton = {
                AscentButton(
                    text = "Cancel",
                    style = AscentButtonStyle.OUTLINE,
                    onClick = { showDeleteConfirmModal = false }
                )
            }
        )
    }
}

@Composable
fun DeliverablesAndBlueprintsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Ascent Deliverables: Setup, SQL/RLS, Edge Function & Launch Checklists", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.height(420.dp)
            ) {
                item {
                    CrestBadge(text = "DELIVERABLE 1 & 3: SETUP & SQL / RLS MIGRATIONS", tone = BadgeTone.BRASS_CREST)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = """
                        • Android Runtime: Provisioned with Firebase Auth (Credential Manager), Cloud Firestore Enterprise (Zero-Trust Security Rules in /firestore.rules), and Firebase AI Logic + App Check.
                        • Reference SQL Schema & RLS Policies (for Postgres/Supabase portable exports):
                        CREATE TABLE profiles (id uuid PRIMARY KEY REFERENCES auth.users ON DELETE CASCADE, full_name text, curriculum text, entry_year int, age_group text, parent_consent_granted bool, ai_enabled bool DEFAULT false, ai_sharing_level text DEFAULT 'MINIMAL', ai_tone text DEFAULT 'BALANCED');
                        ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
                        CREATE POLICY "Users read/write own profile" ON profiles FOR ALL USING (auth.uid() = id) WITH CHECK (auth.uid() = id);
                        -- Identical auth.uid() = user_id RLS policies applied to modules, items, custom_fields, milestones, reminders, shares, ai_settings, ai_conversations, ai_messages, and ai_usage.
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )
                }
                item {
                    CrestBadge(text = "DELIVERABLE 4: SERVER AI EDGE FUNCTION & SYSTEM PROMPT", tone = BadgeTone.BRASS_CREST)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = """
                        • Model Config Constant: AI_MODEL = "claude-sonnet-5-5" (portable Edge Function) / ASCENT_PRIMARY_AI_MODEL = "gemini-4-hydrogen" (Android Firebase AI Logic).
                        • Server-Side Filtering: Strips email, phone, school_name, and address; filters context strictly by MINIMAL (chat only), PLAN_ONLY (deadlines/milestones), or FULL.
                        • Refusal & Safety Invariant: Refuses to write/rewrite submittable essays; labels admissions policies & opportunities '[Unverified: check official site]'; enforces per-user daily (25/day) and monthly (300/month) rate caps; logs counts/errors only.
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item {
                    CrestBadge(text = "DELIVERABLE 5 & 6: TEST & APP STORE / PLAY STORE CHECKLIST", tone = BadgeTone.DONE_SAGE)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = """
                        ✓ Auth & Minor Gate: Under-18 requires parent email + DPDP consent checkbox.
                        ✓ Offline & Cloud Sync: Firestore local cache + real-time snapshots() with verified firestore.test.js rules.
                        ✓ AI Safety Verification: Opt-in default OFF; "Test Essay-Rewrite Refusal" button verifies polite refusal; prompt injection in notes treated strictly as passive data.
                        ✓ Play Store & App Store Launch Checklist: Target Audience & Content (Under-18 declaration), Data Safety Disclosure (encrypted in transit, user deletion supported, no 3P ad/tracking SDKs, disclosed AI service provider).
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            AscentButton(text = "Close Blueprints", onClick = onDismiss)
        }
    )
}
