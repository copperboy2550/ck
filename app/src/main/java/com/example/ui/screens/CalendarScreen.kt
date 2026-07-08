package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CalendarEvent
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val selectedDateMillis by viewModel.selectedDateMillis.collectAsState()
    val selectedDateEvents by viewModel.selectedDateEvents.collectAsState()
    val allEvents by viewModel.allEvents.collectAsState()
    val pendingReminders by viewModel.pendingReminders.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()

    val locale = remember(selectedLanguage) {
        if (selectedLanguage == "TH") Locale("th", "TH") else Locale("en", "US")
    }

    var currentYearMonthCal by remember {
        mutableStateOf(Calendar.getInstance(locale).apply {
            timeInMillis = selectedDateMillis
        })
    }

    // React to language change to refresh calendar system
    LaunchedEffect(selectedLanguage) {
        currentYearMonthCal = Calendar.getInstance(locale).apply {
            timeInMillis = selectedDateMillis
        }
    }

    var showAddEventDialog by remember { mutableStateOf(false) }

    // Recompute days when currentYearMonthCal changes
    val daysInMonth = remember(currentYearMonthCal.get(Calendar.YEAR), currentYearMonthCal.get(Calendar.MONTH), selectedLanguage) {
        getDaysInMonth(currentYearMonthCal.get(Calendar.YEAR), currentYearMonthCal.get(Calendar.MONTH), locale)
    }

    val monthFormat = remember(selectedLanguage) { SimpleDateFormat("MMMM yyyy", locale) }
    val dayFormat = remember(selectedLanguage) { SimpleDateFormat("EEEE, MMMM d, yyyy", locale) }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddEventDialog = true },
                modifier = Modifier.testTag("add_event_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Calendar Event")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            // Header bar with Custom Title, Theme toggle, and Language Toggle Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Trans.t("app_title", selectedLanguage),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = Trans.t("calendar", selectedLanguage),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Theme toggle
                    FilledIconButton(
                        onClick = { viewModel.toggleTheme() },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text(if (isDarkTheme) "🌙" else "☀️", fontSize = 16.sp)
                    }

                    // Beautiful Pixar-style Language Selection Pill
                    Button(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = if (selectedLanguage == "TH") "🇹🇭 TH" else "🇬🇧 EN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Calendar Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Month Navigation Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val nextCal = Calendar.getInstance(locale).apply {
                                    timeInMillis = currentYearMonthCal.timeInMillis
                                    add(Calendar.MONTH, -1)
                                }
                                currentYearMonthCal = nextCal
                            },
                            modifier = Modifier.testTag("prev_month_btn")
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month")
                        }

                        Text(
                            text = monthFormat.format(currentYearMonthCal.time),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                            onClick = {
                                val nextCal = Calendar.getInstance(locale).apply {
                                    timeInMillis = currentYearMonthCal.timeInMillis
                                    add(Calendar.MONTH, 1)
                                }
                                currentYearMonthCal = nextCal
                            },
                            modifier = Modifier.testTag("next_month_btn")
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weekdays header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val weekdays = if (selectedLanguage == "TH") {
                            listOf("อา.", "จ.", "อ.", "พ.", "พฤ.", "ศ.", "ส.")
                        } else {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        }
                        weekdays.forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Calendar Grid
                    val chunks = daysInMonth.chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        chunks.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (dayCal in week) {
                                    if (dayCal == null) {
                                        Box(modifier = Modifier.weight(1f))
                                    } else {
                                        val dayMillis = dayCal.timeInMillis
                                        val isSelected = isSameDay(dayMillis, selectedDateMillis)
                                        val hasEvents = allEvents.any { isSameDay(it.dateMillis, dayMillis) }
                                        val dayOfMonth = dayCal.get(Calendar.DAY_OF_MONTH)

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else Color.Transparent
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isToday(dayMillis)) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                                                    else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable { viewModel.selectDate(dayMillis) }
                                                .testTag("calendar_day_$dayOfMonth"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontWeight = if (isSelected || isToday(dayMillis)) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else if (isToday(dayMillis)) MaterialTheme.colorScheme.secondary
                                                    else MaterialTheme.colorScheme.onSurface
                                                )

                                                if (hasEvents) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                else MaterialTheme.colorScheme.secondary
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                // Fill missing items if the last week has fewer than 7 days
                                if (week.size < 7) {
                                    for (i in 0 until (7 - week.size)) {
                                        Box(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reminders Section Header / Selected date events
            Text(
                text = dayFormat.format(Date(selectedDateMillis)),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (selectedDateEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(
                            MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventNote,
                            contentDescription = "No events",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Trans.t("no_events", selectedLanguage),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = Trans.t("tap_plus", selectedLanguage),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedDateEvents, key = { it.id }) { event ->
                        EventItem(
                            event = event,
                            onToggleComplete = { viewModel.toggleEventCompleted(event) },
                            onDelete = { viewModel.deleteEvent(event.id) }
                        )
                    }
                }
            }

            // Quick view for overall pending reminders if any
            if (pendingReminders.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Pending Task Reminders",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = String.format(Trans.t("pending_reminders", selectedLanguage), pendingReminders.size),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Event / Reminder Dialog
    if (showAddEventDialog) {
        AddEventDialog(
            selectedDateMillis = selectedDateMillis,
            selectedLanguage = selectedLanguage,
            onDismiss = { showAddEventDialog = false },
            onSave = { title, desc, time, isTask ->
                viewModel.addEvent(title, desc, selectedDateMillis, time, isTask)
                showAddEventDialog = false
            }
        )
    }
}

@Composable
fun EventItem(
    event: CalendarEvent,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("event_item_${event.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (event.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (event.isTask) {
                    Checkbox(
                        checked = event.isCompleted,
                        onCheckedChange = { onToggleComplete() },
                        modifier = Modifier.testTag("event_checkbox_${event.id}")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            modifier = Modifier.size(10.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }

                Column {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (event.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                        ),
                        color = if (event.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (event.description.isNotEmpty()) {
                        Text(
                            text = event.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (event.timeString.isEmpty()) "All Day" else event.timeString,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_event_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Event",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEventDialog(
    selectedDateMillis: Long,
    selectedLanguage: String,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, time: String, isTask: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var timeString by remember { mutableStateOf("") }
    var isTask by remember { mutableStateOf(false) }

    val times = listOf(
        "All Day", "08:00 AM", "09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
        "01:00 PM", "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM", "06:00 PM", "07:00 PM"
    )
    var expandedTimeDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = Trans.t("add_event", selectedLanguage),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(Trans.t("title", selectedLanguage)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_event_title_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(Trans.t("description", selectedLanguage)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                // Time picker simple selection
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (timeString.isEmpty()) Trans.t("all_day", selectedLanguage) else timeString,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Trans.t("time_slot", selectedLanguage)) },
                        trailingIcon = {
                            IconButton(onClick = { expandedTimeDropdown = true }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Time")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedTimeDropdown = true }
                    )
                    DropdownMenu(
                        expanded = expandedTimeDropdown,
                        onDismissRequest = { expandedTimeDropdown = false }
                    ) {
                        times.forEach { t ->
                            val timeLabel = if (t == "All Day") Trans.t("all_day", selectedLanguage) else t
                            DropdownMenuItem(
                                text = { Text(timeLabel) },
                                onClick = {
                                    timeString = if (t == "All Day") "" else t
                                    expandedTimeDropdown = false
                                }
                            )
                        }
                    }
                }

                // Switch between Event (Appointment) or Task (Reminder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isTask) Trans.t("task_switch", selectedLanguage) else Trans.t("event_switch", selectedLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isTask,
                        onCheckedChange = { isTask = it },
                        modifier = Modifier.testTag("event_type_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(Trans.t("cancel", selectedLanguage))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(title, description, timeString, isTask)
                            }
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.testTag("save_event_btn")
                    ) {
                        Text(Trans.t("save", selectedLanguage))
                    }
                }
            }
        }
    }
}

// --- Calendar Math Helpers ---

private fun getDaysInMonth(year: Int, month: Int, locale: Locale): List<Calendar?> {
    val days = mutableListOf<Calendar?>()
    val cal = Calendar.getInstance(locale)
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, month)
    cal.set(Calendar.DAY_OF_MONTH, 1)

    // Day of week for first day (1 = Sunday, 2 = Monday, etc.)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

    // Fill empty slots for previous month padding
    for (i in 1 until firstDayOfWeek) {
        days.add(null)
    }

    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (i in 1..maxDay) {
        val dayCal = Calendar.getInstance(locale)
        dayCal.set(Calendar.YEAR, year)
        dayCal.set(Calendar.MONTH, month)
        dayCal.set(Calendar.DAY_OF_MONTH, i)
        dayCal.set(Calendar.HOUR_OF_DAY, 0)
        dayCal.set(Calendar.MINUTE, 0)
        dayCal.set(Calendar.SECOND, 0)
        dayCal.set(Calendar.MILLISECOND, 0)
        days.add(dayCal)
    }
    return days
}

private fun isSameDay(millis1: Long, millis2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
            cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}

private fun isToday(millis: Long): Boolean {
    return isSameDay(millis, System.currentTimeMillis())
}
