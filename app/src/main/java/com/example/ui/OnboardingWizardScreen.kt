package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ModuleCatalog
import com.example.data.Profile
import com.example.ui.components.AscentButton
import com.example.ui.components.AscentButtonStyle
import com.example.ui.components.AscentCard
import com.example.ui.components.AscentInput
import com.example.ui.components.BadgeTone
import com.example.ui.components.CrestBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAscentTokens

private val SAMPLE_UNIVERSITIES = listOf(
    "Columbia University",
    "University of Oxford",
    "Ashoka University",
    "Stanford University",
    "Cornell University",
    "University of Cambridge",
    "University of Michigan",
    "Imperial College London",
    "UC Berkeley",
    "National University of Singapore (NUS)",
    "Carnegie Mellon University",
    "University of Toronto"
)

private val CURRICULUM_OPTIONS = listOf("ISC", "ICSE", "CBSE", "IB", "A-Levels", "AP", "Other")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: Profile,
    onSaveProgress: (Profile, Boolean) -> Unit,
    onFinishOnboarding: (Profile) -> Unit
) {
    val tokens = LocalAscentTokens.current

    var currentStep by rememberSaveable { mutableIntStateOf(initialProfile.onboardingStep.toInt().coerceIn(1, 7)) }
    var fullName by rememberSaveable { mutableStateOf(initialProfile.fullName.ifBlank { "Aarav Sharma" }) }
    var country by rememberSaveable { mutableStateOf(initialProfile.country.ifBlank { "India" }) }
    var schoolName by rememberSaveable { mutableStateOf(initialProfile.schoolName.ifBlank { "St. Xavier's Collegiate School" }) }
    var curriculum by rememberSaveable { mutableStateOf(initialProfile.curriculum.ifBlank { "ISC" }) }
    var currentGrade by rememberSaveable { mutableStateOf(initialProfile.currentGrade.ifBlank { "Grade 11" }) }
    var graduationYearText by rememberSaveable { mutableStateOf(initialProfile.graduationYear.toString()) }
    var entryYearText by rememberSaveable { mutableStateOf(initialProfile.entryYear.toString()) }
    var applicationPlan by rememberSaveable { mutableStateOf(initialProfile.applicationPlan.ifBlank { "ED + RD" }) }
    var intendedMajors by rememberSaveable { mutableStateOf(initialProfile.intendedMajors) }
    var targetUniversities by rememberSaveable { mutableStateOf(initialProfile.targetUniversities) }
    var uniSearchQuery by rememberSaveable { mutableStateOf("") }
    var needsFinancialAid by rememberSaveable { mutableStateOf(initialProfile.needsFinancialAid) }
    var flagshipInterests by rememberSaveable { mutableStateOf(initialProfile.flagshipInterests) }
    var enabledModulesCsv by rememberSaveable { mutableStateOf(initialProfile.enabledModulesCsv) }
    var customModuleDraft by rememberSaveable { mutableStateOf("") }
    var aiEnabled by rememberSaveable { mutableStateOf(initialProfile.aiEnabled) } // Default OFF
    var aiSharingLevel by rememberSaveable { mutableStateOf(initialProfile.aiSharingLevel.ifBlank { "MINIMAL" }) }
    var aiTone by rememberSaveable { mutableStateOf(initialProfile.aiTone.ifBlank { "BALANCED" }) }
    var parentConsentGranted by rememberSaveable { mutableStateOf(initialProfile.parentConsentGranted) }

    fun snapshotProfile(step: Int, completed: Boolean): Profile {
        val gradYr = graduationYearText.toLongOrNull() ?: 2028L
        val entYr = entryYearText.toLongOrNull() ?: 2028L
        return initialProfile.copy(
            fullName = fullName,
            country = country,
            schoolName = schoolName,
            curriculum = curriculum,
            currentGrade = currentGrade,
            graduationYear = gradYr,
            entryYear = entYr,
            applicationPlan = applicationPlan,
            intendedMajors = intendedMajors,
            targetUniversities = targetUniversities,
            needsFinancialAid = needsFinancialAid,
            flagshipInterests = flagshipInterests,
            enabledModulesCsv = enabledModulesCsv,
            onboardingStep = step.toLong(),
            onboardingCompleted = completed,
            aiEnabled = aiEnabled && (initialProfile.ageGroup == "ADULT_18_PLUS" || parentConsentGranted),
            aiSharingLevel = aiSharingLevel,
            aiTone = aiTone,
            parentConsentGranted = parentConsentGranted
        )
    }

    BackHandler(enabled = currentStep > 1) {
        val prev = (currentStep - 1).coerceAtLeast(1)
        currentStep = prev
        onSaveProgress(snapshotProfile(prev, false), false)
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = tokens.screenMargin, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                // Header: Back Button, Step Counter, Skip Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        TextButton(
                            onClick = {
                                val prev = (currentStep - 1).coerceAtLeast(1)
                                currentStep = prev
                                onSaveProgress(snapshotProfile(prev, false), false)
                            },
                            modifier = Modifier.testTag("onboarding_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Previous onboarding step",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Back")
                        }
                    } else {
                        CrestBadge(text = "GUIDED SETUP", tone = BadgeTone.BRASS_CREST)
                    }

                    Text(
                        text = "STEP $currentStep OF 7",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = {
                            val completedProfile = snapshotProfile(7, true)
                            onFinishOnboarding(completedProfile)
                        },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip for now")
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Progress bar
                LinearProgressIndicator(
                    progress = { currentStep / 7f },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = tokens.hairlineBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(Modifier.height(16.dp))

                // Animated Step Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                        },
                        label = "onboarding_step_transition"
                    ) { step ->
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            when (step) {
                                1 -> {
                                    Text(
                                        text = "Welcome to Ascent",
                                        style = MaterialTheme.typography.displayMedium
                                    )
                                    Text(
                                        text = "Three principles that guide your application journey:",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.img_collegiate_library_banner_1796578082662),
                                        contentDescription = "Collegiate reading room banner",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(145.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(14.dp))
                                    )
                                    AscentCard(accentTopRule = true) {
                                        Text("I. One Calm Ledger for Every Requirement", style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Track ISC, CBSE, IB, A-Levels, or AP coursework alongside flagship projects, standardized testing, and Common App activities in one place.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AscentCard {
                                        Text("II. Built for Depth & External Validation", style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Log quarterly project milestones, faculty outreach, user metrics, and essay drafts with 150-character Common App counters.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AscentCard {
                                        Text("III. Privacy-First, Opt-In AI Mentorship", style = MaterialTheme.typography.titleLarge)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Your AI Mentor is OFF by default. When enabled, it critiques clarity and timeline gaps honestly without ever writing your essays for you.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                2 -> {
                                    Text("About You & Your Curriculum", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Tailor exam calendars and academic milestones to your school system.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard {
                                        AscentInput(
                                            value = fullName,
                                            onValueChange = { fullName = it },
                                            label = "Full Name",
                                            testTagName = "onboarding_name_input"
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            AscentInput(
                                                value = country,
                                                onValueChange = { country = it },
                                                label = "Country",
                                                modifier = Modifier.weight(1f)
                                            )
                                            AscentInput(
                                                value = currentGrade,
                                                onValueChange = { currentGrade = it },
                                                label = "Current Grade",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        AscentInput(
                                            value = schoolName,
                                            onValueChange = { schoolName = it },
                                            label = "High School / Junior College",
                                            helperText = "Never sent to AI Mentor unless you type it yourself."
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        SectionHeader(title = "Select Curriculum")
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CURRICULUM_OPTIONS.forEach { option ->
                                                FilterChip(
                                                    selected = curriculum == option,
                                                    onClick = { curriculum = option },
                                                    label = { Text(option) }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        AscentInput(
                                            value = graduationYearText,
                                            onValueChange = { graduationYearText = it },
                                            label = "Expected High School Graduation Year (e.g., 2028)"
                                        )
                                    }
                                }

                                3 -> {
                                    Text("University Goals & Financial Aid", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Search target institutions, choose your entry year, and set your ED/RD strategy.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard {
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            AscentInput(
                                                value = entryYearText,
                                                onValueChange = { entryYearText = it },
                                                label = "College Entry Year",
                                                modifier = Modifier.weight(1f)
                                            )
                                            AscentInput(
                                                value = applicationPlan,
                                                onValueChange = { applicationPlan = it },
                                                label = "ED / EA / RD Plan",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        AscentInput(
                                            value = intendedMajors,
                                            onValueChange = { intendedMajors = it },
                                            label = "Intended Majors & Academic Tracks"
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        AscentInput(
                                            value = targetUniversities,
                                            onValueChange = { targetUniversities = it },
                                            label = "Target Universities (Selected)",
                                            singleLine = false
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        AscentInput(
                                            value = uniSearchQuery,
                                            onValueChange = { uniSearchQuery = it },
                                            label = "Search Universities to Add",
                                            placeholder = "Type Oxford, Columbia, Ashoka, Stanford..."
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SAMPLE_UNIVERSITIES.filter {
                                                uniSearchQuery.isBlank() || it.contains(uniSearchQuery, ignoreCase = true)
                                            }.take(8).forEach { uni ->
                                                val isAdded = targetUniversities.contains(uni, ignoreCase = true)
                                                FilterChip(
                                                    selected = isAdded,
                                                    onClick = {
                                                        targetUniversities = if (isAdded) {
                                                            targetUniversities.replace(uni, "").replace(", ,", ",").trim(',', ' ')
                                                        } else {
                                                            if (targetUniversities.isBlank()) uni else "$targetUniversities, $uni"
                                                        }
                                                    },
                                                    label = { Text(if (isAdded) "✓ $uni" else "+ $uni") }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("I plan to apply for Financial Aid / Scholarships", style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    "Adds CSS Profile / aid verification reminders (need-blind/need-aware policies must be verified on official sites).",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = needsFinancialAid,
                                                onCheckedChange = { needsFinancialAid = it }
                                            )
                                        }
                                    }
                                }

                                4 -> {
                                    Text("Interests & Flagship Projects", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Define 1–3 signature initiatives or intellectual themes that anchor your application.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard {
                                        AscentInput(
                                            value = flagshipInterests,
                                            onValueChange = { flagshipInterests = it },
                                            label = "Flagship Projects & Intellectual Tags (1–3 core initiatives)",
                                            singleLine = false,
                                            helperText = "Example: Urban Air Quality Sensor Network, Vernacular Economics Archive, Parliamentary Debate"
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        SectionHeader(title = "Quick-Add Thematic Tags")
                                        Spacer(Modifier.height(8.dp))
                                        val suggestedTags = listOf(
                                            "Civic Tech & Sensors",
                                            "Independent Research Paper",
                                            "Parliamentary Debate",
                                            "Open-Source Software",
                                            "Community Literacy",
                                            "STEM Olympiad",
                                            "Music Conservatory"
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            suggestedTags.forEach { tag ->
                                                FilterChip(
                                                    selected = flagshipInterests.contains(tag, ignoreCase = true),
                                                    onClick = {
                                                        if (!flagshipInterests.contains(tag, ignoreCase = true)) {
                                                            flagshipInterests = if (flagshipInterests.isBlank()) tag else "$flagshipInterests, $tag"
                                                        }
                                                    },
                                                    label = { Text("+ $tag") }
                                                )
                                            }
                                        }
                                    }
                                }

                                5 -> {
                                    Text("Choose Your Modules", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Toggle any module on or off and add custom portfolios. You can change these anytime.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard {
                                        val enabledSet = enabledModulesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                                        ModuleCatalog.entries.forEach { mod ->
                                            val isOn = mod.key in enabledSet
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(mod.displayTitle, style = MaterialTheme.typography.titleMedium)
                                                    Text(
                                                        mod.shortSubtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Switch(
                                                    checked = isOn,
                                                    onCheckedChange = { checked ->
                                                        val updated = if (checked) enabledSet + mod.key else enabledSet - mod.key
                                                        enabledModulesCsv = updated.joinToString(",")
                                                    }
                                                )
                                            }
                                            HorizontalDivider(color = tokens.hairlineBorder)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            AscentInput(
                                                value = customModuleDraft,
                                                onValueChange = { customModuleDraft = it },
                                                label = "Add Custom Module (e.g., Art Portfolio, Athletics)",
                                                modifier = Modifier.weight(1f)
                                            )
                                            AscentButton(
                                                text = "Add",
                                                onClick = {
                                                    if (customModuleDraft.isNotBlank()) {
                                                        val tag = customModuleDraft.trim().uppercase().replace(" ", "_")
                                                        enabledModulesCsv = "$enabledModulesCsv,$tag"
                                                        customModuleDraft = ""
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                6 -> {
                                    Text("AI Mentor Privacy & Tone Setup", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Default is OFF until you explicitly opt in. Control exactly what the AI sees.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard(accentTopRule = true) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Enable Opt-In AI Mentor", style = MaterialTheme.typography.titleLarge)
                                                Text(
                                                    "Default is OFF. You can turn this off or delete chat history anytime.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = aiEnabled,
                                                onCheckedChange = { aiEnabled = it },
                                                modifier = Modifier.testTag("onboarding_ai_opt_in_switch")
                                            )
                                        }

                                        if (initialProfile.ageGroup == "UNDER_18") {
                                            Spacer(Modifier.height(10.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { parentConsentGranted = !parentConsentGranted }
                                            ) {
                                                Checkbox(
                                                    checked = parentConsentGranted,
                                                    onCheckedChange = { parentConsentGranted = it }
                                                )
                                                Text(
                                                    "Parent/Guardian Consent Confirmed for Under-18 AI Mentor Access",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(14.dp))
                                        SectionHeader(title = "Data-Sharing Level (Change Anytime)")
                                        Spacer(Modifier.height(8.dp))

                                        val levels = listOf(
                                            Triple("MINIMAL", "Minimal (Chat Text Only)", "Sends ONLY what you type in the chat box. Zero profile or module data."),
                                            Triple("PLAN_ONLY", "Plan Only (Deadlines & Milestones)", "Sends deadlines, milestones, curriculum, and module names. No essays or grades."),
                                            Triple("FULL", "Full Academic Context (PII Still Stripped)", "Sends projects, activities, grades, and essay drafts. NEVER sends your email, phone, school name, or address.")
                                        )
                                        levels.forEach { (key, title, desc) ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { aiSharingLevel = key }
                                                    .padding(vertical = 6.dp)
                                            ) {
                                                RadioButton(
                                                    selected = aiSharingLevel == key,
                                                    onClick = { aiSharingLevel = key }
                                                )
                                                Column {
                                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(12.dp))
                                        SectionHeader(title = "Preferred Advisor Tone")
                                        Spacer(Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("DIRECT", "BALANCED", "ENCOURAGING").forEach { toneOption ->
                                                FilterChip(
                                                    selected = aiTone == toneOption,
                                                    onClick = { aiTone = toneOption },
                                                    label = { Text(toneOption) }
                                                )
                                            }
                                        }
                                    }
                                }

                                7 -> {
                                    Text("Generate Your Collegiate Roadmap", style = MaterialTheme.typography.displayMedium)
                                    Text(
                                        "Review your auto-generated milestone timeline for $curriculum (Entry $entryYearText). Every milestone is editable.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AscentCard(accentTopRule = true) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("$curriculum • Class of $entryYearText", style = MaterialTheme.typography.titleLarge)
                                            CrestBadge(text = applicationPlan, tone = BadgeTone.BRASS_CREST, showCrestIcon = true)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        val previewMilestones = listOf(
                                            "Q1 • Complete $curriculum Mid-Year Mock Examinations & Transcript Audit",
                                            "Q1 • Register for Standardized Testing Sitting (SAT / ACT)",
                                            "Q2 • Finalize Summer Flagship Project & Faculty Outreach Outlines",
                                            "Q3 • Draft Common App Personal Statement Core Narrative (650 words)",
                                            "Q4 • Early Decision (ED) & Financial Aid CSS Profile Submission"
                                        )
                                        previewMilestones.forEach { m ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = tokens.statusDone,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(10.dp))
                                                Text(m, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "AI Mentor Status: ${if (aiEnabled) "OPTED IN ($aiSharingLevel • $aiTone)" else "OFF (Default — You can enable anytime)"}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Bottom Action Row: Save & Continue or Generate Plan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentStep < 7) {
                        AscentButton(
                            text = "Save & Continue",
                            leadingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                            onClick = {
                                val nextStep = currentStep + 1
                                currentStep = nextStep
                                onSaveProgress(snapshotProfile(nextStep, false), false)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "onboarding_next_button"
                        )
                    } else {
                        AscentButton(
                            text = "Build My Timeline & Open Home Dashboard",
                            leadingIcon = Icons.Outlined.CalendarMonth,
                            onClick = {
                                val finalProfile = snapshotProfile(7, true)
                                onFinishOnboarding(finalProfile)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "onboarding_finish_button"
                        )
                    }
                }
            }
        }
    }
}
