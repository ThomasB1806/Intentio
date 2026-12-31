package com.tom.intentio.ui.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.tom.intentio.R
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.data.export.AndroidTrackingDataSharer
import com.tom.intentio.data.export.TrackingDataSharer
import com.tom.intentio.domain.Category
import com.tom.intentio.domain.GoalMode
import com.tom.intentio.domain.TrackedActivity
import com.tom.intentio.domain.WeeklyGoal
import com.tom.intentio.ui.icons.CategoryIcon
import com.tom.intentio.ui.icons.CategoryIconCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    repository: TrackingRepository,
    modifier: Modifier = Modifier,
    trackingDataSharer: TrackingDataSharer? = null
) {
    val categories by repository.observeCategories().collectAsState(initial = emptyList())
    val activities by repository.observeActivities().collectAsState(initial = emptyList())
    val goals by repository.observeGoals().collectAsState(initial = emptyList())
    val goalsByActivity = goals.associateBy { it.activityId }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val dataSharer = trackingDataSharer ?: remember(context, repository) {
        AndroidTrackingDataSharer(context, repository)
    }
    var isSharing by remember { mutableStateOf(false) }
    var shareError by remember { mutableStateOf<String?>(null) }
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                "Settings",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium
            )
            FilledTonalButton(
                enabled = !isSharing,
                modifier = Modifier.testTag("share-export"),
                onClick = {
                    shareError = null
                    coroutineScope.launch {
                        isSharing = true
                        try {
                            dataSharer.share()
                        } catch (cancellation: CancellationException) {
                            throw cancellation
                        } catch (_: Exception) {
                            shareError = context.getString(R.string.share_tracking_data_error)
                        } finally {
                            isSharing = false
                        }
                    }
                }
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (isSharing) "Preparing" else "Share")
            }
        }
        shareError?.let { message ->
            Text(
                message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth().testTag("share-export-error")
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Categories", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                FilledTonalButton(
                    modifier = Modifier.testTag("add-category"),
                    onClick = {
                        categoryBeingEdited = null
                        categoryEditorOpen = true
                    }
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add category")
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (categories.isEmpty()) {
                        Text(
                            "No categories yet",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    categories.forEachIndexed { index, category ->
                        val activityCount = activities.count { it.categoryId == category.id }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryIcon(category, modifier = Modifier.size(24.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(category.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "$activityCount ${if (activityCount == 1) "activity" else "activities"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                modifier = Modifier.testTag("edit-category-${category.id}"),
                                onClick = {
                                    categoryBeingEdited = category
                                    categoryEditorOpen = true
                                }
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${category.name}")
                            }
                            IconButton(
                                enabled = activityCount == 0,
                                modifier = Modifier.testTag("delete-category-${category.id}"),
                                onClick = { coroutineScope.launch { repository.deleteCategory(category.id) } }
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${category.name}")
                            }
                        }
                        if (index < categories.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(start = 48.dp, end = 12.dp))
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Activities", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                FilledTonalButton(
                    enabled = categories.isNotEmpty(),
                    modifier = Modifier.testTag("add-activity"),
                    onClick = {
                        activityBeingEdited = null
                        activityEditorOpen = true
                    }
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add activity")
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    if (categories.isEmpty()) {
                        Text(
                            "Add a category before creating activities.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    activities.forEachIndexed { index, activity ->
                        val category = categories.firstOrNull { it.id == activity.categoryId }
                        val goal = goalsByActivity[activity.id]
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (category != null) {
                                CategoryIcon(category, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(Icons.Outlined.FitnessCenter, contentDescription = null)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(activity.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    category?.name.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(goal?.let { goalDescription(it) } ?: "No weekly goal")
                            }
                            IconButton(
                                modifier = Modifier.testTag("edit-activity-${activity.id}"),
                                onClick = {
                                    activityBeingEdited = activity
                                    activityEditorOpen = true
                                }
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${activity.name}")
                            }
                        }
                        if (index < activities.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(start = 48.dp, end = 12.dp))
                        }
                    }
                }
            }
        }
    }

    if (categoryEditorOpen) {
        CategoryEditorDialog(
            category = categoryBeingEdited,
            onDismiss = { categoryEditorOpen = false },
            onSave = { name, iconKey ->
                coroutineScope.launch {
                    val current = categoryBeingEdited
                    if (current == null) repository.createCategory(name, iconKey)
                    else repository.updateCategory(current.id, name, iconKey)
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
    onSave: (String, String) -> Unit
) {
    var name by remember(category) { mutableStateOf(category?.name.orEmpty()) }
    var iconKey by remember(category) {
        mutableStateOf(category?.iconKey ?: CategoryIconCatalog.DEFAULT_KEY)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "New category" else "Edit category") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("category-name")
                )
                Text("Symbol", style = MaterialTheme.typography.labelLarge)
                CategoryIconCatalog.options.chunked(6).forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowOptions.forEach { option ->
                            val selected = iconKey == option.key
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .selectable(
                                        selected = selected,
                                        role = Role.RadioButton,
                                        onClick = { iconKey = option.key }
                                    )
                                    .semantics { contentDescription = option.label }
                                    .testTag("category-icon-${option.key}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = option.image,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("category-save"),
                onClick = { onSave(name.trim(), iconKey) }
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
        modifier = Modifier.fillMaxWidth(0.85f),
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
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
                            label = { Text(mode?.label() ?: "No goal", maxLines = 1) },
                            modifier = Modifier.testTag(
                                "goal-mode-${mode?.name?.lowercase() ?: "none"}"
                            )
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