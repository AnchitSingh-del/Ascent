package com.example.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.data.AscentItem
import com.example.data.ModuleCatalog
import com.example.ui.components.AscentButton
import com.example.ui.components.AscentButtonStyle
import com.example.ui.components.AscentInput

@Composable
fun QuickAddEditItemDialog(
    initialItem: AscentItem?,
    defaultModuleType: String,
    onDismiss: () -> Unit,
    onSave: (AscentItem) -> Unit
) {
    val base = initialItem ?: AscentItem(moduleType = defaultModuleType)

    var moduleType by rememberSaveable { mutableStateOf(base.moduleType) }
    var title by rememberSaveable { mutableStateOf(base.title) }
    var subtitle by rememberSaveable { mutableStateOf(base.subtitle) }
    var status by rememberSaveable { mutableStateOf(base.status) }
    var priority by rememberSaveable { mutableStateOf(base.priority) }
    var daysFromTodayText by rememberSaveable {
        mutableStateOf(((base.dueDateEpochDay - 20795L).coerceAtLeast(0L)).toString())
    }
    var quarterTag by rememberSaveable { mutableStateOf(base.quarterTag.ifBlank { "Q1" }) }
    var metricValueText by rememberSaveable { mutableStateOf(base.metricValue.toString()) }
    var secondaryMetricText by rememberSaveable { mutableStateOf(base.secondaryMetric.toString()) }
    var validationCategory by rememberSaveable { mutableStateOf(base.validationCategory) }
    var linkUrl by rememberSaveable { mutableStateOf(base.linkUrl) }
    var notes by rememberSaveable { mutableStateOf(base.notes) }
    var customFieldsSummary by rememberSaveable { mutableStateOf(base.customFieldsSummary) }

    val isCommonAppActivity = moduleType == "EXTRACURRICULARS"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialItem == null) "Quick-Add Dossier Entry (<10s)" else "Edit Entry & Custom Fields",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Module Category", style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ModuleCatalog.entries.forEach { mod ->
                        FilterChip(
                            selected = moduleType == mod.key,
                            onClick = { moduleType = mod.key },
                            label = { Text(mod.displayTitle) }
                        )
                    }
                }

                AscentInput(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title (e.g., Common App Essay v3, Columbia ED, Air Sensor Node)",
                    testTagName = "quick_add_title_input"
                )

                AscentInput(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = if (isCommonAppActivity) "Common App 150-Char Activity Description" else "Subtitle / Role / Prompt",
                    maxChars = if (isCommonAppActivity) 150 else null,
                    singleLine = false
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TODO", "IN_PROGRESS", "DONE", "OVERDUE").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("HIGH", "MEDIUM", "LOW").forEach { pr ->
                        FilterChip(
                            selected = priority == pr,
                            onClick = { priority = pr },
                            label = { Text("Priority: $pr") }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AscentInput(
                        value = daysFromTodayText,
                        onValueChange = { daysFromTodayText = it },
                        label = "Due in (Days)",
                        modifier = Modifier.weight(1f)
                    )
                    AscentInput(
                        value = quarterTag,
                        onValueChange = { quarterTag = it },
                        label = "Quarter / Round (Q1-Q4, ED/RD)",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AscentInput(
                        value = metricValueText,
                        onValueChange = { metricValueText = it },
                        label = when (moduleType) {
                            "EXTRACURRICULARS" -> "Hours / Week"
                            "ESSAYS" -> "Word Count"
                            "TESTING" -> "Test Score"
                            "SCHOOL" -> "Term Grade (%)"
                            else -> "Primary Metric / Users"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AscentInput(
                        value = secondaryMetricText,
                        onValueChange = { secondaryMetricText = it },
                        label = when (moduleType) {
                            "EXTRACURRICULARS" -> "Weeks / Year"
                            "ESSAYS" -> "Word Limit"
                            else -> "Secondary Metric"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (moduleType == "PROJECTS" || moduleType == "COLLEGE_LIST") {
                    AscentInput(
                        value = validationCategory,
                        onValueChange = { validationCategory = it },
                        label = if (moduleType == "PROJECTS") {
                            "External Validation (Journal, Faculty Outreach, Pilot, Users, Press)"
                        } else {
                            "Aid Policy Note (Need-Blind/Need-Aware — Verify on Official Site)"
                        }
                    )
                }

                AscentInput(
                    value = customFieldsSummary,
                    onValueChange = { customFieldsSummary = it },
                    label = "Custom Fields (Text, Number, Date, Checkbox, Dropdown tags)",
                    placeholder = "Advisor: Dr. Rao | Status: Verified | Link attached"
                )

                AscentInput(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = "Official Source / Attachment Link URL"
                )

                AscentInput(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Detailed Notes / Essay Draft Text",
                    singleLine = false
                )
            }
        },
        confirmButton = {
            AscentButton(
                text = "Save Entry",
                onClick = {
                    val daysOffset = daysFromTodayText.toLongOrNull() ?: 14L
                    val m1 = metricValueText.toDoubleOrNull() ?: 0.0
                    val m2 = secondaryMetricText.toDoubleOrNull() ?: 0.0
                    onSave(
                        base.copy(
                            moduleType = moduleType,
                            title = title.ifBlank { "New Collegiate Milestone" },
                            subtitle = subtitle,
                            status = status,
                            priority = priority,
                            dueDateEpochDay = 20795L + daysOffset,
                            quarterTag = quarterTag,
                            metricValue = m1,
                            secondaryMetric = m2,
                            validationCategory = validationCategory,
                            customFieldsSummary = customFieldsSummary,
                            linkUrl = linkUrl,
                            notes = notes
                        )
                    )
                },
                testTagName = "save_quick_add_button"
            )
        },
        dismissButton = {
            AscentButton(
                text = "Cancel",
                style = AscentButtonStyle.OUTLINE,
                onClick = onDismiss
            )
        }
    )
}

@Composable
fun ExportedJsonDialog(
    jsonContent: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Portable JSON Data Export (DPDP Compliant)", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = jsonContent,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                )
            }
        },
        confirmButton = {
            AscentButton(text = "Done", onClick = onDismiss)
        }
    )
}

@Composable
fun AppLockPinGateDialog(
    expectedPin: String,
    onUnlocked: () -> Unit
) {
    var enteredPin by rememberSaveable { mutableStateOf("") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = {},
        title = {
            Text("Ascent Collegiate App Lock", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Enter your 4-digit PIN to unlock your application dossier.",
                    style = MaterialTheme.typography.bodyMedium
                )
                AscentInput(
                    value = enteredPin,
                    onValueChange = {
                        enteredPin = it
                        errorText = null
                    },
                    label = "4-Digit PIN"
                )
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            AscentButton(
                text = "Unlock",
                onClick = {
                    if (enteredPin == expectedPin) {
                        onUnlocked()
                    } else {
                        errorText = "Incorrect PIN. Try again."
                    }
                }
            )
        }
    )
}
