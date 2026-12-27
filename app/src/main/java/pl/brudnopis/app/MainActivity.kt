package pl.brudnopis.app

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pl.brudnopis.app.data.AttachmentDao
import pl.brudnopis.app.data.BrudnopisDatabase
import pl.brudnopis.app.data.Folder
import pl.brudnopis.app.data.FolderDao
import pl.brudnopis.app.data.Note
import pl.brudnopis.app.data.NoteAttachment
import pl.brudnopis.app.data.NoteDao

private val Context.settingsDataStore by preferencesDataStore(name = "brudnopis_settings")
private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
private val FAVORITE_IDS_KEY = stringSetPreferencesKey("favorite_note_ids")

private val NightBgTop = Color(0xFF101A35)
private val NightBgMid = Color(0xFF182747)
private val NightBgBottom = Color(0xFF080F20)
private val CardBg = Color(0xE6222D50)
private val CardBgSoft = Color(0xCC1A2440)
private val AccentPurple = Color(0xFFB7A1FF)
private val AccentGold = Color(0xFFFFB84D)
private val TextMuted = Color(0xFFB5BEDB)
private val FolderAccents = listOf(
    Color(0xFF3DB8A8),
    Color(0xFF7B6CF6),
    Color(0xFFB06CF6),
    Color(0xFFF0A040),
    Color(0xFF399BFF),
    Color(0xFFEC5C9B)
)


@Composable
fun MoonlitBackdrop(modifier: Modifier = Modifier, dim: Float = 0.45f) {
    val context = LocalContext.current
    val bmp = remember {
        runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.moonlit_lake)?.asImageBitmap()
        }.getOrNull()
    }
    Box(modifier.fillMaxSize()) {
        if (bmp != null) {
            Image(bitmap = bmp, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Box(Modifier.fillMaxSize().background(Color(0xFF0B1428)))
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xBB0A1228),
                    0.4f to Color(0x770B1834),
                    1f to Color(0xF2080E1C)
                )
            )
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = BrudnopisDatabase.get(applicationContext)
        setContent {
            val vm: NotesViewModel = viewModel(
                factory = NotesViewModel.Factory(
                    db.noteDao(),
                    db.folderDao(),
                    db.attachmentDao(),
                    applicationContext
                )
            )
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
    private val selectedFolder = MutableStateFlow<Long?>(null)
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

    fun search(value: String) {
        query.value = value
    }

    fun selectFolder(id: Long?) {
        selectedFolder.value = id
    }

    fun addFolder(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) folderDao.insert(Folder(name = name.trim()))
        }
    }

    fun deleteFolder(folder: Folder) {
        viewModelScope.launch { folderDao.delete(folder) }
    }

    fun save(id: Long?, title: String, content: String, tags: String, folderId: Long?) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Bez tytułu" }
            if (id == null) {
                dao.insert(Note(title = cleanTitle, content = content, tags = tags, folderId = folderId))
            } else {
                dao.update(Note(id = id, title = cleanTitle, content = content, tags = tags, folderId = folderId))
            }
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch { dao.delete(note) }
    }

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
                resolver.openInputStream(uri)?.use { input ->
                    destination.outputStream().use { output -> input.copyTo(output) }
                } ?: throw IllegalStateException("Nie można odczytać wybranego pliku")
                attachmentDao.insert(
                    NoteAttachment(
                        noteId = noteId,
                        fileName = storedName,
                        displayName = displayName,
                        mimeType = mimeType,
                        sizeBytes = destination.length()
                    )
                )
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
        context.settingsDataStore.data.map { it[DARK_MODE_KEY] ?: true }
    }.collectAsState(initial = true)
    var selected by remember { mutableStateOf<Note?>(null) }
    var creating by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showFolders by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("notatki") }
    val favoriteIds by remember(context) {
        context.settingsDataStore.data.map { it[FAVORITE_IDS_KEY] ?: emptySet() }
    }.collectAsState(initial = emptySet())
    val currentFolder by vm.selectedFolderId.collectAsState()

    fun toggleFavorite(noteId: Long) {
        scope.launch {
            context.settingsDataStore.edit { prefs ->
                val next = (prefs[FAVORITE_IDS_KEY] ?: emptySet()).toMutableSet()
                val key = noteId.toString()
                if (!next.add(key)) next.remove(key)
                prefs[FAVORITE_IDS_KEY] = next
            }
        }
    }

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = AccentPurple,
                onPrimary = Color(0xFF17132B),
                primaryContainer = Color(0xFF29294B),
                onPrimaryContainer = Color(0xFFE8E1FF),
                secondary = Color(0xFF91C8E8),
                surface = CardBg,
                surfaceVariant = Color(0xD92A3658),
                onSurface = Color(0xFFF4F2FF),
                onSurfaceVariant = TextMuted,
                background = Color.Transparent
            )
        } else {
            lightColorScheme(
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
        }
    ) {
        Box(Modifier.fillMaxSize()) {
            if (dark) {
                MoonlitBackdrop(dim = 0.35f)
            } else {
                Box(Modifier.fillMaxSize().background(Color(0xFFF0F1F7)))
            }
            Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
                when {
                    showSettings -> SettingsScreen(
                        dark = dark,
                        onDarkChange = { enabled ->
                            scope.launch { context.settingsDataStore.edit { it[DARK_MODE_KEY] = enabled } }
                        },
                        onBack = { showSettings = false }
                    )
                    selected != null || creating -> {
                        val note = selected
                        val attachments by vm.attachments(note?.id ?: 0L).collectAsState(initial = emptyList())
                        EditorScreen(
                            note = note,
                            folders = vm.folders.collectAsState().value,
                            attachments = attachments,
                            isFavorite = note != null && favoriteIds.contains(note.id.toString()),
                            onToggleFavorite = { note?.let { toggleFavorite(it.id) } },
                            onAddAttachment = { uri -> note?.let { vm.addAttachment(it.id, uri) } },
                            onDeleteAttachment = vm::deleteAttachment,
                            initialFolderId = note?.folderId ?: currentFolder?.takeIf { it > 0 },
                            onBack = { selected = null; creating = false },
                            onSave = { title, content, tags, folderId ->
                                vm.save(note?.id, title, content, tags, folderId)
                                selected = null
                                creating = false
                            },
                            onDelete = {
                                if (note != null) vm.delete(note)
                                selected = null
                                creating = false
                            }
                        )
                        BackHandler { selected = null; creating = false }
                    }
                    showSearch -> {
                        SearchScreen(
                            vm = vm,
                            favoriteIds = favoriteIds,
                            onBack = { showSearch = false; vm.search("") },
                            onOpen = { selected = it; showSearch = false },
                            onToggleFavorite = ::toggleFavorite
                        )
                        BackHandler { showSearch = false; vm.search("") }
                    }
                    showFolders -> {
                        FoldersScreen(
                            vm = vm,
                            onBack = { showFolders = false },
                            onOpenFolder = { id ->
                                vm.selectFolder(id)
                                showFolders = false
                                selectedTab = "notatki"
                            }
                        )
                        BackHandler { showFolders = false }
                    }
                    else -> HomeScreen(
                        vm = vm,
                        onNew = { selected = null; creating = true },
                        onOpen = { selected = it },
                        onSettings = { showSettings = true },
                        onSearch = { showSearch = true },
                        onAllFolders = { showFolders = true },
                        selectedTab = selectedTab,
                        onTabChange = { tab ->
                            selectedTab = tab
                            if (tab == "ustawienia") showSettings = true
                        },
                        favoriteIds = favoriteIds,
                        onToggleFavorite = ::toggleFavorite
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    vm: NotesViewModel,
    onNew: () -> Unit,
    onOpen: (Note) -> Unit,
    onSettings: () -> Unit,
    onSearch: () -> Unit,
    onAllFolders: () -> Unit,
    selectedTab: String,
    onTabChange: (String) -> Unit,
    favoriteIds: Set<String>,
    onToggleFavorite: (Long) -> Unit
) {
    val notes by vm.notes.collectAsState()
    val folders by vm.folders.collectAsState()
    val selectedFolder by vm.selectedFolderId.collectAsState()
    val showingFavorites = selectedTab == "ulubione"
    val visibleNotes = if (showingFavorites) {
        notes.filter { favoriteIds.contains(it.id.toString()) }
    } else {
        notes
    }
    val counts = remember(notes) {
        notes.groupingBy { it.folderId }.eachCount()
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            HomeTopBar(
                onMenu = onAllFolders,
                onSearch = onSearch,
                onSettings = onSettings
            )
        },
        bottomBar = {
            BottomNav(
                selectedTab = selectedTab,
                onTabChange = onTabChange,
                onSettings = onSettings
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNew,
                containerColor = AccentPurple,
                contentColor = Color(0xFF17132B),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nowa notatka")
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 10.dp)
        ) {
            Surface(
                color = Color(0xCC121C38),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp)
        ) {
            if (!showingFavorites) {
                item {
                    Spacer(Modifier.height(8.dp))
                    MoonlitHeader()
                    Spacer(Modifier.height(22.dp))
                    SectionHeader(
                        title = "Foldery",
                        action = "Zobacz wszystkie",
                        onAction = onAllFolders
                    )
                    Spacer(Modifier.height(12.dp))
                    if (folders.isEmpty()) {
                        EmptyFoldersHint(onClick = onAllFolders)
                    } else {
                        folders.chunked(2).forEachIndexed { rowIndex, pair ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                            ) {
                                pair.forEachIndexed { col, folder ->
                                    val accent = FolderAccents[(rowIndex * 2 + col) % FolderAccents.size]
                                    val count = counts[folder.id] ?: 0
                                    FolderChip(
                                        name = folder.name,
                                        count = count,
                                        accent = accent,
                                        selected = selectedFolder == folder.id,
                                        onClick = {
                                            vm.selectFolder(
                                                if (selectedFolder == folder.id) null else folder.id
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    SectionHeader(
                        title = if (selectedFolder == null) "Ostatnie notatki" else "Notatki w folderze",
                        action = if (selectedFolder != null) "Wszystkie" else null,
                        onAction = { vm.selectFolder(null) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            } else {
                item {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Ulubione",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Notatki, do których chcesz szybko wracać",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (visibleNotes.isEmpty()) {
                item {
                    EmptyNotesHint(favorites = showingFavorites)
                }
            } else {
                items(visibleNotes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        isFavorite = favoriteIds.contains(note.id.toString()),
                        onToggleFavorite = { onToggleFavorite(note.id) },
                        onClick = { onOpen(note) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
            } // Surface glass
        } // Box
    }
}

@Composable
private fun HomeTopBar(onMenu: () -> Unit, onSearch: () -> Unit, onSettings: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Default.Folder, contentDescription = "Foldery", tint = MaterialTheme.colorScheme.onSurface)
        }
        Icon(
            Icons.Default.Edit,
            contentDescription = null,
            tint = AccentPurple,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "Brudnopis",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSearch) {
            Icon(Icons.Default.Search, contentDescription = "Szukaj", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.MoreVert, contentDescription = "Więcej", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BottomNav(selectedTab: String, onTabChange: (String) -> Unit, onSettings: () -> Unit) {
    NavigationBar(
        containerColor = Color(0xF0101830),
        tonalElevation = 0.dp,
        modifier = Modifier.navigationBarsPadding()
    ) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = AccentPurple,
            selectedTextColor = AccentPurple,
            unselectedIconColor = TextMuted,
            unselectedTextColor = TextMuted,
            indicatorColor = Color(0x332B2450)
        )
        NavigationBarItem(
            selected = selectedTab == "notatki",
            onClick = { onTabChange("notatki") },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Notatki") },
            colors = colors
        )
        NavigationBarItem(
            selected = selectedTab == "ulubione",
            onClick = { onTabChange("ulubione") },
            icon = { Icon(Icons.Default.Star, contentDescription = null) },
            label = { Text("Ulubione") },
            colors = colors
        )
        NavigationBarItem(
            selected = selectedTab == "ustawienia",
            onClick = {
                onTabChange("ustawienia")
                onSettings()
            },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Ustawienia") },
            colors = colors
        )
    }
}

@Composable
private fun SectionHeader(title: String, action: String?, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            Text(
                action,
                color = AccentPurple,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clickable(onClick = onAction)
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AccentPurple,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FolderChip(
    name: String,
    count: Int,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) Color(0xFF2A3658) else CardBgSoft,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .then(
                if (selected) Modifier.border(1.dp, AccentPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                else Modifier
            )
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = accent.copy(alpha = 0.22f), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                count.toString(),
                color = TextMuted,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
fun MoonlitHeader() {
    val context = LocalContext.current
    val landscape = remember {
        runCatching {
            val source = BitmapFactory.decodeResource(context.resources, R.drawable.moonlit_lake)
            Bitmap.createBitmap(source, 802, 422, 306, 336).asImageBitmap().also { source.recycle() }
        }.getOrNull()
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        if (landscape != null) {
            Image(
                bitmap = landscape,
                contentDescription = "Księżyc nad jeziorem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1A2A4A), Color(0xFF0A1228)))
                    )
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xC9091229), Color(0x55101932), Color(0x11101932))
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x22101932), Color.Transparent, Color(0xAA080F20))
                    )
                )
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, end = 16.dp, bottom = 20.dp)
        ) {
            Text(
                "Spisz to,",
                color = Color.White,
                fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.headlineMedium,
                fontStyle = FontStyle.Italic
            )
            Text(
                "co ważne…",
                color = Color.White,
                fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.headlineMedium,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
fun NoteCard(
    note: Note,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isFavorite) Color(0x33FFB84D) else Color(0x333F8BFF),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isFavorite) Icons.Default.Star else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isFavorite) AccentGold else Color(0xFF9BC8FF),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    note.title.ifBlank { "Bez tytułu" },
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        note.content.trim(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    formatRelative(note.updatedAt),
                    color = TextMuted.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "Opcje", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun FoldersScreen(vm: NotesViewModel, onBack: () -> Unit, onOpenFolder: (Long?) -> Unit) {
    val folders by vm.folders.collectAsState()
    val notes by vm.notes.collectAsState()
    val counts = remember(notes) { notes.groupingBy { it.folderId }.eachCount() }
    var showAdd by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScreenTopBar(
                title = "Foldery",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showAdd = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Nowy folder", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            // Subtle moonlit backdrop on the right
            val context = LocalContext.current
            val bg = remember {
                runCatching {
                    BitmapFactory.decodeResource(context.resources, R.drawable.moonlit_lake)?.asImageBitmap()
                }.getOrNull()
            }
            if (bg != null) {
                Image(
                    bitmap = bg,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth()
                        .height(280.dp)
                        .padding(start = 40.dp)
                )
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(NightBgBottom.copy(alpha = 0.2f), NightBgBottom.copy(alpha = 0.92f))
                            )
                        )
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    FolderListRow(
                        name = "Wszystkie",
                        subtitle = "${notes.size} notatek",
                        accent = AccentPurple,
                        onClick = { onOpenFolder(null) }
                    )
                }
                items(folders, key = { it.id }) { folder ->
                    val accent = FolderAccents[(folder.id % FolderAccents.size).toInt()]
                    val count = counts[folder.id] ?: 0
                    FolderListRow(
                        name = folder.name,
                        subtitle = polishCount(count),
                        accent = accent,
                        onClick = { onOpenFolder(folder.id) },
                        onLongClick = { folderToDelete = folder }
                    )
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nowy folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    placeholder = { Text("Nazwa folderu") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addFolder(folderName)
                    folderName = ""
                    showAdd = false
                }) { Text("Utwórz") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Anuluj") }
            }
        )
    }
    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text("Usunąć folder?") },
            text = { Text("Notatki z „${folder.name}” pozostaną w aplikacji bez folderu.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteFolder(folder)
                    folderToDelete = null
                }) { Text("Usuń") }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) { Text("Anuluj") }
            }
        )
    }
}

@Composable
private fun FolderListRow(
    name: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = accent.copy(alpha = 0.22f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }
}

@Composable
fun SearchScreen(
    vm: NotesViewModel,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onOpen: (Note) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    val query by vm.searchText.collectAsState()
    val notes by vm.notes.collectAsState()
    val folders by vm.folders.collectAsState()
    var filter by remember { mutableStateOf("wszystkie") }

    val filtered = when (filter) {
        "notatki" -> notes
        "foldery" -> emptyList()
        else -> notes
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Column(
                Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Surface(
                        color = CardBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            BasicTextField(
                                value = query,
                                onValueChange = vm::search,
                                singleLine = true,
                                textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp),
                                cursorBrush = SolidColor(AccentPurple),
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) {
                                        Text("Szukaj…", color = TextMuted)
                                    }
                                    inner()
                                }
                            )
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { vm.search("") }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Wyczyść", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("wszystkie" to "Wszystkie", "notatki" to "Notatki", "foldery" to "Foldery").forEach { (id, label) ->
                        val selected = filter == id
                        Surface(
                            color = if (selected) AccentPurple else CardBg,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.clickable { filter = id }
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                color = if (selected) Color(0xFF17132B) else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(horizontal = 18.dp),
            contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filter == "foldery") {
                items(folders.filter {
                    query.isBlank() || it.name.contains(query, ignoreCase = true)
                }) { folder ->
                    val accent = FolderAccents[(folder.id % FolderAccents.size).toInt()]
                    FolderListRow(
                        name = folder.name,
                        subtitle = "Folder",
                        accent = accent,
                        onClick = {
                            vm.selectFolder(folder.id)
                            onBack()
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        isFavorite = favoriteIds.contains(note.id.toString()),
                        onToggleFavorite = { onToggleFavorite(note.id) },
                        onClick = { onOpen(note) }
                    )
                }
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
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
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
    var showTags by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    if (note == null) "Nowa notatka" else "Edycja",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (note != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Ulubione",
                            tint = if (isFavorite) AccentGold else TextMuted
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń", tint = TextMuted)
                    }
                }
                Surface(
                    color = AccentPurple,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onSave(title, content, tags, folderId) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = "Zapisz", tint = Color(0xFF17132B))
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color(0xF0101830)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorTool(Icons.Default.Image, "Obraz", enabled = note != null) {
                        attachmentPicker.launch(arrayOf("image/*", "application/pdf", "*/*"))
                    }
                    EditorTool(Icons.Default.AttachFile, "Plik", enabled = note != null) {
                        attachmentPicker.launch(arrayOf("*/*"))
                    }
                    EditorTool(Icons.Default.Mic, "Audio", enabled = false) {}
                    EditorTool(Icons.Default.Tag, "Tag", enabled = true) { showTags = !showTags }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Surface(color = CardBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(AccentPurple),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (title.isEmpty()) Text("Tytuł notatki…", color = TextMuted)
                            inner()
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                Box {
                    Surface(
                        color = CardBg,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.clickable { folderMenu = true }
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val folderName = folders.find { it.id == folderId }?.name ?: "Ogólne"
                            val accent = folderId?.let { FolderAccents[(it % FolderAccents.size).toInt()] } ?: Color(0xFF3DB8A8)
                            Icon(Icons.Default.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(folderName, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    DropdownMenu(expanded = folderMenu, onDismissRequest = { folderMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Bez folderu") },
                            onClick = { folderId = null; folderMenu = false }
                        )
                        folders.forEach { folder ->
                            DropdownMenuItem(
                                text = { Text(folder.name) },
                                onClick = { folderId = folder.id; folderMenu = false }
                            )
                        }
                    }
                }
                Surface(
                    color = if (isFavorite) Color(0x33FFB84D) else CardBg,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleFavorite)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = if (isFavorite) AccentGold else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    color = CardBg,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { showTags = !showTags }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tag, contentDescription = "Tagi", tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (showTags) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Tagi (oddzielone przecinkiem)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = CardBg,
                        focusedContainerColor = CardBg,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = AccentPurple
                    )
                )
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                color = CardBg,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
            ) {
                BasicTextField(
                    value = content,
                    onValueChange = { content = it },
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    ),
                    cursorBrush = SolidColor(AccentPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    decorationBox = { inner ->
                        if (content.isEmpty()) {
                            Text("Twoja notatka…", color = TextMuted)
                        }
                        inner()
                    }
                )
            }

            if (note != null) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AttachFile, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Załączniki (${attachments.size})",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (attachments.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        attachments.forEach { attachment ->
                            AttachmentThumb(attachment, context) { onDeleteAttachment(attachment) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TextMuted.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable {
                            attachmentPicker.launch(arrayOf("image/*", "application/pdf", "*/*"))
                        }
                ) {
                    Box(Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                        Text("+ Dodaj załącznik", color = TextMuted)
                    }
                }
                if (note.id == 0L) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Zapisz notatkę, aby dodać załączniki.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Spacer(Modifier.height(14.dp))
                Text(
                    "Zapisz notatkę, a potem będziesz mógł dodać załączniki.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EditorTool(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (enabled) MaterialTheme.colorScheme.onSurface else TextMuted.copy(alpha = 0.4f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun AttachmentThumb(attachment: NoteAttachment, context: Context, onDelete: () -> Unit) {
    val isImage = attachment.mimeType.startsWith("image/")
    val isPdf = attachment.mimeType.contains("pdf")
    Surface(color = CardBgSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.width(110.dp)) {
        Box {
            Column(
                Modifier
                    .padding(10.dp)
                    .clickable {
                        runCatching {
                            val file = File(File(context.filesDir, "attachments"), attachment.fileName)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(uri, attachment.mimeType)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2A3658)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        when {
                            isImage -> Icons.Default.Image
                            isPdf -> Icons.Default.PictureAsPdf
                            else -> Icons.Default.AttachFile
                        },
                        contentDescription = null,
                        tint = if (isPdf) Color(0xFFFF6B6B) else AccentPurple
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    attachment.displayName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Usuń", tint = TextMuted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun SettingsScreen(dark: Boolean, onDarkChange: (Boolean) -> Unit, onBack: () -> Unit) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScreenTopBar(title = "Ustawienia", onBack = onBack)
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Wygląd", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ThemeCard(
                    title = "Jasny",
                    icon = Icons.Outlined.LightMode,
                    selected = !dark,
                    onClick = { onDarkChange(false) },
                    modifier = Modifier.weight(1f)
                )
                ThemeCard(
                    title = "Ciemny",
                    icon = Icons.Outlined.DarkMode,
                    selected = dark,
                    onClick = { onDarkChange(true) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(22.dp))
            SettingsRow(
                icon = Icons.Default.Cloud,
                title = "Synchronizacja danych",
                subtitle = "Dane są przechowywane lokalnie na Twoim urządzeniu."
            )
            Spacer(Modifier.height(10.dp))
            SettingsRow(
                icon = Icons.Default.Info,
                title = "Informacje",
                subtitle = "Brudnopis v0.9.3-glass"
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ThemeCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) Color(0xFF2A3658) else CardBg,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .then(
                if (selected) Modifier.border(1.5.dp, AccentPurple, RoundedCornerShape(18.dp))
                else Modifier
            )
    ) {
        Column(
            Modifier.padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) AccentPurple else TextMuted, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String) {
    Surface(color = CardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0x332B2450), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = AccentPurple, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
        }
    }
}

@Composable
private fun ScreenTopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wstecz", tint = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        actions()
    }
}

@Composable
private fun EmptyFoldersHint(onClick: () -> Unit) {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Folder, contentDescription = null, tint = AccentPurple)
            Spacer(Modifier.width(10.dp))
            Text("Utwórz pierwszy folder", color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun EmptyNotesHint(favorites: Boolean) {
    Surface(color = CardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(
                if (favorites) "Brak ulubionych" else "Brak notatek",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (favorites) "Dodaj gwiazdkę przy notatce, aby pojawiła się tutaj."
                else "Dotknij + i zapisz pierwszą myśl.",
                color = TextMuted,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun formatRelative(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val day = 24 * 60 * 60 * 1000L
    val time = SimpleDateFormat("HH:mm", Locale("pl", "PL")).format(Date(timestamp))
    return when {
        diff < day && SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(timestamp)) ==
            SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date(now)) -> "Dzisiaj, $time"
        diff < 2 * day -> "Wczoraj, $time"
        else -> SimpleDateFormat("d MMM, HH:mm", Locale("pl", "PL")).format(Date(timestamp))
    }
}

private fun polishCount(n: Int): String {
    val mod10 = n % 10
    val mod100 = n % 100
    val word = when {
        n == 1 -> "notatka"
        mod10 in 2..4 && mod100 !in 12..14 -> "notatki"
        else -> "notatek"
    }
    return "$n $word"
}
