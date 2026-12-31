package com.tom.intentio.ui.daily

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.domain.DailyOutcome
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.ui.icons.CategoryIcon
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun DailyEntryScreen(
    repository: TrackingRepository,
    initialDate: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    var selectedEpochDay by rememberSaveable { mutableLongStateOf(initialDate.toEpochDay()) }
    val selectedDate = LocalDate.ofEpochDay(selectedEpochDay)
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val activities by repository.observeActivities().collectAsState(initial = emptyList())
    val outcomes by repository.observeOutcomesForDate(selectedDate).collectAsState(initial = emptyList())
    val outcomesByActivity = outcomes.associateBy { it.activityId }
    val coroutineScope = rememberCoroutineScope()
    var datePickerOpen by remember { mutableStateOf(false) }
    var collapsedCategoryIds by remember { mutableStateOf(emptySet<String>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text("Daily entry", style = MaterialTheme.typography.headlineMedium)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    modifier = Modifier.testTag("previous-day"),
                    onClick = { selectedEpochDay -= 1 }
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous day")
                }
                TextButton(
                    modifier = Modifier.weight(1f).testTag("open-date-picker"),
                    onClick = { datePickerOpen = true }
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                    Text(
                        selectedDate.format(displayDateFormatter()),
                        modifier = Modifier.testTag("selected-date"),
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(
                    modifier = Modifier.testTag("next-day"),
                    onClick = { selectedEpochDay += 1 }
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Next day")
                }
            }
        }

        if (categories.isEmpty() || activities.isEmpty()) {
            Text("Add categories and activities in Settings to begin.")
        }
        categories.forEach { category ->
            val categoryActivities = activities.filter { it.categoryId == category.id }
            if (categoryActivities.isNotEmpty()) {
                val isExpanded = category.id !in collapsedCategoryIds
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("category-section-${category.id}"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CategoryIcon(category, modifier = Modifier.size(28.dp))
                            Text(
                                category.name,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleLarge
                            )
                            IconButton(
                                modifier = Modifier.testTag("toggle-category-${category.id}"),
                                onClick = {
                                    collapsedCategoryIds = if (isExpanded) {
                                        collapsedCategoryIds + category.id
                                    } else {
                                        collapsedCategoryIds - category.id
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess
                                    else Icons.Outlined.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse ${category.name}"
                                    else "Expand ${category.name}"
                                )
                            }
                        }
                        if (isExpanded) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                categoryActivities.forEachIndexed { index, activity ->
                                    OutcomeRow(
                                        activity = activity,
                                        outcome = outcomesByActivity[activity.id],
                                        onRecord = {
                                            coroutineScope.launch {
                                                repository.recordOutcome(activity.id, selectedDate)
                                            }
                                        },
                                        onClear = {
                                            coroutineScope.launch {
                                                repository.clearOutcome(activity.id, selectedDate)
                                            }
                                        }
                                    )
                                    if (index < categoryActivities.lastIndex) HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (datePickerOpen) {
        DateSelectionDialog(
            currentDate = selectedDate,
            onDismiss = { datePickerOpen = false },
            onSelect = { date ->
                selectedEpochDay = date.toEpochDay()
                datePickerOpen = false
            }
        )
    }
}

@Composable
private fun DateSelectionDialog(
    currentDate: LocalDate,
    onDismiss: () -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    var dateText by remember(currentDate) { mutableStateOf(currentDate.toString()) }
    var hasInvalidDate by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose date") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it; hasInvalidDate = false },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.testTag("selected-date-input")
                )
                if (hasInvalidDate) {
                    Text(
                        "Enter a valid date in YYYY-MM-DD format.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("date-picker-confirm"),
                onClick = {
                    val date = runCatching { LocalDate.parse(dateText) }.getOrNull()
                    if (date == null) hasInvalidDate = true else onSelect(date)
                }
            ) { Text("Select") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun OutcomeRow(
    activity: TrackedActivity,
    outcome: DailyOutcome?,
    onRecord: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(activity.name, style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(4.dp)
        ) {
            OutcomeOption(
                label = "Not recorded",
                selected = outcome == null,
                modifier = Modifier.weight(1f).testTag("outcome-${activity.id}-unset"),
                onClick = onClear
            )
            OutcomeOption(
                label = "Yes",
                selected = outcome != null,
                modifier = Modifier.weight(1f).testTag("outcome-${activity.id}-yes"),
                onClick = onRecord
            )
        }
    }
}

@Composable
private fun OutcomeOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun displayDateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault())