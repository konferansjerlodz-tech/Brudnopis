package pl.brudnopis.app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import pl.brudnopis.app.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.settingsDataStore by preferencesDataStore(name = "brudnopis_settings")
private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = BrudnopisDatabase.get(applicationContext)
        setContent {
            val vm: NotesViewModel = viewModel(factory = NotesViewModel.Factory(db.noteDao(), db.folderDao()))
            BrudnopisApp(vm)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(private val dao: NoteDao, private val folderDao: FolderDao) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedFolder = MutableStateFlow<Long?>(null) // null = wszystkie, -1 = bez folderu
    val searchText = query.asStateFlow()
    val selectedFolderId = selectedFolder.asStateFlow()
    val folders = folderDao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val notes = combine(query, selectedFolder) { q, folder -> q.trim() to folder }
        .flatMapLatest { (q, folder) ->
            when {
                q.isBlank() && folder == null -> dao.observeAll()
                q.isBlank() && folder == -1L -> dao.observeUnfiled()
                q.isBlank() -> dao.observeFolder(folder!!)
                folder == null -> dao.searchAll(q)
                folder == -1L -> dao.searchUnfiled(q)
                else -> dao.searchFolder(q, folder!!)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun search(value: String) { query.value = value }
    fun selectFolder(id: Long?) { selectedFolder.value = id }
    fun addFolder(name: String) { viewModelScope.launch { if (name.isNotBlank()) folderDao.insert(Folder(name = name.trim())) } }
    fun deleteFolder(folder: Folder) { viewModelScope.launch { folderDao.delete(folder) } }

    fun save(id: Long?, title: String, content: String, tags: String, folderId: Long?) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Bez tytułu" }
            if (id == null) dao.insert(Note(title = cleanTitle, content = content, tags = tags, folderId = folderId))
            else dao.update(Note(id = id, title = cleanTitle, content = content, tags = tags, folderId = folderId))
        }
    }
    fun delete(note: Note) { viewModelScope.launch { dao.delete(note) } }

    class Factory(private val dao: NoteDao, private val folderDao: FolderDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = NotesViewModel(dao, folderDao) as T
    }
}

@Composable
fun BrudnopisApp(vm: NotesViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dark by remember(context) {
        context.settingsDataStore.data.map { preferences -> preferences[DARK_MODE_KEY] ?: false }
    }.collectAsState(initial = false)
    var selected by remember { mutableStateOf<Note?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val currentFolder by vm.selectedFolderId.collectAsState()

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(primary = Color(0xFFB7C7FF), secondary = Color(0xFFB8C9C2), surface = Color(0xFF171A20), background = Color(0xFF101318))
        else lightColorScheme(primary = Color(0xFF405A91), secondary = Color(0xFF52645C), surface = Color(0xFFFFFBFF), background = Color(0xFFF6F6FA))
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                showSettings -> SettingsScreen(dark, { enabled -> scope.launch { context.settingsDataStore.edit { it[DARK_MODE_KEY] = enabled } } }, { showSettings = false })
                selected != null || creating -> {
                    val note = selected
                    EditorScreen(
                        note = note,
                        folders = vm.folders.collectAsState().value,
                        initialFolderId = note?.folderId ?: currentFolder?.takeIf { it > 0 },
                        onBack = { selected = null; creating = false },
                        onSave = { title, content, tags, folderId ->
                            vm.save(note?.id, title, content, tags, folderId)
                            selected = null; creating = false
                        },
                        onDelete = { if (note != null) vm.delete(note); selected = null; creating = false }
                    )
                    BackHandler { selected = null; creating = false }
                }
                else -> HomeScreen(
                    vm = vm,
                    onNew = { selected = null; creating = true },
                    onOpen = { selected = it },
                    onSettings = { showSettings = true }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(vm: NotesViewModel, onNew: () -> Unit, onOpen: (Note) -> Unit, onSettings: () -> Unit) {
    val notes by vm.notes.collectAsState()
    val folders by vm.folders.collectAsState()
    val query by vm.searchText.collectAsState()
    val selectedFolder by vm.selectedFolderId.collectAsState()
    var showAddFolder by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }

    Row(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.width(116.dp).fillMaxHeight(), tonalElevation = 2.dp) {
            Column(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 18.dp)) {
                Text("BRUDNOPIS", modifier = Modifier.padding(horizontal = 5.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(24.dp))
                Text("BIBLIOTEKA", modifier = Modifier.padding(start = 5.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(9.dp))
                FolderNavItem("Wszystkie", selectedFolder == null, null, onClick = { vm.selectFolder(null) })
                FolderNavItem("Bez folderu", selectedFolder == -1L, null, onClick = { vm.selectFolder(-1L) })
                HorizontalDivider(Modifier.padding(vertical = 9.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(folders, key = { it.id }) { folder ->
                        FolderNavItem(folder.name, selectedFolder == folder.id, folder, onClick = { vm.selectFolder(folder.id) }, onDelete = { folderToDelete = folder })
                    }
                }
                TextButton(onClick = { folderName = ""; showAddFolder = true }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Folder", style = MaterialTheme.typography.labelMedium)
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                TextButton(onClick = onSettings, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Wygląd", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(24.dp))
                Text("Twoje notatki", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(3.dp))
                Text(
                    when (selectedFolder) {
                        null -> "Wszystko, co chcesz zapamiętać"
                        -1L -> "Notatki bez folderu"
                        else -> folders.firstOrNull { it.id == selectedFolder }?.name ?: "Wybrany folder"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(value = query, onValueChange = vm::search, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Szukaj w notatkach…", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true, shape = RoundedCornerShape(18.dp))
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (query.isBlank()) "Ostatnie notatki" else "Wyniki wyszukiwania", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${notes.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                if (notes.isEmpty()) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), modifier = Modifier.size(42.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(if (query.isBlank()) "Tu zaczyna się Twój brudnopis" else "Nie znaleziono notatek", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text(if (query.isBlank()) "Zapisz pierwszą myśl, zanim ucieknie." else "Spróbuj wpisać inną frazę.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        if (query.isBlank()) {
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onNew, shape = RoundedCornerShape(14.dp)) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Nowa notatka")
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(11.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                        items(notes, key = { it.id }) { note -> NoteCard(note, onClick = { onOpen(note) }) }
                    }
                }
            }
            FloatingActionButton(onClick = onNew, modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
                containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(18.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Nowa notatka")
            }
        }
    }

    if (showAddFolder) AlertDialog(
        onDismissRequest = { showAddFolder = false },
        title = { Text("Nowy folder") },
        text = { OutlinedTextField(value = folderName, onValueChange = { folderName = it }, label = { Text("Nazwa folderu") }, singleLine = true) },
        confirmButton = { TextButton(onClick = { vm.addFolder(folderName); showAddFolder = false }) { Text("Utwórz") } },
        dismissButton = { TextButton(onClick = { showAddFolder = false }) { Text("Anuluj") } }
    )
    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text("Usunąć folder?") },
            text = { Text("Folder „${folder.name}” zostanie usunięty. Notatki pozostaną w aplikacji i trafią do „Bez folderu”.") },
            confirmButton = { TextButton(onClick = {
                vm.deleteFolder(folder)
                if (selectedFolder == folder.id) vm.selectFolder(null)
                folderToDelete = null
            }) { Text("Usuń") } },
            dismissButton = { TextButton(onClick = { folderToDelete = null }) { Text("Anuluj") } }
        )
    }
}

@Composable
fun FolderNavItem(name: String, selected: Boolean, folder: Folder? = null, onClick: () -> Unit, onDelete: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 1.dp).clickable(onClick = onClick)
            .then(if (selected) Modifier else Modifier).padding(horizontal = 5.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (selected) Icons.Default.FolderOpen else Icons.Default.Folder, contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(name, modifier = Modifier.weight(1f), maxLines = 2, style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
        if (folder != null && onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Usuń folder", modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun NoteCard(note: Note, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 2)
            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(7.dp))
                Text(note.content.trim(), maxLines = 3, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (note.tags.isNotBlank()) {
                    Text(note.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(3).joinToString("  ") { "#${it}" },
                        modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                } else { Spacer(Modifier.weight(1f)) }
                Text(SimpleDateFormat("dd.MM.yyyy", Locale("pl", "PL")).format(Date(note.updatedAt)),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EditorScreen(note: Note?, folders: List<Folder>, initialFolderId: Long?, onBack: () -> Unit,
                 onSave: (String, String, String, Long?) -> Unit, onDelete: () -> Unit) {
    var title by remember(note?.id) { mutableStateOf(note?.title ?: "") }
    var content by remember(note?.id) { mutableStateOf(note?.content ?: "") }
    var tags by remember(note?.id) { mutableStateOf(note?.tags ?: "") }
    var folderId by remember(note?.id) { mutableStateOf(note?.folderId ?: initialFolderId) }
    var folderMenu by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { TopAppBarCompat(if (note == null) "Nowa notatka" else "Edytuj notatkę", onBack, if (note != null) onDelete else null) },
        bottomBar = { Surface(shadowElevation = 6.dp) { Button(onClick = { onSave(title, content, tags, folderId) }, modifier = Modifier.fillMaxWidth().padding(14.dp), shape = RoundedCornerShape(14.dp)) { Text("Zapisz notatkę") } } }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Tytuł notatki") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
            Box {
                OutlinedButton(onClick = { folderMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Folder, contentDescription = null); Spacer(Modifier.width(8.dp))
                    Text(folders.firstOrNull { it.id == folderId }?.name ?: "Bez folderu")
                }
                DropdownMenu(expanded = folderMenu, onDismissRequest = { folderMenu = false }) {
                    DropdownMenuItem(text = { Text("Bez folderu") }, onClick = { folderId = null; folderMenu = false })
                    folders.forEach { folder -> DropdownMenuItem(text = { Text(folder.name) }, onClick = { folderId = folder.id; folderMenu = false }) }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(content, { content = it }, modifier = Modifier.fillMaxWidth().weight(1f), placeholder = { Text("Zapisz tutaj swoją myśl…") }, shape = RoundedCornerShape(14.dp))
            Spacer(Modifier.height(9.dp))
            OutlinedTextField(tags, { tags = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Tagi, oddzielone przecinkami") }, singleLine = true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarCompat(title: String, onBack: () -> Unit, onDelete: (() -> Unit)?) {
    TopAppBar(title = { Text(title, fontWeight = FontWeight.SemiBold) }, navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz") }
    }, actions = { if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Usuń notatkę") } })
}

@Composable
fun SettingsScreen(dark: Boolean, onDarkChange: (Boolean) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz") }
            Text("Ustawienia", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp)); Text("Wygląd", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth().clickable { onDarkChange(false) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text("Jasny motyw", Modifier.weight(1f)); RadioButton(selected = !dark, onClick = { onDarkChange(false) }) }
        Row(Modifier.fillMaxWidth().clickable { onDarkChange(true) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text("Ciemny motyw", Modifier.weight(1f)); RadioButton(selected = dark, onClick = { onDarkChange(true) }) }
        Spacer(Modifier.height(20.dp)); Text("Brudnopis 0.3.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Notatki i foldery są przechowywane lokalnie na tym urządzeniu.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
