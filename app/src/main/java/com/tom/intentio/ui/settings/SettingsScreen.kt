package com.tom.intentio.ui.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.domain.Category
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    repository: TrackingRepository,
    modifier: Modifier = Modifier
) {
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val activities by repository.observeActivities().collectAsState(initial = emptyList())
    val goals by repository.observeGoals().collectAsState(initial = emptyList())
    val goalsByActivity = goals.associateBy { it.activityId }
    val coroutineScope = rememberCoroutineScope()
    var categoryEditorOpen by remember { mutableStateOf(false) }
    var categoryBeingEdited by remember { mutableStateOf<Category?>(null) }
    var activityEditorOpen by remember { mutableStateOf(false) }
    var activityBeingEdited by remember { mutableStateOf<TrackedActivity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Categories", style = MaterialTheme.typography.titleLarge)
            TextButton(
                onClick = {
                    categoryBeingEdited = null
                    categoryEditorOpen = true
                }
            ) { Text("Add category") }
        }

        if (categories.isEmpty()) {
            Text("No categories yet", style = MaterialTheme.typography.bodyMedium)
        }
        categories.forEach { category ->
            val hasActivities = activities.any { it.categoryId == category.id }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(category.name, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    categoryBeingEdited = category
                    categoryEditorOpen = true
                }) { Text("Edit") }
                Spacer(Modifier.width(4.dp))
                TextButton(
                    enabled = !hasActivities,
                    modifier = Modifier.testTag("delete-category-${category.id}"),
                    onClick = { coroutineScope.launch { repository.deleteCategory(category.id) } }
                ) { Text("Delete") }
            }
            HorizontalDivider()
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Activities", style = MaterialTheme.typography.titleLarge)
            TextButton(
                enabled = categories.isNotEmpty(),
                modifier = Modifier.testTag("add-activity"),
                onClick = {
                    activityBeingEdited = null
                    activityEditorOpen = true
                }
            ) { Text("Add activity") }
        }
        if (categories.isEmpty()) {
            Text("Add a category before creating activities.", style = MaterialTheme.typography.bodyMedium)
        }
        activities.forEach { activity ->
            val categoryName = categories.firstOrNull { it.id == activity.categoryId }?.name.orEmpty()
            val goal = goalsByActivity[activity.id]
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activity.name, style = MaterialTheme.typography.titleMedium)
                        Text(categoryName, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(
                        modifier = Modifier.testTag("edit-activity-${activity.id}"),
                        onClick = {
                            activityBeingEdited = activity
                            activityEditorOpen = true
                        }
                    ) { Text("Edit") }
                }
                Text(goal?.let { goalDescription(it) } ?: "No weekly goal")
            }
            HorizontalDivider()
        }
    }

    if (categoryEditorOpen) {
        CategoryEditorDialog(
            category = categoryBeingEdited,
            onDismiss = { categoryEditorOpen = false },
            onSave = { name ->
                coroutineScope.launch {
                    val current = categoryBeingEdited
                    if (current == null) repository.createCategory(name)
                    else repository.updateCategory(current.id, name)
                }
                categoryEditorOpen = false
            }
        )
    }

    if (activityEditorOpen) {
        ActivityEditorDialog(
            activity = activityBeingEdited,
            categories = categories,
            goal = activityBeingEdited?.let { goalsByActivity[it.id] },
            onDismiss = { activityEditorOpen = false },
            onSave = { name, categoryId, mode, targetDays ->
                coroutineScope.launch {
                    val current = activityBeingEdited
                    val activityId = if (current == null) {
                        repository.createActivity(name, categoryId)
                    } else {
                        repository.updateActivity(current.id, name, categoryId)
                        current.id
                    }
                    val goal = mode?.let { WeeklyGoal(activityId, it, targetDays!!) }
                    repository.setGoal(activityId, goal)
                }
                activityEditorOpen = false
            }
        )
    }
}

@Composable
private fun CategoryEditorDialog(
    category: Category?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(category) { mutableStateOf(category?.name.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "New category" else "Edit category") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.testTag("category-name")
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("category-save"),
                onClick = { onSave(name.trim()) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ActivityEditorDialog(
    activity: TrackedActivity?,
    categories: List<Category>,
    goal: WeeklyGoal?,
    onDismiss: () -> Unit,
    onSave: (String, String, GoalMode?, Int?) -> Unit
) {
    var name by remember(activity) { mutableStateOf(activity?.name.orEmpty()) }
    var categoryId by remember(activity, categories) {
        mutableStateOf(activity?.categoryId ?: categories.firstOrNull()?.id)
    }
    var goalMode by remember(activity, goal) { mutableStateOf(goal?.mode) }
    var targetDays by remember(activity, goal) { mutableStateOf(goal?.targetDays?.toString().orEmpty()) }
    var validationError by remember { mutableStateOf<ActivitySettingsError?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (activity == null) "New activity" else "Edit activity") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Activity name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("activity-name")
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = categoryId == category.id,
                            onClick = { categoryId = category.id },
                            label = { Text(category.name) },
                            modifier = Modifier.testTag("activity-category-${category.id}")
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
                Text("Weekly goal", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf(null, GoalMode.MINIMUM, GoalMode.MAXIMUM).forEach { mode ->
                        FilterChip(
                            selected = goalMode == mode,
                            onClick = { goalMode = mode },
                            label = { Text(mode?.label() ?: "No goal") },
                            modifier = Modifier.testTag("goal-mode-${mode?.name?.lowercase() ?: "none"}")
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
                if (goalMode != null) {
                    OutlinedTextField(
                        value = targetDays,
                        onValueChange = { targetDays = it.filter(Char::isDigit) },
                        label = { Text("Days per week") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("goal-target")
                    )
                }
                validationError?.let { error ->
                    Text(
                        text = error.message(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("activity-save"),
                onClick = {
                    val error = validateActivitySettings(name, categoryId, goalMode, targetDays)
                    validationError = error
                    if (error == null && categoryId != null) {
                        onSave(name.trim(), categoryId!!, goalMode, targetDays.toIntOrNull())
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun GoalMode.label(): String = when (this) {
    GoalMode.MINIMUM -> "Minimum"
    GoalMode.MAXIMUM -> "Maximum"
}

private fun goalDescription(goal: WeeklyGoal): String =
    "${goal.mode.label()} ${goal.targetDays} days per week"

private fun ActivitySettingsError.message(): String = when (this) {
    ActivitySettingsError.NAME_REQUIRED -> "Enter an activity name."
    ActivitySettingsError.CATEGORY_REQUIRED -> "Choose a category."
    ActivitySettingsError.INVALID_TARGET -> "Enter a whole number of 0 or more."
}