package com.tom.intentio.ui.daily

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.domain.DailyOutcome
import com.tom.intentio.domain.TrackedActivity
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Daily entry", style = MaterialTheme.typography.headlineMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                modifier = Modifier.testTag("previous-day"),
                onClick = { selectedEpochDay -= 1 }
            ) { Text("Previous day") }
            Text(
                selectedDate.format(displayDateFormatter()),
                modifier = Modifier.weight(1f).padding(top = 12.dp).testTag("selected-date"),
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(
                modifier = Modifier.testTag("next-day"),
                onClick = { selectedEpochDay += 1 }
            ) { Text("Next day") }
        }
        OutlinedButton(
            modifier = Modifier.testTag("open-date-picker"),
            onClick = { datePickerOpen = true }
        ) { Text("Choose date") }

        if (categories.isEmpty() || activities.isEmpty()) {
            Text("Add categories and activities in Settings to begin.")
        }
        categories.forEach { category ->
            val categoryActivities = activities.filter { it.categoryId == category.id }
            if (categoryActivities.isNotEmpty()) {
                Text(category.name, style = MaterialTheme.typography.titleLarge)
                categoryActivities.forEach { activity ->
                    OutcomeRow(
                        activity = activity,
                        outcome = outcomesByActivity[activity.id],
                        onSelect = { value ->
                            coroutineScope.launch {
                                if (value == null) repository.clearOutcome(activity.id, selectedDate)
                                else repository.recordOutcome(activity.id, selectedDate, value)
                            }
                        }
                    )
                    HorizontalDivider()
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
    onSelect: (Boolean?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(activity.name, style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = outcome == null,
                onClick = { onSelect(null) },
                label = { Text("Not recorded") },
                modifier = Modifier.testTag("outcome-${activity.id}-unset")
            )
            FilterChip(
                selected = outcome?.value == true,
                onClick = { onSelect(true) },
                label = { Text("Yes") },
                modifier = Modifier.testTag("outcome-${activity.id}-yes")
            )
            FilterChip(
                selected = outcome?.value == false,
                onClick = { onSelect(false) },
                label = { Text("No") },
                modifier = Modifier.testTag("outcome-${activity.id}-no")
            )
        }
    }
}

private fun displayDateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault())