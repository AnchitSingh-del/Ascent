package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AscentItem
import com.example.data.ModuleCatalog
import com.example.data.Profile
import com.example.ui.components.AscentButton
import com.example.ui.components.AscentButtonStyle
import com.example.ui.components.AscentCard
import com.example.ui.components.AscentInput
import com.example.ui.components.BadgeTone
import com.example.ui.components.CrestBadge
import com.example.ui.components.EmptyState
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AscentBrass
import com.example.ui.theme.AscentLightBlue
import com.example.ui.theme.AscentNavy
import com.example.ui.theme.LocalAscentTokens

private const val BASE_TODAY_EPOCH_DAY = 20795L

fun formatDaysCountdown(dueDateEpochDay: Long): String {
    val diff = dueDateEpochDay - BASE_TODAY_EPOCH_DAY
    return when {
        diff < 0 -> "${-diff}d overdue"
        diff == 0L -> "Due today"
        else -> "In ${diff}d"
    }
}

@Composable
fun HomeDashboardTab(
    profile: Profile,
    items: List<AscentItem>,
    onToggleItemDone: (AscentItem) -> Unit,
    onEditItem: (AscentItem) -> Unit,
    onOpenQuickAdd: (defaultModule: String) -> Unit,
    onNavigateToMentor: (AiMentorFeature) -> Unit,
    onNavigateToPlanModule: (String) -> Unit
) {
    val tokens = LocalAscentTokens.current
    val haptics = LocalHapticFeedback.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showActivityExportDialog by rememberSaveable { mutableStateOf(false) }

    val firstName = profile.fullName.trim().split(" ").firstOrNull()?.ifBlank { "Scholar" } ?: "Scholar"

    val upcomingItems = remember(items) {
        items.filter { it.status != "DONE" && it.dueDateEpochDay >= BASE_TODAY_EPOCH_DAY }
            .sortedBy { it.dueDateEpochDay }
    }
    val nextDeadlineItem = upcomingItems.firstOrNull()
    val daysToNextDeadline = nextDeadlineItem?.let { (it.dueDateEpochDay - BASE_TODAY_EPOCH_DAY).coerceAtLeast(0L) } ?: 14L

    val overdueItems = remember(items) {
        items.filter { it.status == "OVERDUE" || (it.status != "DONE" && it.dueDateEpochDay < BASE_TODAY_EPOCH_DAY) }
    }

    val nextFiveActions = remember(items, searchQuery) {
        items.filter {
            it.status != "DONE" &&
                (searchQuery.isBlank() ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.subtitle.contains(searchQuery, ignoreCase = true) ||
                    it.moduleType.contains(searchQuery, ignoreCase = true))
        }.sortedWith(
            compareBy<AscentItem> { if (it.priority == "HIGH") 0 else if (it.priority == "MEDIUM") 1 else 2 }
                .thenBy { it.dueDateEpochDay }
        ).take(5)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = tokens.screenMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list")
    ) {
        // 1. Warm Serif Greeting + Days to Next Deadline
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CrestBadge(
                        text = "${profile.curriculum} • ENTRY ${profile.entryYear}",
                        tone = BadgeTone.BRASS_CREST,
                        showCrestIcon = true
                    )
                    CrestBadge(
                        text = "$daysToNextDeadline DAYS TO NEXT DEADLINE",
                        tone = if (daysToNextDeadline <= 7) BadgeTone.SOON_AMBER else BadgeTone.NEUTRAL_BLUE
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Good morning, $firstName.",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (nextDeadlineItem != null) {
                        "$daysToNextDeadline days until \"${nextDeadlineItem.title}\" (${nextDeadlineItem.moduleType.replace("_", " ")})."
                    } else {
                        "Your timeline is clear. Add a milestone or review your modules below."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Global Search Across Everything + Printable Activity Ledger Export
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AscentInput(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search across deadlines, essays, projects & schools",
                    placeholder = "Filter by keyword...",
                    modifier = Modifier.weight(1f),
                    testTagName = "global_search_input"
                )
                IconButton(
                    onClick = { showActivityExportDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, tokens.hairlineBorder, RoundedCornerShape(10.dp))
                        .testTag("export_pdf_ledger_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PictureAsPdf,
                        contentDescription = "Print or export activity list as PDF ledger",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 3. Animated Progress Rings per Module
        item {
            AscentCard(accentTopRule = true) {
                SectionHeader(
                    title = "Module Progress Rings",
                    trailingActionText = "Open All Modules",
                    onTrailingActionClick = { onNavigateToPlanModule("ALL") }
                )
                Spacer(Modifier.height(14.dp))
                val keyModules = listOf(
                    Triple("MILESTONES", "Timeline", "Roadmap"),
                    Triple("PROJECTS", "Projects", "Flagships"),
                    Triple("SCHOOL", "School", profile.curriculum),
                    Triple("ESSAYS", "Essays", "Drafts"),
                    Triple("COLLEGE_LIST", "Colleges", profile.applicationPlan),
                    Triple("TESTING", "Testing", "Scores")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    keyModules.forEach { (modKey, label, sub) ->
                        val modItems = items.filter { it.moduleType == modKey }
                        val ratio = if (modItems.isEmpty()) 0.35f else {
                            val doneCount = modItems.count { it.status == "DONE" }
                            (doneCount.toFloat() / modItems.size.toFloat()).coerceIn(0.15f, 1f)
                        }
                        ProgressRing(
                            progress = ratio,
                            label = label,
                            subtitle = sub,
                            modifier = Modifier.clickable { onNavigateToPlanModule(modKey) }
                        )
                    }
                }
            }
        }

        // 4. Overdue Alert Card (if any overdue items exist)
        if (overdueItems.isNotEmpty()) {
            item {
                AscentCard(testTagName = "overdue_items_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = "Overdue items alert",
                                tint = tokens.statusOverdue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "OVERDUE ITEMS (${overdueItems.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.statusOverdue
                            )
                        }
                        CrestBadge(text = "NEEDS ATTENTION", tone = BadgeTone.OVERDUE_BRICK)
                    }
                    Spacer(Modifier.height(10.dp))
                    overdueItems.forEach { overdue ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(overdue.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${overdue.moduleType} • ${formatDaysCountdown(overdue.dueDateEpochDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.statusOverdue
                                )
                            }
                            AscentButton(
                                text = "Complete",
                                style = AscentButtonStyle.OUTLINE,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleItemDone(overdue)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 5. Next 5 Actions
        item {
            SectionHeader(
                title = "Next 5 Priority Actions",
                trailingActionText = "+ Quick Add",
                onTrailingActionClick = { onOpenQuickAdd("MILESTONES") }
            )
        }

        if (nextFiveActions.isEmpty()) {
            item {
                EmptyState(
                    serifQuote = "Every great scholar begins with a single clear page.",
                    supportingText = "Add your next exam date, essay milestone, or flagship project goal in under 10 seconds.",
                    actionLabel = "Quick-Add Milestone",
                    onActionClick = { onOpenQuickAdd("MILESTONES") }
                )
            }
        } else {
            items(nextFiveActions, key = { it.id.ifBlank { it.title } }) { actionItem ->
                AscentCard(
                    onClick = { onEditItem(actionItem) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleItemDone(actionItem)
                            }
                        ) {
                            Icon(
                                imageVector = if (actionItem.status == "DONE") Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Toggle completion for ${actionItem.title}",
                                tint = if (actionItem.status == "DONE") tokens.statusDone else MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CrestBadge(
                                    text = actionItem.moduleType.replace("_", " "),
                                    tone = BadgeTone.NEUTRAL_BLUE
                                )
                                CrestBadge(
                                    text = formatDaysCountdown(actionItem.dueDateEpochDay),
                                    tone = when {
                                        actionItem.dueDateEpochDay < BASE_TODAY_EPOCH_DAY -> BadgeTone.OVERDUE_BRICK
                                        actionItem.dueDateEpochDay - BASE_TODAY_EPOCH_DAY <= 14 -> BadgeTone.SOON_AMBER
                                        else -> BadgeTone.DONE_SAGE
                                    }
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = actionItem.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (actionItem.subtitle.isNotBlank()) {
                                Text(
                                    text = actionItem.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Weekly Review Prompt & Ask AI Shortcut Cards
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AscentCard(
                    modifier = Modifier.weight(1f),
                    accentTopRule = true
                ) {
                    CrestBadge(text = "SUNDAY REFLECTION", tone = BadgeTone.BRASS_CREST)
                    Spacer(Modifier.height(8.dp))
                    Text("Weekly Review Coach", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Review progress, flag slipped deadlines, and set your top 3 priorities for next week.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    AscentButton(
                        text = "Start Review",
                        leadingIcon = Icons.Outlined.RateReview,
                        style = AscentButtonStyle.OUTLINE,
                        onClick = { onNavigateToMentor(AiMentorFeature.WEEKLY_REVIEW) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AscentCard(
                    modifier = Modifier.weight(1f),
                    accentTopRule = true
                ) {
                    CrestBadge(
                        text = if (profile.aiEnabled) "OPTED IN (${profile.aiSharingLevel})" else "DEFAULT: OFF",
                        tone = if (profile.aiEnabled) BadgeTone.DONE_SAGE else BadgeTone.NEUTRAL_BLUE
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Ask Ascent Mentor", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Honest timeline checks, essay feedback (never rewrites), & outreach outlines.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    AscentButton(
                        text = "Ask AI",
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        style = AscentButtonStyle.PRIMARY,
                        onClick = { onNavigateToMentor(AiMentorFeature.ASK_ASCENT) },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "home_ask_ai_shortcut"
                    )
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showActivityExportDialog) {
        PrintableActivityLedgerDialog(
            profile = profile,
            items = items,
            onDismiss = { showActivityExportDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanModulesTab(
    profile: Profile,
    items: List<AscentItem>,
    selectedModuleFilter: String,
    onSelectModuleFilter: (String) -> Unit,
    onToggleItemDone: (AscentItem) -> Unit,
    onEditItem: (AscentItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onReorderItem: (AscentItem, Int) -> Unit,
    onOpenQuickAdd: (String) -> Unit
) {
    val tokens = LocalAscentTokens.current

    val moduleFilters = listOf(
        "ALL" to "All Modules",
        "MILESTONES" to "Timeline",
        "SCHOOL" to "School (${profile.curriculum})",
        "EXTRACURRICULARS" to "Extracurriculars (150-char)",
        "TESTING" to "Testing & Scores",
        "ESSAYS" to "Essays & Drafts",
        "COLLEGE_LIST" to "College List & Aid",
        "COMPETITIONS" to "Competitions",
        "RECOMMENDERS" to "Recommenders",
        "FINANCES" to "Finances"
    )

    val filteredItems = remember(items, selectedModuleFilter) {
        if (selectedModuleFilter == "ALL") items
        else items.filter { it.moduleType == selectedModuleFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = tokens.screenMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Academic & Application Modules",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Every module supports custom fields, status, priority, reordering, links, and notes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                moduleFilters.forEach { (key, label) ->
                    FilterChip(
                        selected = selectedModuleFilter == key,
                        onClick = { onSelectModuleFilter(key) },
                        label = { Text(label) }
                    )
                }
            }
        }

        // Specialized School Grade Trend Chart when viewing SCHOOL or ALL
        if (selectedModuleFilter == "SCHOOL" || selectedModuleFilter == "ALL") {
            item {
                val schoolItems = items.filter { it.moduleType == "SCHOOL" }
                AscentCard(accentTopRule = true) {
                    SectionHeader(
                        title = "${profile.curriculum} Academic Grade Trend Chart",
                        trailingActionText = "+ Add Term Grade",
                        onTrailingActionClick = { onOpenQuickAdd("SCHOOL") }
                    )
                    Spacer(Modifier.height(12.dp))
                    val points = if (schoolItems.size >= 2) {
                        schoolItems.map { it.metricValue.toFloat().coerceIn(60f, 100f) }
                    } else {
                        listOf(92.5f, 94.0f, 95.2f, 96.4f)
                    }
                    CollegiateLineTrendChart(
                        values = points,
                        labels = listOf("Term 1 (G10)", "Term 2 (G10)", "Term 1 (G11)", "Term 2 (G11)"),
                        unitSuffix = "%"
                    )
                }
            }
        }

        // Specialized Testing Score-Over-Time Chart when viewing TESTING or ALL
        if (selectedModuleFilter == "TESTING" || selectedModuleFilter == "ALL") {
            item {
                AscentCard {
                    SectionHeader(
                        title = "Standardized Testing Score Progression",
                        trailingActionText = "+ Log Sitting",
                        onTrailingActionClick = { onOpenQuickAdd("TESTING") }
                    )
                    Spacer(Modifier.height(12.dp))
                    CollegiateLineTrendChart(
                        values = listOf(1440f, 1490f, 1530f, 1560f),
                        labels = listOf("Diagnostic", "Oct Sitting", "Dec Sitting", "Target"),
                        unitSuffix = " pts"
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                EmptyState(
                    serifQuote = "Begin charting this chapter of your dossier.",
                    supportingText = "Add your first entry with custom fields, deadlines, and notes.",
                    actionLabel = "Add ${selectedModuleFilter.replace("_", " ")} Entry",
                    onActionClick = {
                        onOpenQuickAdd(if (selectedModuleFilter == "ALL") "MILESTONES" else selectedModuleFilter)
                    }
                )
            }
        } else {
            items(filteredItems, key = { it.id.ifBlank { it.title } }) { item ->
                ModuleEntryCard(
                    item = item,
                    onToggleDone = { onToggleItemDone(item) },
                    onEdit = { onEditItem(item) },
                    onDelete = { if (item.id.isNotBlank()) onDeleteItem(item.id) },
                    onMoveUp = { onReorderItem(item, -1) },
                    onMoveDown = { onReorderItem(item, 1) }
                )
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun ProjectsTab(
    items: List<AscentItem>,
    onEditItem: (AscentItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onToggleItemDone: (AscentItem) -> Unit,
    onReorderItem: (AscentItem, Int) -> Unit,
    onOpenQuickAddProject: () -> Unit
) {
    val tokens = LocalAscentTokens.current
    var selectedQuarter by rememberSaveable { mutableStateOf("ALL") }
    val projectItems = remember(items, selectedQuarter) {
        items.filter {
            it.moduleType == "PROJECTS" &&
                (selectedQuarter == "ALL" || it.quarterTag.equals(selectedQuarter, ignoreCase = true))
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = tokens.screenMargin, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Flagship Projects & External Validation",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Track quarterly milestones, external validation (journals, faculty outreach, pilots, users, press), and impact metrics.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Metrics Bar Chart & External Validation Ledger
        item {
            AscentCard(accentTopRule = true) {
                SectionHeader(
                    title = "Impact Metrics & External Validation Log",
                    trailingActionText = "+ Add Flagship Project",
                    onTrailingActionClick = onOpenQuickAddProject
                )
                Spacer(Modifier.height(12.dp))
                val allProjects = items.filter { it.moduleType == "PROJECTS" }
                CollegiateBarMetricsChart(
                    items = allProjects.map { it.title.take(18) to it.metricValue.toFloat().coerceAtLeast(10f) }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("Journals & Citations", "Faculty Outreach", "Live Pilot", "Active Users", "Regional Press").forEach { tag ->
                        CrestBadge(text = tag, tone = BadgeTone.BRASS_CREST, showCrestIcon = true)
                    }
                }
            }
        }

        // Quarter Filter (Q1 - Q4)
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "Q1", "Q2", "Q3", "Q4").forEach { q ->
                    FilterChip(
                        selected = selectedQuarter == q,
                        onClick = { selectedQuarter = q },
                        label = { Text(if (q == "ALL") "All Quarters" else "Quarter $q") }
                    )
                }
            }
        }

        if (projectItems.isEmpty()) {
            item {
                EmptyState(
                    serifQuote = "Depth of craft speaks louder than a crowded list.",
                    supportingText = "Document a signature research paper, engineering prototype, or community initiative with measurable validation.",
                    actionLabel = "Add Flagship Project",
                    onActionClick = onOpenQuickAddProject
                )
            }
        } else {
            items(projectItems, key = { it.id.ifBlank { it.title } }) { project ->
                ModuleEntryCard(
                    item = project,
                    onToggleDone = { onToggleItemDone(project) },
                    onEdit = { onEditItem(project) },
                    onDelete = { if (project.id.isNotBlank()) onDeleteItem(project.id) },
                    onMoveUp = { onReorderItem(project, -1) },
                    onMoveDown = { onReorderItem(project, 1) }
                )
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun ModuleEntryCard(
    item: AscentItem,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val tokens = LocalAscentTokens.current
    AscentCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CrestBadge(
                    text = item.moduleType.replace("_", " "),
                    tone = BadgeTone.NEUTRAL_BLUE
                )
                if (item.quarterTag.isNotBlank()) {
                    CrestBadge(text = item.quarterTag, tone = BadgeTone.BRASS_CREST)
                }
                CrestBadge(
                    text = item.status,
                    tone = when (item.status) {
                        "DONE" -> BadgeTone.DONE_SAGE
                        "OVERDUE" -> BadgeTone.OVERDUE_BRICK
                        else -> BadgeTone.SOON_AMBER
                    }
                )
            }
            Row {
                IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit entry", modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete entry",
                        tint = tokens.statusOverdue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.Top) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (item.status == "DONE") Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = "Mark done",
                    tint = if (item.status == "DONE") tokens.statusDone else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleLarge)
                if (item.subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.moduleType == "EXTRACURRICULARS") {
                    Text(
                        text = "Common App Character Counter: ${item.subtitle.length}/150 chars • ${item.metricValue.toInt()} hrs/wk • ${item.secondaryMetric.toInt()} wks/yr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (item.moduleType == "ESSAYS") {
                    Text(
                        text = "Draft Word Count: ${item.metricValue.toInt()} / ${item.secondaryMetric.toInt().coerceAtLeast(650)} words",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (item.validationCategory.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    CrestBadge(
                        text = item.validationCategory,
                        tone = BadgeTone.BRASS_CREST,
                        showCrestIcon = true
                    )
                }
                if (item.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.customFieldsSummary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Custom Fields: ${item.customFieldsSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.brassAccent
                    )
                }
            }
        }
    }
}

@Composable
fun CollegiateLineTrendChart(
    values: List<Float>,
    labels: List<String>,
    unitSuffix: String
) {
    val tokens = LocalAscentTokens.current
    val primaryColor = if (tokens.isDark) AscentLightBlue else AscentNavy
    val brassColor = AscentBrass

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (values.isEmpty()) return@Canvas
            val minVal = (values.minOrNull() ?: 0f) * 0.96f
            val maxVal = (values.maxOrNull() ?: 100f) * 1.02f
            val range = (maxVal - minVal).coerceAtLeast(1f)
            val stepX = if (values.size > 1) size.width / (values.size - 1) else size.width

            val path = Path()
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height - ((v - minVal) / range) * size.height
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            values.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height - ((v - minVal) / range) * size.height
                drawCircle(
                    color = brassColor,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            values.forEachIndexed { idx, v ->
                val lbl = labels.getOrNull(idx) ?: "T${idx + 1}"
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${v.toInt()}$unitSuffix",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CollegiateBarMetricsChart(
    items: List<Pair<String, Float>>
) {
    val tokens = LocalAscentTokens.current
    val barColor = if (tokens.isDark) AscentLightBlue else AscentNavy
    val displayItems = items.ifEmpty {
        listOf("Air Sensor Nodes" to 420f, "Econ Archive" to 850f)
    }
    val maxVal = (displayItems.maxOfOrNull { it.second } ?: 100f).coerceAtLeast(1f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        displayItems.forEach { (label, value) ->
            val fraction = (value / maxVal).coerceIn(0.12f, 1f)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    Text("${value.toInt()} impact units", style = MaterialTheme.typography.labelSmall, color = tokens.brassAccent)
                }
                Spacer(Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    drawRoundRect(
                        color = tokens.hairlineBorder,
                        size = Size(size.width, size.height)
                    )
                    drawRoundRect(
                        color = barColor,
                        size = Size(size.width * fraction, size.height)
                    )
                }
            }
        }
    }
}

@Composable
fun PrintableActivityLedgerDialog(
    profile: Profile,
    items: List<AscentItem>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Collegiate Activity & Honors Ledger (PDF/Print Preview)", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${profile.fullName} • ${profile.curriculum} (Entry ${profile.entryYear})",
                    style = MaterialTheme.typography.titleMedium
                )
                HorizontalDivider(color = AscentBrass)
                items.filter {
                    it.moduleType in listOf("EXTRACURRICULARS", "PROJECTS", "COMPETITIONS", "SCHOOL")
                }.forEachIndexed { idx, item ->
                    Text(
                        text = "${idx + 1}. [${item.moduleType}] ${item.title} — ${item.subtitle} (${item.customFieldsSummary})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            AscentButton(text = "Done", onClick = onDismiss)
        }
    )
}
