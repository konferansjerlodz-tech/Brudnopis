package pl.brudnopis.app

import android.os.Bundle
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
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
private val FAVORITE_IDS_KEY = androidx.datastore.preferences.core.stringSetPreferencesKey("favorite_note_ids")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = BrudnopisDatabase.get(applicationContext)
        setContent {
            val vm: NotesViewModel = viewModel(factory = NotesViewModel.Factory(db.noteDao(), db.folderDao(), db.attachmentDao(), applicationContext))
            BrudnopisApp(vm)
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val dao: NoteDao,
    private val folderDao: FolderDao,
    private val attachmentDao: AttachmentDao,
    private val appContext: Context
) : ViewModel() {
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

    fun attachments(noteId: Long): Flow<List<NoteAttachment>> = attachmentDao.observeForNote(noteId)

    fun addAttachment(noteId: Long, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val resolver = appContext.contentResolver
                val displayName = resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null } ?: "Załącznik"
                val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                val extension = displayName.substringAfterLast('.', "")
                val storedName = UUID.randomUUID().toString() + if (extension.isNotBlank()) ".$extension" else ""
                val directory = File(appContext.filesDir, "attachments").apply { mkdirs() }
                val destination = File(directory, storedName)
                resolver.openInputStream(uri)?.use { input -> destination.outputStream().use { output -> input.copyTo(output) } }
                    ?: throw IllegalStateException("Nie można odczytać wybranego pliku")
                attachmentDao.insert(NoteAttachment(
                    noteId = noteId,
                    fileName = storedName,
                    displayName = displayName,
                    mimeType = mimeType,
                    sizeBytes = destination.length()
                ))
            }
        }
    }

    fun deleteAttachment(attachment: NoteAttachment) {
        viewModelScope.launch {
            File(File(appContext.filesDir, "attachments"), attachment.fileName).delete()
            attachmentDao.delete(attachment)
        }
    }

    class Factory(
        private val dao: NoteDao,
        private val folderDao: FolderDao,
        private val attachmentDao: AttachmentDao,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NotesViewModel(dao, folderDao, attachmentDao, appContext) as T
    }
}

@Composable
fun BrudnopisApp(vm: NotesViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dark by remember(context) {
        context.settingsDataStore.data.map { preferences -> preferences[DARK_MODE_KEY] ?: true }
    }.collectAsState(initial = false)
    var selected by remember { mutableStateOf<Note?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("notatki") }
    val favoriteIds by remember(context) { context.settingsDataStore.data.map { it[FAVORITE_IDS_KEY] ?: emptySet() } }.collectAsState(initial = emptySet())
    val currentFolder by vm.selectedFolderId.collectAsState()
    fun toggleFavorite(noteId: Long) { scope.launch { context.settingsDataStore.edit { prefs -> val next = (prefs[FAVORITE_IDS_KEY] ?: emptySet()).toMutableSet(); val key = noteId.toString(); if (!next.add(key)) next.remove(key); prefs[FAVORITE_IDS_KEY] = next } } }

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = Color(0xFFB7A1FF),
            onPrimary = Color(0xFF17132B),
            primaryContainer = Color(0xFF29294B),
            onPrimaryContainer = Color(0xFFE8E1FF),
            secondary = Color(0xFF91C8E8),
            surface = Color(0xD91B2541),
            surfaceVariant = Color(0xD92A3658),
            onSurface = Color(0xFFF4F2FF),
            onSurfaceVariant = Color(0xFFB5BEDB),
            background = Color.Transparent
        ) else lightColorScheme(
            primary = Color(0xFF55518B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE5E3FA),
            onPrimaryContainer = Color(0xFF29264D),
            secondary = Color(0xFF6689A8),
            surface = Color(0xFFFCFBFF),
            surfaceVariant = Color(0xFFE9E9F3),
            onSurface = Color(0xFF24243A),
            onSurfaceVariant = Color(0xFF6D7088),
            background = Color(0xFFF2F2F9)
        )
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color(0xFF101A35),
                        0.48f to Color(0xFF182747),
                        1f to Color(0xFF080F20)
                    )
                )
            )
            Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
                when {
                showSettings -> SettingsScreen(dark, { enabled -> scope.launch { context.settingsDataStore.edit { it[DARK_MODE_KEY] = enabled } } }, { showSettings = false })
                selected != null || creating -> {
                    val note = selected
                    val attachments by vm.attachments(note?.id ?: 0L).collectAsState(initial = emptyList())
                    EditorScreen(
                        note = note,
                        folders = vm.folders.collectAsState().value,
                        attachments = attachments,
                        onAddAttachment = { uri -> note?.let { vm.addAttachment(it.id, uri) } },
                        onDeleteAttachment = vm::deleteAttachment,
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
                    onSettings = { showSettings = true },
                    selectedTab = selectedTab,
                    onTabChange = { selectedTab = it },
                    favoriteIds = favoriteIds,
                    onToggleFavorite = ::toggleFavorite
                )
            }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: NotesViewModel, onNew: () -> Unit, onOpen: (Note) -> Unit, onSettings: () -> Unit, selectedTab: String, onTabChange: (String) -> Unit, favoriteIds: Set<String>, onToggleFavorite: (Long) -> Unit) {
    val notes by vm.notes.collectAsState()
    val folders by vm.folders.collectAsState()
    val query by vm.searchText.collectAsState()
    val selectedFolder by vm.selectedFolderId.collectAsState()
    var showAddFolder by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }
    var showFolders by remember { mutableStateOf(false) }
    val favoriteNotes = notes.filter { favoriteIds.contains(it.id.toString()) }
    val showingFavorites = selectedTab == "ulubione"
    val showingFolders = selectedTab == "foldery" || showFolders

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBarCompatHome(
                title = "Brudnopis",
                onSettings = onSettings
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xE6101830),
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(selected = selectedTab == "notatki", onClick = { onTabChange("notatki"); showFolders = false }, icon = { Icon(Icons.Default.Edit, contentDescription = null) }, label = { Text("Notatki") })
                NavigationBarItem(selected = showingFavorites, onClick = { onTabChange("ulubione"); showFolders = false }, icon = { Icon(Icons.Default.Star, contentDescription = null) }, label = { Text("Ulubione") })
                NavigationBarItem(selected = selectedTab == "ustawienia", onClick = onSettings, icon = { Icon(Icons.Default.Settings, contentDescription = null) }, label = { Text("Ustawienia") })
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNew,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Nowa notatka") }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(18.dp))
            if (!showingFolders && !showingFavorites) {
                MoonlitHeader()
                Spacer(Modifier.height(14.dp))
            } else if (showingFavorites) {
                Text("Ulubione", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Notatki, do których chcesz szybko wracać", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
            } else {
                Text(
                    "Twoja przestrzeń",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Wybierz miejsce, w którym chcesz pracować.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(18.dp))
            }

            if (!showingFolders && !showingFavorites) {
                OutlinedTextField(
                    value = query,
                    onValueChange = vm::search,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Szukaj notatek…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(Modifier.height(20.dp))
                Text("Foldery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (folders.isEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().clickable { showFolders = true }
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text("Utwórz pierwszy folder", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                } else {
                    val folderAccents = listOf(Color(0xFF399BFF), Color(0xFF9B63F6), Color(0xFF62C95B), Color(0xFFFFA33B), Color(0xFF28B8D0), Color(0xFFEC5C9B))
                    folders.take(6).chunked(2).forEachIndexed { rowIndex, pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEachIndexed { columnIndex, folder ->
                                val accent = folderAccents[(rowIndex * 2 + columnIndex) % folderAccents.size]
                                Surface(
                                    color = if (selectedFolder == folder.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).clickable { vm.selectFolder(folder.id) }
                                ) {
                                    Row(Modifier.padding(horizontal = 11.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = accent.copy(alpha = 0.20f), shape = RoundedCornerShape(9.dp), modifier = Modifier.size(30.dp)) {
                                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp)) }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(folder.name, maxLines = 1, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(7.dp))
                    }
                    if (folders.size > 6) {
                        TextButton(onClick = { showFolders = true }, contentPadding = PaddingValues(0.dp)) { Text("Zobacz wszystkie foldery") }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (query.isBlank()) "Ostatnie notatki" else "Wyniki wyszukiwania",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("${notes.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                if (notes.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().weight(1f).padding(top = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(24.dp), modifier = Modifier.size(76.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                            }
                        }
                        Spacer(Modifier.height(15.dp))
                        Text(if (query.isBlank()) "Zacznij od jednej myśli" else "Brak wyników",
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(5.dp))
                        Text("Zapisz coś, do czego chcesz wrócić.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(notes, key = { it.id }) { note -> NoteCard(note, favoriteIds.contains(note.id.toString()), { onToggleFavorite(note.id) }, onClick = { onOpen(note) }) }
                    }
                }
            } else if (showingFavorites) {
                if (favoriteNotes.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(top = 42.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.StarBorder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Tu pojawią się ulubione", fontWeight = FontWeight.Bold)
                        Text("Oznacz gwiazdką ważną notatkę.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                        items(favoriteNotes, key = { it.id }) { note -> NoteCard(note, true, { onToggleFavorite(note.id) }, onClick = { onOpen(note) }) }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Twoje foldery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { folderName = ""; showAddFolder = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                        Text("Dodaj")
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    item {
                        FolderChoiceCard("Wszystkie notatki", selectedFolder == null, { vm.selectFolder(null) }, null)
                    }
                    item {
                        FolderChoiceCard("Bez folderu", selectedFolder == -1L, { vm.selectFolder(-1L) }, null)
                    }
                    items(folders, key = { it.id }) { folder ->
                        FolderChoiceCard(folder.name, selectedFolder == folder.id, { vm.selectFolder(folder.id) }) {
                            folderToDelete = folder
                        }
                    }
                }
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
fun MoonlitHeader() {
    val context = LocalContext.current
    val landscape = remember {
        val source = BitmapFactory.decodeResource(context.resources, R.drawable.moonlit_lake)
        Bitmap.createBitmap(source, 802, 422, 306, 336).asImageBitmap().also { source.recycle() }
    }
    Box(Modifier.fillMaxWidth().height(222.dp).clip(RoundedCornerShape(25.dp))) {
        Image(landscape, contentDescription = "Księżyc nad jeziorem i leśny pomost",
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xC9091229), Color(0x55101932), Color(0x11101932)))))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x22101932), Color.Transparent, Color(0xAA080F20)))))
        Column(Modifier.align(Alignment.BottomStart).padding(start = 19.dp, end = 16.dp, bottom = 19.dp)) {
            Text("Spisz to,", color = Color.White, fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.headlineMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            Text("co ważne…", color = Color.White, fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.headlineMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        }
    }
}
@Composable
fun TopAppBarCompatHome(title: String, onSettings: () -> Unit) {
    Surface(color = Color.Transparent) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text("☾", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Ustawienia", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun FolderChoiceCard(name: String, selected: Boolean, onClick: () -> Unit, onDelete: (() -> Unit)? = null) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(17.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            if (selected) Text("Wybrany", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            if (onDelete != null) IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Usuń folder", modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@Composable
fun FolderNavItem(name: String, selected: Boolean, folder: Folder? = null, onClick: () -> Unit, onDelete: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(start = 8.dp, end = 3.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(if (selected) Icons.Default.FolderOpen else Icons.Default.Folder, contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(name, modifier = Modifier.weight(1f), maxLines = 2, style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
        if (folder != null && onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(25.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Usuń folder", modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun NoteCard(note: Note, isFavorite: Boolean, onToggleFavorite: () -> Unit, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xE6222D50))
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0x333F8BFF), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(42.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF9BC8FF), modifier = Modifier.size(21.dp))
                    }
                }
                Spacer(Modifier.width(11.dp))
                Text(note.title.ifBlank { "Bez tytułu" }, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, maxLines = 2, color = MaterialTheme.colorScheme.onSurface)
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                    Icon(if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder, contentDescription = if (isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych", tint = if (isFavorite) Color(0xFFFFB84D) else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(7.dp))
                Text(note.content.trim(), maxLines = 3, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight)
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    note.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(2).forEach { tag ->
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(30.dp)) {
                            Text("#${tag}", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, maxLines = 1)
                        }
                    }
                }
                Text(SimpleDateFormat("d MMM", Locale("pl", "PL")).format(Date(note.updatedAt)),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun EditorScreen(
    note: Note?,
    folders: List<Folder>,
    initialFolderId: Long?,
    attachments: List<NoteAttachment>,
    onAddAttachment: (Uri) -> Unit,
    onDeleteAttachment: (NoteAttachment) -> Unit,
    onBack: () -> Unit,
    onSave: (String, String, String, Long?) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach(onAddAttachment)
    }
    var title by remember(note?.id) { mutableStateOf(note?.title ?: "") }
    var content by remember(note?.id) { mutableStateOf(note?.content ?: "") }
    var tags by remember(note?.id) { mutableStateOf(note?.tags ?: "") }
    var folderId by remember(note?.id) { mutableStateOf(note?.folderId ?: initialFolderId) }
    var folderMenu by remember { mutableStateOf(false) }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBarCompat(if (note == null) "Nowa notatka" else "Edytuj notatkę", onBack, if (note != null) onDelete else null)
        },
        bottomBar = {
            Surface(color = Color(0xE6101830), shadowElevation = 0.dp) {
                Button(
                    onClick = { onSave(title, content, tags, folderId) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Zapisz notatkę", fontWeight = FontWeight.SemiBold) }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(if (note == null) "NOWA MYŚL" else "EDYCJA", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            TextField(
                value = title, onValueChange = { title = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Nadaj notatce tytuł", fontWeight = FontWeight.Medium) },
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                singleLine = true, shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.height(12.dp))
            Box {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { folderMenu = true }
                ) {
                    Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("ZAPISZ W", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(folders.firstOrNull { it.id == folderId }?.name ?: "Bez folderu",
                                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Zmień", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                DropdownMenu(expanded = folderMenu, onDismissRequest = { folderMenu = false }) {
                    DropdownMenuItem(text = { Text("Bez folderu") }, onClick = { folderId = null; folderMenu = false })
                    folders.forEach { folder ->
                        DropdownMenuItem(text = { Text(folder.name) }, onClick = { folderId = folder.id; folderMenu = false })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = content, onValueChange = { content = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                placeholder = { Text("Zacznij pisać…") },
                shape = RoundedCornerShape(17.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
            Spacer(Modifier.height(11.dp))
            Text("Dodaj coś do notatki", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                AttachmentAction("Zdjęcie", Icons.Default.Image, note != null, Modifier.weight(1f)) { attachmentPicker.launch(arrayOf("image/*")) }
                AttachmentAction("Plik PDF", Icons.Default.PictureAsPdf, note != null, Modifier.weight(1f)) { attachmentPicker.launch(arrayOf("application/pdf")) }
                AttachmentAction("Dyktafon", Icons.Default.Mic, false, Modifier.weight(1f)) { }
                AttachmentAction("Rysunek", Icons.Default.Brush, false, Modifier.weight(1f)) { }
            }
            Spacer(Modifier.height(10.dp))
            Text(if (note == null) "Zapisz notatkę, aby dodawać załączniki." else if (attachments.isEmpty()) "Zdjęcia i dokumenty PDF" else "${attachments.size} załącznik(i)",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (attachments.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(attachments, key = { it.id }) { attachment ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                .clickable {
                                    val file = File(File(context.filesDir, "attachments"), attachment.fileName)
                                    val contentUri = FileProvider.getUriForFile(
                                        context, context.packageName + ".fileprovider", file
                                    )
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(contentUri, attachment.mimeType)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(attachment.displayName, modifier = Modifier.weight(1f),
                                maxLines = 1, style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { onDeleteAttachment(attachment) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Usuń załącznik",
                                    modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
            OutlinedTextField(
                value = tags, onValueChange = { tags = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Tagi: praca, pomysły, ważne") },
                leadingIcon = { Text("#", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                singleLine = true, shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
fun AttachmentAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(72.dp).clickable(enabled = enabled, onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.82f else 0.38f),
        shape = RoundedCornerShape(15.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            Spacer(Modifier.height(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarCompat(title: String, onBack: () -> Unit, onDelete: (() -> Unit)?) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Wstecz") } },
        actions = { if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Usuń notatkę") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, titleContentColor = Color(0xFFF5F3FF), navigationIconContentColor = Color(0xFFE2DFFF), actionIconContentColor = Color(0xFFE2DFFF))
    )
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
        Spacer(Modifier.height(20.dp)); Text("Brudnopis 0.9.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Notatki i foldery są przechowywane lokalnie na tym urządzeniu.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
