package pl.brudnopis.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val ChecklistWhite = Color(0xFFF5F3FF)
private val ChecklistMuted = Color(0xFF9AA6C4)
private val ChecklistLilac = Color(0xFFB8A4FF)
private val ChecklistCard = Color(0x55202D49)

@Composable
private fun ChecklistProgress(done: Int, total: Int) {
    val progress = if (total == 0) 0f else done.toFloat() / total.toFloat()
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Postęp", color = ChecklistMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("${(progress * 100).toInt()}%", color = ChecklistLilac, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(6.dp)
                .background(ChecklistMuted.copy(alpha = 0.22f), RoundedCornerShape(50))
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(progress).height(6.dp)
                    .background(ChecklistLilac, RoundedCornerShape(50))
            )
        }
    }
}

private data class LocalChecklist(
    val id: String,
    val title: String,
    val items: List<Pair<String, Boolean>>,
    val expanded: Boolean = false
)

@Composable
fun StandaloneChecklistSection() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("moonnote_checklists", Context.MODE_PRIVATE) }
    var lists by remember { mutableStateOf(readChecklists(prefs)) }
    var showCreate by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }

    fun persist(next: List<LocalChecklist>) {
        lists = next
        prefs.edit().putString("lists", writeChecklists(next)).apply()
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Checklisty", color = ChecklistWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Małe kroki, które możesz odhaczać.", color = ChecklistMuted, fontSize = 12.sp)
            }
            TextButton(onClick = { showCreate = true }) { Text("+ Nowa", color = ChecklistLilac) }
        }
        if (lists.isEmpty()) {
            Surface(color = ChecklistCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Utwórz osobną checklistę — będzie zawsze pod ręką na stronie głównej.", color = ChecklistMuted, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
            }
        }
        lists.forEach { list ->
            Surface(color = ChecklistCard, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(list.title, color = ChecklistWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).clickable {
                            persist(lists.map { if (it.id == list.id) it.copy(expanded = !it.expanded) else it })
                        })
                        Text("${list.items.count { it.second }}/${list.items.size}", color = ChecklistMuted, fontSize = 11.sp)
                        TextButton(onClick = {
                            persist(lists.map { if (it.id == list.id) it.copy(expanded = !it.expanded) else it })
                        }) { Text(if (list.expanded) "Zwiń" else "Rozwiń", color = ChecklistLilac, fontSize = 12.sp) }
                        TextButton(onClick = { persist(lists.filterNot { it.id == list.id }) }) { Text("Usuń", color = Color(0xFFFF9A9A), fontSize = 12.sp) }
                    }
                    ChecklistProgress(
                        done = list.items.count { it.second },
                        total = list.items.size
                    )
                    if (list.expanded) {
                        list.items.forEachIndexed { index, item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.second,
                                    onCheckedChange = { checked ->
                                        persist(lists.map { current ->
                                            if (current.id == list.id) current.copy(items = current.items.mapIndexed { i, value -> if (i == index) value.copy(second = checked) else value }) else current
                                        })
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = ChecklistLilac, uncheckedColor = ChecklistMuted)
                                )
                                Text(item.first, color = if (item.second) ChecklistMuted else ChecklistWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    persist(lists.map { current -> if (current.id == list.id) current.copy(items = current.items.filterIndexed { i, _ -> i != index }) else current })
                                }) { Text("×", color = ChecklistMuted) }
                            }
                        }
                        var newItem by remember(list.id) { mutableStateOf("") }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = newItem, onValueChange = { newItem = capitalizeFirstLetter(it) },
                                placeholder = { Text("Dodaj punkt", color = ChecklistMuted) },
                                modifier = Modifier.weight(1f), singleLine = true
                            )
                            TextButton(onClick = {
                                if (newItem.isNotBlank()) {
                                    persist(lists.map { if (it.id == list.id) it.copy(items = it.items + (newItem.trim() to false)) else it })
                                    newItem = ""
                                }
                            }) { Text("Dodaj", color = ChecklistLilac) }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Nowa checklista") },
            text = { OutlinedTextField(value = title, onValueChange = { title = capitalizeFirstLetter(it) }, singleLine = true, placeholder = { Text("Np. Zakupy") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) persist(lists + LocalChecklist(System.currentTimeMillis().toString(), title.trim(), emptyList(), true))
                    title = ""; showCreate = false
                }) { Text("Utwórz") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Anuluj") } }
        )
    }
}

@Composable
fun InlineChecklistEditor(content: String, onContentChange: (String) -> Unit) {
    val marker = "\n\n--MOONNOTE-CHECKLIST--\n"
    val hasChecklist = content.contains(marker)
    val plainText = if (hasChecklist) content.substringBefore(marker) else content
    val taskText = if (hasChecklist) content.substringAfter(marker) else ""
    val tasks = taskText.lines().filter { it.isNotBlank() }
    var newTask by remember { mutableStateOf("") }

    Surface(color = ChecklistCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Checklista w notatce", color = ChecklistWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    if (!hasChecklist) onContentChange(plainText + marker)
                }) { Text(if (hasChecklist) "Dodana" else "+ Dodaj", color = ChecklistLilac) }
            }
            if (hasChecklist) {
                ChecklistProgress(
                    done = tasks.count { it.startsWith("[x] ") },
                    total = tasks.size
                )
                tasks.forEachIndexed { index, task ->
                    val checked = task.startsWith("[x] ")
                    val label = task.removePrefix("[x] ").removePrefix("[ ] ")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { value ->
                                val updated = tasks.mapIndexed { i, line ->
                                    if (i == index) (if (value) "[x] " else "[ ] ") + label else line
                                }
                                onContentChange(plainText + marker + updated.joinToString("\n"))
                            },
                            colors = CheckboxDefaults.colors(checkedColor = ChecklistLilac, uncheckedColor = ChecklistMuted)
                        )
                        Text(label, color = if (checked) ChecklistMuted else ChecklistWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            onContentChange(plainText + marker + tasks.filterIndexed { i, _ -> i != index }.joinToString("\n"))
                        }) { Text("×", color = ChecklistMuted) }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newTask, onValueChange = { newTask = capitalizeFirstLetter(it) }, placeholder = { Text("Nowy punkt", color = ChecklistMuted) }, modifier = Modifier.weight(1f), singleLine = true)
                    TextButton(onClick = {
                        if (newTask.isNotBlank()) {
                            val next = tasks + ("[ ] " + newTask.trim())
                            onContentChange(plainText + marker + next.joinToString("\n"))
                            newTask = ""
                        }
                    }) { Text("Dodaj", color = ChecklistLilac) }
                }
            } else {
                Text("Dodaj punkty do odhaczania bezpośrednio w tej notatce.", color = ChecklistMuted, fontSize = 12.sp)
            }
        }
    }
}

private fun readChecklists(prefs: android.content.SharedPreferences): List<LocalChecklist> {
    return runCatching {
        val array = JSONArray(prefs.getString("lists", "[]"))
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val itemsArray = obj.optJSONArray("items") ?: JSONArray()
            val items = (0 until itemsArray.length()).map { j ->
                val item = itemsArray.getJSONObject(j)
                item.optString("text") to item.optBoolean("done")
            }
            LocalChecklist(obj.getString("id"), obj.getString("title"), items, false)
        }
    }.getOrDefault(emptyList())
}

private fun writeChecklists(lists: List<LocalChecklist>): String {
    val array = JSONArray()
    lists.forEach { list ->
        val items = JSONArray()
        list.items.forEach { (text, done) -> items.put(JSONObject().put("text", text).put("done", done)) }
        array.put(JSONObject().put("id", list.id).put("title", list.title).put("items", items))
    }
    return array.toString()
}


private fun capitalizeFirstLetter(value: String): String {
    val index = value.indexOfFirst { it.isLetter() }
    if (index < 0) return value
    return value.substring(0, index) + value[index].uppercase(java.util.Locale("pl", "PL")) + value.substring(index + 1)
}
