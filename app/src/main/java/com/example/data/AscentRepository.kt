package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class AscentRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<Profile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/profile/main"
        emitAll(
            db.collection("users").document(uid)
                .collection("profile").document("main")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(Profile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeItems(userId: String): Flow<List<AscentItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/items"
        emitAll(
            db.collection("users").document(uid).collection("items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AscentItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<AscentItem> { it.sortOrder }.thenBy { it.dueDateEpochDay })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiMessages(userId: String): Flow<List<AiMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User ID mismatch" }
        val path = "users/$uid/ai_messages"
        emitAll(
            db.collection("users").document(uid).collection("ai_messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(profile: Profile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("profile").document("main")
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(profile.toUpdateMap()).await()
            } else {
                docRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addItem(item: AscentItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("items").document()
            docPath = docRef.path
            docRef.set(item.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateItem(item: AscentItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/${item.id}"
        return try {
            val uid = requireUserId()
            require(item.id.isNotBlank()) { "Item ID must not be blank for update" }
            val docRef = db.collection("users").document(uid).collection("items").document(item.id)
            docPath = docRef.path
            docRef.update(item.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank()) { "Item ID must not be blank for delete" }
            val docRef = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addAiMessage(message: AiMessage): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_messages"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("ai_messages").document()
            docPath = docRef.path
            docRef.set(message.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAiMessage(messageId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_messages/$messageId"
        return try {
            val uid = requireUserId()
            require(messageId.isNotBlank()) { "Message ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("ai_messages").document(messageId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAllAiHistory(): Result<Unit> {
        var colPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_messages"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("ai_messages")
            colPath = colRef.path
            val snapshot = colRef.get().await()
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, colPath)
            Result.failure(e)
        }
    }

    suspend fun seedCurriculumRoadmapAndSamples(profile: Profile): Result<Unit> {
        var colPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("items")
            colPath = colRef.path
            val existing = colRef.get().await()
            if (!existing.isEmpty) {
                return Result.success(Unit)
            }

            val baseDay = 20795L // Dec 2026 baseline epoch day
            val curriculumTag = profile.curriculum.ifBlank { "ISC" }
            val entryYr = profile.entryYear

            val initialItems = listOf(
                // Milestones
                AscentItem(
                    moduleType = "MILESTONES",
                    title = "Complete $curriculumTag Mid-Year Mock Examinations",
                    subtitle = "Academic Checkpoint • Entry $entryYr Roadmap",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 14,
                    notes = "Focus on Mathematics, Physics, and Economics paper analysis.",
                    quarterTag = "Q1",
                    sortOrder = 1L
                ),
                AscentItem(
                    moduleType = "MILESTONES",
                    title = "Register for Spring Standardized Testing (SAT / ACT)",
                    subtitle = "Testing Milestone • Target 1540+",
                    status = "TODO",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 28,
                    notes = "Book testing seat early before regional center capacity fills.",
                    quarterTag = "Q1",
                    sortOrder = 2L
                ),
                AscentItem(
                    moduleType = "MILESTONES",
                    title = "Finalize Summer Research & Flagship Project Proposal",
                    subtitle = "Summer Planning • External Validation",
                    status = "TODO",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 45,
                    notes = "Submit cold outreach outline to 3 university lab mentors.",
                    quarterTag = "Q2",
                    sortOrder = 3L
                ),
                AscentItem(
                    moduleType = "MILESTONES",
                    title = "Draft Common App Personal Statement Core Narrative",
                    subtitle = "Essays Milestone • 650 words",
                    status = "TODO",
                    priority = "MEDIUM",
                    dueDateEpochDay = baseDay + 75,
                    notes = "Focus on intellectual curiosity and community air-quality sensor deployment.",
                    quarterTag = "Q3",
                    sortOrder = 4L
                ),
                AscentItem(
                    moduleType = "MILESTONES",
                    title = "Early Decision (ED) & Financial Aid CSS Profile Submission",
                    subtitle = "Admissions Deadline • Entry $entryYr",
                    status = "TODO",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 120,
                    notes = "Verify international need-blind/need-aware policies on official admissions portals.",
                    quarterTag = "Q4",
                    sortOrder = 5L
                ),

                // Projects Module
                AscentItem(
                    moduleType = "PROJECTS",
                    title = "Urban Air Quality Sensor Network",
                    subtitle = "Low-cost PM2.5 civic telemetry across 6 school transit corridors",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 21,
                    notes = "Calibrated 6 solar nodes; published open CSV dataset for local municipal ward.",
                    linkUrl = "https://example.org/civic-air-nodes",
                    metricValue = 420.0, // Active community users
                    secondaryMetric = 6.0, // Deployed nodes
                    quarterTag = "Q2",
                    validationCategory = "Faculty Outreach & Pilot",
                    customFieldsSummary = "Advisor: Dr. Sen (Env. Eng.) | Citation: Student Civic Journal",
                    sortOrder = 1L
                ),
                AscentItem(
                    moduleType = "PROJECTS",
                    title = "Vernacular Economics Archive",
                    subtitle = "Bilingual micro-case studies for high school debaters",
                    status = "DONE",
                    priority = "MEDIUM",
                    dueDateEpochDay = baseDay - 5,
                    notes = "Translated 18 macroeconomics primers; adopted by 4 regional debate clubs.",
                    linkUrl = "https://example.org/econ-archive",
                    metricValue = 850.0, // Readers
                    secondaryMetric = 4.0, // Partner schools
                    quarterTag = "Q1",
                    validationCategory = "Users & Press",
                    customFieldsSummary = "Featured in Regional Education Weekly",
                    sortOrder = 2L
                ),

                // School Module
                AscentItem(
                    moduleType = "SCHOOL",
                    title = "$curriculumTag Term 1 Composite Transcript",
                    subtitle = "Mathematics 96% • Physics 94% • Economics 95%",
                    status = "DONE",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay - 20,
                    notes = "Ranked top 2% of cohort; internal physics research monograph awarded distinction.",
                    metricValue = 95.2, // Term GPA/Percentage
                    secondaryMetric = 93.0, // Prior term
                    quarterTag = "Q1",
                    customFieldsSummary = "Exam Series: Autumn Term | Counselor Verified",
                    sortOrder = 1L
                ),
                AscentItem(
                    moduleType = "SCHOOL",
                    title = "$curriculumTag Term 2 Pre-Board & Internal Assessments",
                    subtitle = "Target 96.5%+ aggregate across 5 core subjects",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 18,
                    notes = "Internal Assessment dossier due next Friday.",
                    metricValue = 96.4,
                    secondaryMetric = 95.2,
                    quarterTag = "Q2",
                    customFieldsSummary = "Lab Dossier: Submitted",
                    sortOrder = 2L
                ),

                // Extracurriculars (Common App 150-char style)
                AscentItem(
                    moduleType = "EXTRACURRICULARS",
                    title = "Captain, Parliamentary Debate Society",
                    subtitle = "Trained 38 novices in policy analysis; won 2 national championships; hosted inter-school tournament for 140 delegates.",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 30,
                    notes = "Position: President & Head Coach (Grades 10-12).",
                    metricValue = 8.0, // Hours per week
                    secondaryMetric = 40.0, // Weeks per year
                    quarterTag = "Q1",
                    customFieldsSummary = "Common App Activity #1 | 118/150 chars",
                    sortOrder = 1L
                ),

                // Testing Module
                AscentItem(
                    moduleType = "TESTING",
                    title = "SAT Diagnostic & Official Sitting Plan",
                    subtitle = "780 Math / 750 EBRW (1530 Composite)",
                    status = "DONE",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay - 10,
                    notes = "Targeting 1560 superscore in March sitting.",
                    metricValue = 1530.0,
                    secondaryMetric = 1480.0,
                    quarterTag = "Q1",
                    customFieldsSummary = "Math: 780 | Reading & Writing: 750",
                    sortOrder = 1L
                ),

                // Essays Module
                AscentItem(
                    moduleType = "ESSAYS",
                    title = "Common App Personal Statement — Draft v2",
                    subtitle = "Prompt #1: Background, identity, or interest",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 12,
                    notes = "Opening scene traces soldering PM2.5 sensors on the balcony during winter smog season and realizing data only matters when neighbors can read it.",
                    metricValue = 584.0, // Word count
                    secondaryMetric = 650.0, // Word limit
                    quarterTag = "Q2",
                    customFieldsSummary = "Version: v2.1 | Feedback: Tighten paragraph 3 transition",
                    sortOrder = 1L
                ),

                // College List Module
                AscentItem(
                    moduleType = "COLLEGE_LIST",
                    title = "Columbia University",
                    subtitle = "Early Decision (ED) • Nov 1 Deadline",
                    status = "IN_PROGRESS",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay + 90,
                    notes = "Aid policy note: Verify international need-aware/need-blind status on official Columbia Financial Aid website.",
                    linkUrl = "https://undergrad.admissions.columbia.edu",
                    quarterTag = "ED",
                    validationCategory = "Unverified: Check Official Site",
                    customFieldsSummary = "Major: Computer Science | Aid Requested: Yes",
                    sortOrder = 1L
                ),
                AscentItem(
                    moduleType = "COLLEGE_LIST",
                    title = "Ashoka University",
                    subtitle = "Round 1 Early Action • Economics & CS",
                    status = "TODO",
                    priority = "MEDIUM",
                    dueDateEpochDay = baseDay + 35,
                    notes = "Need-based financial aid form opens after admissions offer; verify dates on official portal.",
                    linkUrl = "https://www.ashoka.edu.in",
                    quarterTag = "RD",
                    validationCategory = "Unverified: Check Official Site",
                    customFieldsSummary = "Major: Economics & CS | Aid Requested: Yes",
                    sortOrder = 2L
                ),

                // Overdue item to demonstrate Overdue alert on Home Dashboard
                AscentItem(
                    moduleType = "RECOMMENDERS",
                    title = "Deliver Academic Brag Sheet to Physics Teacher",
                    subtitle = "Recommender Packet • Dr. Mehta",
                    status = "OVERDUE",
                    priority = "HIGH",
                    dueDateEpochDay = baseDay - 2,
                    notes = "Include 1-page summary of Urban Air Quality Sensor calibration paper.",
                    quarterTag = "Q1",
                    customFieldsSummary = "FERPA Waiver: Planned",
                    sortOrder = 1L
                )
            )

            for (item in initialItems) {
                colRef.document().set(item.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, colPath)
            Result.failure(e)
        }
    }

    suspend fun exportAllUserDataAsJson(profile: Profile?, items: List<AscentItem>, aiMessages: List<AiMessage>): String {
        val root = JSONObject()
        root.put("exportedAtIso", java.util.Date().toString())
        root.put("app", "Ascent College Application Guide")
        root.put("dpdpComplianceNote", "User-initiated full portable data export including profile, academic items, and opt-in AI chat history.")

        val profileJson = JSONObject().apply {
            if (profile != null) {
                put("fullName", profile.fullName)
                put("country", profile.country)
                put("schoolName", profile.schoolName)
                put("curriculum", profile.curriculum)
                put("currentGrade", profile.currentGrade)
                put("graduationYear", profile.graduationYear)
                put("entryYear", profile.entryYear)
                put("applicationPlan", profile.applicationPlan)
                put("intendedMajors", profile.intendedMajors)
                put("targetUniversities", profile.targetUniversities)
                put("needsFinancialAid", profile.needsFinancialAid)
                put("flagshipInterests", profile.flagshipInterests)
                put("ageGroup", profile.ageGroup)
                put("parentConsentGranted", profile.parentConsentGranted)
                put("aiEnabled", profile.aiEnabled)
                put("aiSharingLevel", profile.aiSharingLevel)
                put("aiTone", profile.aiTone)
            }
        }
        root.put("profile", profileJson)

        val itemsArray = JSONArray()
        items.forEach { item ->
            itemsArray.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("moduleType", item.moduleType)
                    put("title", item.title)
                    put("subtitle", item.subtitle)
                    put("status", item.status)
                    put("priority", item.priority)
                    put("dueDateEpochDay", item.dueDateEpochDay)
                    put("notes", item.notes)
                    put("linkUrl", item.linkUrl)
                    put("metricValue", item.metricValue)
                    put("secondaryMetric", item.secondaryMetric)
                    put("quarterTag", item.quarterTag)
                    put("validationCategory", item.validationCategory)
                    put("customFieldsSummary", item.customFieldsSummary)
                }
            )
        }
        root.put("items", itemsArray)

        val messagesArray = JSONArray()
        aiMessages.forEach { msg ->
            messagesArray.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("featureMode", msg.featureMode)
                    put("senderRole", msg.senderRole)
                    put("contentText", msg.contentText)
                    put("sharingLevelUsed", msg.sharingLevelUsed)
                }
            )
        }
        root.put("aiHistory", messagesArray)
        return root.toString(2)
    }

    suspend fun deleteAllUserDataPermanently(): Result<Unit> {
        var userRootPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            userRootPath = userDoc.path

            val itemsSnap = userDoc.collection("items").get().await()
            for (doc in itemsSnap.documents) {
                doc.reference.delete().await()
            }

            val aiSnap = userDoc.collection("ai_messages").get().await()
            for (doc in aiSnap.documents) {
                doc.reference.delete().await()
            }

            val profileSnap = userDoc.collection("profile").get().await()
            for (doc in profileSnap.documents) {
                doc.reference.delete().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userRootPath)
            Result.failure(e)
        }
    }
}
