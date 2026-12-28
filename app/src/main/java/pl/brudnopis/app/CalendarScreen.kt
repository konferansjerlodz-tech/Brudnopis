package pl.brudnopis.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.brudnopis.app.data.CalendarEvent
import pl.brudnopis.app.data.CalendarEventDao
import pl.brudnopis.app.data.Note
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

private val CalendarCard = Color(0x331C2744)
private val CalendarLilac = Color(0xFFB8A4FF)
private val CalendarGold = Color(0xFFFFC15A)
private val CalendarMist = Color(0xFF9AA6C4)
private val CalendarWhite = Color(0xFFF5F3FF)

@Composable
fun CalendarScreen(
    dao: CalendarEventDao,
    events: List<CalendarEvent>,
    notes: List<Note>,
    onTabChange: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var monthCursor by remember { mutableStateOf(Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }) }
    var selectedDay by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAdd by remember { mutableStateOf(false) }
    val monthLabel = remember(monthCursor.timeInMillis) {
        SimpleDateFormat("LLLL yyyy", Locale("pl", "PL")).format(monthCursor.time).replaceFirstChar { it.uppercase() }
    }
    val daysInMonth = remember(monthCursor.timeInMillis) { monthCursor.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val firstOffset = remember(monthCursor.timeInMillis) {
        (monthCursor.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }
    val dayEvents = events.filter { sameCalendarDay(it.dateTime, selectedDay) }.sortedBy { it.dateTime }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kalendarz", color = CalendarWhite, fontSize = 23.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Dodaj wydarzenie", tint = CalendarWhite) }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0x2210182D), tonalElevation = 0.dp) {
                val colors = NavigationBarItemDefaults.colors(selectedIconColor = CalendarLilac, selectedTextColor = CalendarLilac, unselectedIconColor = CalendarMist, unselectedTextColor = CalendarMist, indicatorColor = Color(0x332B2450))
                NavigationBarItem(selected = false, onClick = { onTabChange("notatki") }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Notatki") }, colors = colors)
                NavigationBarItem(selected = false, onClick = { onTabChange("ulubione") }, icon = { Icon(Icons.Default.Star, null) }, label = { Text("Ulubione") }, colors = colors)
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Kalendarz") }, colors = colors)
                NavigationBarItem(selected = false, onClick = { onTabChange("ustawienia") }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Ustawienia") }, colors = colors)
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Surface(color = CalendarCard, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { monthCursor = (monthCursor.clone() as Calendar).apply { add(Calendar.MONTH, -1) } }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Poprzedni miesiąc", tint = CalendarWhite)
                        }
                        Text(monthLabel, color = CalendarWhite, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { monthCursor = (monthCursor.clone() as Calendar).apply { add(Calendar.MONTH, 1) } }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Następny miesiąc", tint = CalendarWhite, modifier = Modifier.size(22.dp))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf("Pn", "Wt", "Śr", "Cz", "Pt", "So", "Nd").forEach {
                            Text(it, color = CalendarMist, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val cells = firstOffset + daysInMonth
                    val rows = (cells + 6) / 7
                    repeat(rows) { week ->
                        Row(Modifier.fillMaxWidth()) {
                            repeat(7) { col ->
                                val day = week * 7 + col - firstOffset + 1
                                Box(Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                                    if (day in 1..daysInMonth) {
                                        val date = (monthCursor.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
                                        val millis = date.timeInMillis
                                        val chosen = sameCalendarDay(millis, selectedDay)
                                        val hasEvents = events.any { sameCalendarDay(it.dateTime, millis) }
                                        Surface(
                                            color = if (chosen) CalendarLilac.copy(alpha = 0.28f) else Color.Transparent,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(14.dp)).clickable { selectedDay = millis }
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                Text(day.toString(), color = if (chosen) CalendarLilac else CalendarWhite, fontSize = 14.sp)
                                                if (hasEvents) Box(Modifier.padding(top = 2.dp).size(4.dp).background(CalendarGold, RoundedCornerShape(50)))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(SimpleDateFormat("EEEE, d MMMM", Locale("pl", "PL")).format(Date(selectedDay)).replaceFirstChar { it.uppercase() }, color = CalendarWhite, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Text("Plan dnia", color = CalendarMist, fontSize = 12.sp)
                }
                TextButton(onClick = { showAdd = true }) { Text("Dodaj", color = CalendarLilac) }
            }
            if (dayEvents.isEmpty()) {
                Surface(color = CalendarCard, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CalendarMonth, null, tint = CalendarMist, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("Brak wydarzeń w tym dniu", color = CalendarWhite)
                        Text("Dodaj termin lub przypnij go do notatki.", color = CalendarMist, fontSize = 12.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(dayEvents, key = { it.id }) { event ->
                        Surface(color = CalendarCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = event.isDone, onCheckedChange = { checked -> scope.launch { dao.update(event.copy(isDone = checked)) } })
                                Column(Modifier.weight(1f)) {
                                    Text(event.title, color = if (event.isDone) CalendarMist else CalendarWhite, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                    Text(SimpleDateFormat("HH:mm", Locale("pl", "PL")).format(Date(event.dateTime)) + if (event.noteId == null) " · Samodzielne" else " · Powiązane z notatką", color = CalendarMist, fontSize = 11.sp)
                                    if (event.description.isNotBlank()) Text(event.description, color = CalendarMist, fontSize = 12.sp)
                                    event.noteId?.let { id -> notes.firstOrNull { it.id == id }?.let { Text("Notatka: ${it.title}", color = CalendarLilac, fontSize = 11.sp) } }
                                }
                                IconButton(onClick = { scope.launch { dao.delete(event) } }) { Text("×", color = CalendarMist, fontSize = 20.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("09:00") }
        var chosenNote by remember { mutableStateOf<Note?>(null) }
        var noteMenu by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nowe wydarzenie") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tytuł") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Opis (opcjonalnie)") })
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Godzina, np. 09:30") }, singleLine = true)
                    Box {
                        OutlinedButton(onClick = { noteMenu = true }) { Text(chosenNote?.title ?: "Bez powiązania z notatką") }
                        DropdownMenu(expanded = noteMenu, onDismissRequest = { noteMenu = false }) {
                            DropdownMenuItem(text = { Text("Wydarzenie samodzielne") }, onClick = { chosenNote = null; noteMenu = false })
                            notes.forEach { note -> DropdownMenuItem(text = { Text(note.title, maxLines = 1) }, onClick = { chosenNote = note; noteMenu = false }) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parts = time.split(":")
                    val hour = parts.getOrNull(0)?.toIntOrNull()
                    val minute = parts.getOrNull(1)?.toIntOrNull()
                    if (title.isNotBlank() && hour != null && minute != null && hour in 0..23 && minute in 0..59) {
                        val date = Calendar.getInstance().apply {
                            timeInMillis = selectedDay
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        scope.launch { dao.insert(CalendarEvent(title = title.trim(), description = description.trim(), dateTime = date.timeInMillis, noteId = chosenNote?.id)) }
                        showAdd = false
                    }
                }) { Text("Zapisz") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Anuluj") } }
        )
    }
}

private fun sameCalendarDay(first: Long, second: Long): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = first }
    val b = Calendar.getInstance().apply { timeInMillis = second }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}
