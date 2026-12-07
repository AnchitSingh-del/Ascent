package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Profile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val country: String = "India",
    val schoolName: String = "",
    val curriculum: String = "ISC",
    val currentGrade: String = "Grade 11",
    val graduationYear: Long = 2028L,
    val entryYear: Long = 2028L,
    val applicationPlan: String = "ED + RD",
    val intendedMajors: String = "Computer Science & Public Policy",
    val targetUniversities: String = "Columbia University, University of Oxford, Ashoka University",
    val needsFinancialAid: Boolean = true,
    val flagshipInterests: String = "Urban Air Quality Sensing, Classical Debate, Open-Source Civic Data",
    val enabledModulesCsv: String = "SCHOOL,EXTRACURRICULARS,PROJECTS,COMPETITIONS,TESTING,RECOMMENDERS,ESSAYS,COLLEGE_LIST,FINANCES,AI_MENTOR",
    val ageGroup: String = "UNDER_18",
    val parentGuardianEmail: String = "",
    val parentConsentGranted: Boolean = false,
    val onboardingStep: Long = 1L,
    val onboardingCompleted: Boolean = false,
    val aiEnabled: Boolean = false, // Strictly opt-in (OFF by default)
    val aiSharingLevel: String = "MINIMAL", // MINIMAL, PLAN_ONLY, FULL
    val aiTone: String = "BALANCED", // DIRECT, ENCOURAGING, BALANCED
    val appLockPin: String = "",
    val aiRequestCountToday: Long = 0L,
    val aiRequestCountMonth: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "fullName" to fullName.take(120),
        "country" to country.take(80),
        "schoolName" to schoolName.take(150),
        "curriculum" to curriculum.take(60),
        "currentGrade" to currentGrade.take(40),
        "graduationYear" to graduationYear.coerceIn(2024L, 2036L),
        "entryYear" to entryYear.coerceIn(2024L, 2036L),
        "applicationPlan" to applicationPlan.take(60),
        "intendedMajors" to intendedMajors.take(300),
        "targetUniversities" to targetUniversities.take(1000),
        "needsFinancialAid" to needsFinancialAid,
        "flagshipInterests" to flagshipInterests.take(1500),
        "enabledModulesCsv" to enabledModulesCsv.take(600),
        "ageGroup" to if (ageGroup in listOf("UNDER_18", "ADULT_18_PLUS")) ageGroup else "UNDER_18",
        "parentGuardianEmail" to parentGuardianEmail.take(160),
        "parentConsentGranted" to parentConsentGranted,
        "onboardingStep" to onboardingStep.coerceIn(1L, 7L),
        "onboardingCompleted" to onboardingCompleted,
        "aiEnabled" to aiEnabled,
        "aiSharingLevel" to if (aiSharingLevel in listOf("MINIMAL", "PLAN_ONLY", "FULL")) aiSharingLevel else "MINIMAL",
        "aiTone" to if (aiTone in listOf("DIRECT", "ENCOURAGING", "BALANCED")) aiTone else "BALANCED",
        "appLockPin" to appLockPin.take(12),
        "aiRequestCountToday" to aiRequestCountToday.coerceIn(0L, 10000L),
        "aiRequestCountMonth" to aiRequestCountMonth.coerceIn(0L, 100000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "fullName" to fullName.take(120),
        "country" to country.take(80),
        "schoolName" to schoolName.take(150),
        "curriculum" to curriculum.take(60),
        "currentGrade" to currentGrade.take(40),
        "graduationYear" to graduationYear.coerceIn(2024L, 2036L),
        "entryYear" to entryYear.coerceIn(2024L, 2036L),
        "applicationPlan" to applicationPlan.take(60),
        "intendedMajors" to intendedMajors.take(300),
        "targetUniversities" to targetUniversities.take(1000),
        "needsFinancialAid" to needsFinancialAid,
        "flagshipInterests" to flagshipInterests.take(1500),
        "enabledModulesCsv" to enabledModulesCsv.take(600),
        "ageGroup" to if (ageGroup in listOf("UNDER_18", "ADULT_18_PLUS")) ageGroup else "UNDER_18",
        "parentGuardianEmail" to parentGuardianEmail.take(160),
        "parentConsentGranted" to parentConsentGranted,
        "onboardingStep" to onboardingStep.coerceIn(1L, 7L),
        "onboardingCompleted" to onboardingCompleted,
        "aiEnabled" to aiEnabled,
        "aiSharingLevel" to if (aiSharingLevel in listOf("MINIMAL", "PLAN_ONLY", "FULL")) aiSharingLevel else "MINIMAL",
        "aiTone" to if (aiTone in listOf("DIRECT", "ENCOURAGING", "BALANCED")) aiTone else "BALANCED",
        "appLockPin" to appLockPin.take(12),
        "aiRequestCountToday" to aiRequestCountToday.coerceIn(0L, 10000L),
        "aiRequestCountMonth" to aiRequestCountMonth.coerceIn(0L, 100000L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AscentItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleType: String = "MILESTONES",
    val title: String = "",
    val subtitle: String = "",
    val status: String = "TODO", // TODO, IN_PROGRESS, DONE, OVERDUE
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val dueDateEpochDay: Long = 20820L,
    val notes: String = "",
    val linkUrl: String = "",
    val metricValue: Double = 0.0,
    val secondaryMetric: Double = 0.0,
    val quarterTag: String = "Q1",
    val validationCategory: String = "",
    val customFieldsSummary: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "moduleType" to moduleType.ifBlank { "MILESTONES" }.take(60),
        "title" to title.ifBlank { "Untitled Entry" }.take(200),
        "subtitle" to subtitle.take(300),
        "status" to if (status in listOf("TODO", "IN_PROGRESS", "DONE", "OVERDUE")) status else "TODO",
        "priority" to if (priority in listOf("HIGH", "MEDIUM", "LOW")) priority else "MEDIUM",
        "dueDateEpochDay" to dueDateEpochDay.coerceIn(0L, 100000L),
        "notes" to notes.take(5000),
        "linkUrl" to linkUrl.take(500),
        "metricValue" to metricValue,
        "secondaryMetric" to secondaryMetric,
        "quarterTag" to quarterTag.take(60),
        "validationCategory" to validationCategory.take(80),
        "customFieldsSummary" to customFieldsSummary.take(2000),
        "sortOrder" to sortOrder.coerceIn(0L, 100000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "moduleType" to moduleType.ifBlank { "MILESTONES" }.take(60),
        "title" to title.ifBlank { "Untitled Entry" }.take(200),
        "subtitle" to subtitle.take(300),
        "status" to if (status in listOf("TODO", "IN_PROGRESS", "DONE", "OVERDUE")) status else "TODO",
        "priority" to if (priority in listOf("HIGH", "MEDIUM", "LOW")) priority else "MEDIUM",
        "dueDateEpochDay" to dueDateEpochDay.coerceIn(0L, 100000L),
        "notes" to notes.take(5000),
        "linkUrl" to linkUrl.take(500),
        "metricValue" to metricValue,
        "secondaryMetric" to secondaryMetric,
        "quarterTag" to quarterTag.take(60),
        "validationCategory" to validationCategory.take(80),
        "customFieldsSummary" to customFieldsSummary.take(2000),
        "sortOrder" to sortOrder.coerceIn(0L, 100000L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val featureMode: String = "ASK_ASCENT",
    val senderRole: String = "USER", // USER, MENTOR
    val contentText: String = "",
    val sharingLevelUsed: String = "MINIMAL",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "featureMode" to featureMode.ifBlank { "ASK_ASCENT" }.take(60),
        "senderRole" to if (senderRole in listOf("USER", "MENTOR")) senderRole else "USER",
        "contentText" to contentText.ifBlank { "..." }.take(12000),
        "sharingLevelUsed" to sharingLevelUsed.take(40),
        "createdAt" to FieldValue.serverTimestamp()
    )
}

enum class ModuleCatalog(val key: String, val displayTitle: String, val shortSubtitle: String) {
    MILESTONES("MILESTONES", "Timeline & Milestones", "Curriculum & deadline roadmap"),
    SCHOOL("SCHOOL", "School & Academics", "Term grades, trend chart & exam dates"),
    PROJECTS("PROJECTS", "Flagship Projects", "Quarterly milestones, validation & impact"),
    EXTRACURRICULARS("EXTRACURRICULARS", "Extracurriculars", "Common App 150-char entries & hours"),
    TESTING("TESTING", "Standardized Testing", "SAT/ACT/AP planner & score trend chart"),
    ESSAYS("ESSAYS", "Application Essays", "Draft versions, word counts & critique notes"),
    COLLEGE_LIST("COLLEGE_LIST", "College List", "ED/RD deadlines & financial aid policies"),
    COMPETITIONS("COMPETITIONS", "Competitions & Honors", "Olympiads, awards & submission dates"),
    RECOMMENDERS("RECOMMENDERS", "Recommenders", "Faculty packets, brag sheets & waivers"),
    FINANCES("FINANCES", "Finances & Scholarships", "CSS Profile, FAFSA & aid verification"),
    SHARES("SHARES", "Mentor & Parent Shares", "Read-only revocable module access")
}
