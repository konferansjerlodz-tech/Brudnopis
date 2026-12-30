package pl.brudnopis.app

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TextRange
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import pl.brudnopis.app.data.AttachmentDao
import pl.brudnopis.app.data.CalendarEventDao
import pl.brudnopis.app.data.CalendarEvent
import pl.brudnopis.app.data.BrudnopisDatabase
import pl.brudnopis.app.data.Folder
import pl.brudnopis.app.data.FolderDao
import pl.brudnopis.app.data.Note
import pl.brudnopis.app.data.NoteAttachment
import pl.brudnopis.app.data.NoteDao
import pl.brudnopis.app.StandaloneChecklistSection
import pl.brudnopis.app.InlineChecklistEditor

private val Context.settingsDataStore by preferencesDataStore(name = "brudnopis_settings")
private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
private val FAVORITE_IDS_KEY = stringSetPreferencesKey("favorite_note_ids")
private val CALENDAR_ENABLED_KEY = booleanPreferencesKey("calendar_enabled")

private data class ScreenTransitionTarget(val key: String, val direction: Int)

private val BgTop = Color(0xFF0E1730)
private val BgMid = Color(0xFF152040)
private val BgBottom = Color(0xFF0A1020)
// Półprzezroczyste powierzchnie pozwalają zachować widoczność nocnego krajobrazu.
private val Card = Color(0x331C2744)
private val CardElevated = Color(0x44243152)
private val Lilac = Color(0xFFB8A4FF)
private val Gold = Color(0xFFFFC15A)
private val Mist = Color(0xFF9AA6C4)
private val White = Color(0xFFF5F3FF)
private val FolderColors = listOf(
    Color(0xFFFF647C), Color(0xFF54C7C0), Color(0xFFB18AF5),
    Color(0xFFFFB45E), Color(0xFF6CA9F7), Color(0xFFFF86B7)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = BrudnopisDatabase.get(applicationContext)
        setContent {
            var splashVisible by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1800)
                splashVisible = false
            }
            if (splashVisible) {
                MoonNoteSplashScreen()
            } else {
                val vm: NotesViewModel = viewModel(
                    factory = NotesViewModel.Factory(
                        db.noteDao(), db.folderDao(), db.attachmentDao(), db.calendarEventDao(), applicationContext
                    )
                )
                BrudnopisApp(vm)
            }
        }
    }
}


@Composable
private fun MoonNoteSplashScreen() {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.start),
            contentDescription = "Ekran startowy MoonNote",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xDD050812), Color(0xF2050812))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = Lilac,
                trackColor = Color(0x557F83A8)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "Trwa ładowanie notatek",
                color = White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "Wersja ${BuildConfig.VERSION_NAME}",
                color = Mist,
                fontSize = 12.sp
            )
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val dao: NoteDao,
    private val folderDao: FolderDao,
    private val attachmentDao: AttachmentDao,
    private val calendarEventDao: CalendarEventDao,
    private val appContext: Context
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedFolder = MutableStateFlow<Long?>(null)
    val searchText = query.asStateFlow()
    val selectedFolderId = selectedFolder.asStateFlow()
    val folders = folderDao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val calendarEvents = calendarEventDao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allNotes = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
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

    fun calendarDao(): CalendarEventDao = calendarEventDao
    fun search(value: String) { query.value = value }
    fun selectFolder(id: Long?) { selectedFolder.value = id }
    fun addFolder(name: String) {
        viewModelScope.launch { if (name.isNotBlank()) folderDao.insert(Folder(name = name.trim())) }
    }
    fun deleteFolder(folder: Folder) { viewModelScope.launch { folderDao.delete(folder) } }
    suspend fun save(id: Long?, title: String, content: String, tags: String, folderId: Long?, pendingAttachments: List<Uri> = emptyList()): Long {
        val cleanTitle = title.trim().ifBlank { "Bez tytułu" }
        val noteId = if (id == null) dao.insert(Note(title = cleanTitle, content = content, tags = tags, folderId = folderId))
            else { dao.update(Note(id = id, title = cleanTitle, content = content, tags = tags, folderId = folderId)); id }
        pendingAttachments.forEach { persistAttachment(noteId, it) }
        return noteId
    }
    fun delete(note: Note) { viewModelScope.launch { dao.delete(note) } }
    fun deleteMany(ids: Set<Long>) { viewModelScope.launch { ids.forEach { id -> dao.findById(id)?.let { dao.delete(it) } } } }
    fun attachments(noteId: Long): Flow<List<NoteAttachment>> = attachmentDao.observeForNote(noteId)
    fun addAttachment(noteId: Long, uri: Uri) {
        viewModelScope.launch { persistAttachment(noteId, uri) }
    }
    private suspend fun persistAttachment(noteId: Long, uri: Uri) {
            runCatching {
                val resolver = appContext.contentResolver
                val displayName = resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { c -> if (c.moveToFirst()) c.getString(0) else null } ?: "Załącznik"
                val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                val extension = displayName.substringAfterLast('.', "")
                val storedName = UUID.randomUUID().toString() + if (extension.isNotBlank()) ".$extension" else ""
                val directory = File(appContext.filesDir, "attachments").apply { mkdirs() }
                val destination = File(directory, storedName)
                resolver.openInputStream(uri)?.use { input ->
                    destination.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Nie można odczytać pliku")
                attachmentDao.insert(
                    NoteAttachment(
                        noteId = noteId, fileName = storedName, displayName = displayName,
                        mimeType = mimeType, sizeBytes = destination.length()
                    )
                )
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
        private val calendarEventDao: CalendarEventDao,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NotesViewModel(dao, folderDao, attachmentDao, calendarEventDao, appContext) as T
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
    var slideDirection by remember { mutableStateOf(1) }
    var selectedTab by remember { mutableStateOf("notatki") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedNoteIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    val favoriteIds by remember(context) {
        context.settingsDataStore.data.map { it[FAVORITE_IDS_KEY] ?: emptySet() }
    }.collectAsState(initial = emptySet())
    val currentFolder by vm.selectedFolderId.collectAsState()
    val showCalendar by remember(context) { context.settingsDataStore.data.map { it[CALENDAR_ENABLED_KEY] ?: true } }.collectAsState(initial = true)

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
        colorScheme = if (dark) darkColorScheme(
            primary = Lilac, onPrimary = Color(0xFF16122A),
            primaryContainer = Color(0xFF2A2A4E), onPrimaryContainer = White,
            secondary = Color(0xFF8EC8E8), surface = Card, surfaceVariant = CardElevated,
            onSurface = White, onSurfaceVariant = Mist, background = BgTop
        ) else lightColorScheme(
            primary = Color(0xFF5A5494), onPrimary = Color.White,
            primaryContainer = Color(0xFFE8E5FA), onPrimaryContainer = Color(0xFF2A2748),
            secondary = Color(0xFF6A89A8), surface = Color(0xFFFCFBFF),
            surfaceVariant = Color(0xFFE9E9F3), onSurface = Color(0xFF24243A),
            onSurfaceVariant = Color(0xFF6D7088), background = Color(0xFFF2F2F9)
        )
    ) {
        val nightLandscape = remember(context) {
            runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.brudnopis_nocne_jezioro)
                    ?.asImageBitmap()
            }.getOrNull()
        }
        Box(Modifier.fillMaxSize()) {
            if (nightLandscape != null) {
                Image(
                    bitmap = nightLandscape,
                    contentDescription = "Nocny krajobraz z księżycem, lasem, jeziorem i pomostem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x99060D1C),
                                Color(0x66081222),
                                Color(0xAA050B18)
                            )
                        )
                    )
                )
                Box(
                    Modifier.fillMaxSize().background(Color(0x33081328))
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(
                        if (dark) Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom))
                        else Brush.verticalGradient(listOf(Color(0xFFF2F2F9), Color(0xFFE8EAF4)))
                    )
                )
            }
            val screenTransitionKey = when {
                showSettings -> "settings"
                selectedTab == "kalendarz" && showCalendar -> "calendar"
                selected != null || creating -> "editor"
                showSearch -> "search"
                showFolders -> "folders"
                else -> "home-$selectedTab-folder-${currentFolder ?: "all"}"
            }
            // Jeden centralny BackHandler: ekrany wewnątrz AnimatedContent są chwilowo
            // kompozytowane równolegle, więc lokalne handlery mogły konkurować podczas slajdu.
            BackHandler(
                enabled = showSettings || selected != null || creating || showSearch || showFolders
            ) {
                slideDirection = -1
                when {
                    showSettings -> showSettings = false
                    selected != null || creating -> { selected = null; creating = false }
                    showSearch -> { showSearch = false; vm.search("") }
                    showFolders -> showFolders = false
                }
            }

            AnimatedContent(
                targetState = ScreenTransitionTarget(screenTransitionKey, slideDirection),
                contentKey = { it.key },
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopStart,
                transitionSpec = {
                    // Kierunek jest przypisany do celu przejścia, a nie odczytywany
                    // z niezależnego stanu, który mógł się zmienić przed animacją.
                    val direction = targetState.direction
                    (slideInHorizontally(animationSpec = tween(150)) { fullWidth ->
                        if (direction > 0) -fullWidth else fullWidth
                    } togetherWith
                        slideOutHorizontally(animationSpec = tween(150)) { fullWidth ->
                            if (direction > 0) fullWidth else -fullWidth
                        })
                },
                label = "MoonNote unified screen slide"
            ) { screenTarget ->
            when (screenTarget.key) {
                "settings" -> SettingsScreen(
                    dark = dark,
                    showCalendar = showCalendar,
                    onCalendarChange = { enabled ->
                        scope.launch { context.settingsDataStore.edit { it[CALENDAR_ENABLED_KEY] = enabled } }
                        if (!enabled && selectedTab == "kalendarz") selectedTab = "notatki"
                    },
                    onDarkChange = { enabled ->
                        scope.launch { context.settingsDataStore.edit { it[DARK_MODE_KEY] = enabled } }
                    },
                    onBack = { slideDirection = -1; showSettings = false }
                )
                "calendar" -> CalendarScreen(
                    dao = vm.calendarDao(),
                    events = vm.calendarEvents.collectAsState().value,
                    notes = vm.allNotes.collectAsState().value,
                    onTabChange = { tab ->
                        slideDirection = 1
                        if (tab == "ustawienia") showSettings = true else selectedTab = tab
                    }
                )
                "editor" -> {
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
                        onBack = { slideDirection = -1; selected = null; creating = false },
                        onSave = { noteId, title, content, tags, folderId, pendingAttachments ->
                            vm.save(noteId, title, content, tags, folderId, pendingAttachments)
                        },
                        onAutoSaved = { savedNote -> selected = savedNote },
                        onDelete = {
                            if (note != null) vm.delete(note)
                            slideDirection = -1
                            selected = null; creating = false
                        }
                    )
                }
                "search" -> {
                    SearchScreen(
                        vm = vm,
                        favoriteIds = favoriteIds,
                        onBack = { slideDirection = -1; showSearch = false; vm.search("") },
                        onOpen = { slideDirection = 1; selected = it; showSearch = false },
                        onOpenFolder = { id ->
                            slideDirection = 1
                            vm.selectFolder(id)
                            showSearch = false
                            vm.search("")
                        },
                        onToggleFavorite = ::toggleFavorite
                    )
                }
                "folders" -> {
                    FoldersScreen(
                        vm = vm,
                        onBack = { slideDirection = -1; showFolders = false },
                        onOpenFolder = { id ->
                            slideDirection = if (id == null) -1 else 1
                            vm.selectFolder(id)
                            showFolders = false
                            selectedTab = "notatki"
                        }
                    )
                }
                else -> HomeScreen(
                    vm = vm,
                    onNew = { slideDirection = 1; selected = null; creating = true },
                    onOpen = { slideDirection = 1; selected = it },
                    onSettings = { slideDirection = 1; showSettings = true },
                    onSearch = { slideDirection = 1; showSearch = true },
                    onAllFolders = { slideDirection = 1; showFolders = true },
                    onFolderChange = { id ->
                        slideDirection = if (id == null) -1 else 1
                        vm.selectFolder(id)
                    },
                    selectedTab = selectedTab,
                    showCalendar = showCalendar,
                    onTabChange = { tab ->
                        slideDirection = 1
                        if (tab == "ustawienia") showSettings = true else selectedTab = tab
                    },
                    favoriteIds = favoriteIds,
                    onToggleFavorite = ::toggleFavorite,
                    selectionMode = selectionMode,
                    selectedNoteIds = selectedNoteIds,
                    onToggleSelectionMode = { selectionMode = !selectionMode; selectedNoteIds = emptySet() },
                    onToggleNoteSelection = { id -> selectedNoteIds = if (id in selectedNoteIds) selectedNoteIds - id else selectedNoteIds + id },
                    onDeleteSelected = { vm.deleteMany(selectedNoteIds); selectedNoteIds = emptySet(); selectionMode = false }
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
    onFolderChange: (Long?) -> Unit,
    selectedTab: String,
    showCalendar: Boolean,
    onTabChange: (String) -> Unit,
    favoriteIds: Set<String>,
    onToggleFavorite: (Long) -> Unit,
    selectionMode: Boolean,
    selectedNoteIds: Set<Long>,
    onToggleSelectionMode: () -> Unit,
    onToggleNoteSelection: (Long) -> Unit,
    onDeleteSelected: () -> Unit
) {
    val notes by vm.notes.collectAsState()
    val allNotes by vm.allNotes.collectAsState()
    val folders by vm.folders.collectAsState()
    val selectedFolder by vm.selectedFolderId.collectAsState()
    val showingFavorites = selectedTab == "ulubione"
    val visibleNotes = if (showingFavorites) notes.filter { favoriteIds.contains(it.id.toString()) } else notes
    val counts = remember(allNotes) { allNotes.groupingBy { it.folderId }.eachCount() }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("MoonNote", color = White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                    Text("Twoje myśli, Twoje miejsce.", color = Mist, fontSize = 12.sp)
                }
                if (selectionMode) {
                    TextButton(onClick = onToggleSelectionMode) { Text("Anuluj", color = White) }
                } else {
                    TextButton(onClick = onToggleSelectionMode) { Text("Zaznacz", color = White) }
                }
                IconButton(onClick = onSearch) {
                    Icon(Icons.Default.Search, contentDescription = "Szukaj", tint = White)
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Ustawienia", tint = White)
                }
            }
        },
        bottomBar = {
            if (selectionMode) {
                Surface(color = Color(0x2210182D)) {
                    Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Zaznaczono: ${selectedNoteIds.size}", color = White, modifier = Modifier.weight(1f))
                        TextButton(onClick = onDeleteSelected, enabled = selectedNoteIds.isNotEmpty()) { Text("Usuń zaznaczone", color = Color(0xFFFF8A8A)) }
                    }
                }
            } else NavigationBar(
                containerColor = Color(0x2210182D),
                tonalElevation = 0.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Lilac, selectedTextColor = Lilac,
                    unselectedIconColor = Mist, unselectedTextColor = Mist,
                    indicatorColor = Color(0x332B2450)
                )
                NavigationBarItem(
                    selected = selectedTab == "notatki",
                    onClick = { onTabChange("notatki") },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Notatki") }, colors = colors
                )
                NavigationBarItem(
                    selected = selectedTab == "ulubione",
                    onClick = { onTabChange("ulubione") },
                    icon = { Icon(Icons.Default.Star, null) },
                    label = { Text("Ulubione") }, colors = colors
                )
                if (showCalendar) NavigationBarItem(
                    selected = selectedTab == "kalendarz",
                    onClick = { onTabChange("kalendarz") },
                    icon = { Icon(Icons.Default.CalendarMonth, null) },
                    label = { Text("Kalendarz") }, colors = colors
                )
                NavigationBarItem(
                    selected = selectedTab == "ustawienia",
                    onClick = { onTabChange("ustawienia"); onSettings() },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Ustawienia") }, colors = colors
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNew,
                containerColor = Lilac,
                contentColor = Color(0xFF16122A),
                shape = CircleShape
            ) { Icon(Icons.Default.Add, contentDescription = "Nowa notatka") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!showingFavorites) {
                item { HeroBanner(onNew = onNew) }
                item { StandaloneChecklistSection() }
                item {
                    SectionRow("Twoje foldery", "Wszystkie", onAllFolders)
                    Spacer(Modifier.height(2.dp))
                    if (folders.isEmpty()) {
                        EmptyHomeCard(
                            title = "Stwórz miejsce na swoje myśli",
                            subtitle = "Utwórz pierwszy folder i uporządkuj notatki.",
                            action = "Utwórz folder",
                            onClick = onAllFolders
                        )
                    } else {
                        folders.take(4).chunked(2).forEachIndexed { row, pair ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEachIndexed { col, folder ->
                                    FolderChip(
                                        name = folder.name,
                                        count = counts[folder.id] ?: 0,
                                        accent = FolderColors[(row * 2 + col) % FolderColors.size],
                                        selected = selectedFolder == folder.id,
                                        onClick = {
                                            onFolderChange(if (selectedFolder == folder.id) null else folder.id)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
                item {
                    SectionRow(
                        if (selectedFolder == null) "Ostatnie notatki" else "Notatki w folderze",
                        if (selectedFolder != null) "Wszystkie" else null
                    ) { onFolderChange(null) }
                }
            } else {
                item {
                    Text("Ulubione", color = White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    Text("Notatki, do których chcesz wracać.", color = Mist, fontSize = 14.sp)
                }
            }

            if (visibleNotes.isEmpty()) {
                item {
                    EmptyHomeCard(
                        title = if (showingFavorites) "Tu będzie Twoja kolekcja" else "Zacznij od jednej myśli",
                        subtitle = if (showingFavorites) "Oznacz gwiazdką notatki, które są dla Ciebie ważne."
                                   else "Nie musisz mieć gotowego planu. Po prostu zapisz to, co masz na myśli.",
                        action = if (showingFavorites) null else "Zapisz pierwszą myśl",
                        onClick = if (showingFavorites) ({}) else onNew
                    )
                }
            } else {
                items(visibleNotes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        isFavorite = favoriteIds.contains(note.id.toString()),
                        onClick = { if (selectionMode) onToggleNoteSelection(note.id) else onOpen(note) },
                        onToggleFavorite = { onToggleFavorite(note.id) },
                        selected = note.id in selectedNoteIds,
                        selectionMode = selectionMode,
                        onLongPress = { if (!selectionMode) { onToggleSelectionMode(); onToggleNoteSelection(note.id) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(onNew: () -> Unit) {
    Surface(
        color = Color(0xD91B2944),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth().border(
            1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(24.dp)
        )
    ) {
        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Zapisz to, co masz na myśli.", color = White, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold)
                    Text("Myśli nie muszą czekać do rana.", color = Color(0xFFD0D5E7), fontSize = 13.sp)
                }
                Box(
                    Modifier.size(82.dp).clip(RoundedCornerShape(22.dp))
                        .background(Color(0x332D3D5C)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐺", fontSize = 48.sp)
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                    .background(Lilac).clickable(onClick = onNew)
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Add, null, tint = Color(0xFF17142A), modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
                Text("Zapisz nową myśl", color = Color(0xFF17142A), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun EmptyHomeCard(
    title: String,
    subtitle: String,
    action: String?,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xC91B2944),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().border(
            1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp)
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Mist, fontSize = 13.sp, lineHeight = 19.sp)
            if (action != null) {
                Text(action, color = Lilac, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    modifier = Modifier.clickable(onClick = onClick).padding(top = 3.dp))
            }
        }
    }
}

@Composable
private fun SectionRow(title: String, action: String?, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
        if (!action.isNullOrBlank() && onAction != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onAction)) {
                Text(action, color = Lilac, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Lilac, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun FolderChip(
    name: String, count: Int, accent: Color, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(19.dp)
    Surface(
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = tileShape,
        modifier = modifier
            .clip(tileShape)
            .background(if (selected) Color(0x332B3856) else Color(0x2210182D))
            .clickable(onClick = onClick)
            .then(if (selected) Modifier.border(1.dp, accent.copy(alpha = 0.8f), tileShape) else Modifier)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.19f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Folder, null, tint = accent, modifier = Modifier.size(23.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(count.toString(), color = Mist, fontSize = 12.sp)
            }
            Text(name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun NoteCard(note: Note, isFavorite: Boolean, onClick: () -> Unit, onToggleFavorite: () -> Unit, selected: Boolean = false, selectionMode: Boolean = false, onLongPress: () -> Unit = {}) {
    val tileShape = RoundedCornerShape(18.dp)
    Surface(
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = tileShape,
        modifier = Modifier.fillMaxWidth()
            .clip(tileShape)
            .background(Color(0x2210182D))
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (selectionMode) {
                Icon(if (selected) Icons.Default.CheckCircle else Icons.Default.CheckCircle, null, tint = if (selected) Lilac else Mist.copy(alpha = 0.45f), modifier = Modifier.padding(end = 10.dp))
            }
            Surface(
                color = if (isFavorite) Gold.copy(alpha = 0.18f) else Color(0x333F8BFF),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isFavorite) Icons.Default.Star else Icons.Default.CheckCircle,
                        null,
                        tint = if (isFavorite) Gold else Color(0xFF9BC8FF),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(note.title.ifBlank { "Bez tytułu" }, color = White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (note.content.isNotBlank()) {
                    Text(note.content.substringBefore("\n\n--MOONNOTE-CHECKLIST--\n").trim(), color = Mist, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(formatRelative(note.updatedAt), color = Mist.copy(alpha = 0.8f), fontSize = 11.sp)
            }
            if (!selectionMode) IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Ulubione",
                    tint = if (isFavorite) Gold else Mist,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun HintCard(text: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        color = Card,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Lilac)
            Spacer(Modifier.width(10.dp))
            Text(text, color = White, fontSize = 14.sp)
        }
    }
}

@Composable
fun FoldersScreen(vm: NotesViewModel, onBack: () -> Unit, onOpenFolder: (Long?) -> Unit) {
    val folders by vm.folders.collectAsState()
    val notes by vm.allNotes.collectAsState()
    val counts = remember(notes) { notes.groupingBy { it.folderId }.eachCount() }
    var showAdd by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var folderToDelete by remember { mutableStateOf<Folder?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopBar("Foldery", onBack) {
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Nowy folder", tint = White)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                FolderRow("Wszystkie", polishCount(notes.size), Lilac, onClick = { onOpenFolder(null) })
            }
            items(folders, key = { it.id }) { folder ->
                FolderRow(
                    folder.name,
                    polishCount(counts[folder.id] ?: 0),
                    FolderColors[(folder.id % FolderColors.size).toInt()],
                    onClick = { onOpenFolder(folder.id) },
                    onLong = { folderToDelete = folder }
                )
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nowy folder") },
            text = {
                OutlinedTextField(
                    value = folderName, onValueChange = { folderName = it },
                    placeholder = { Text("Nazwa") }, singleLine = true, shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.addFolder(folderName); folderName = ""; showAdd = false }) { Text("Utwórz") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Anuluj") } }
        )
    }
    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text("Usunąć folder?") },
            text = { Text("Notatki z „${folder.name}” zostaną bez folderu.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteFolder(folder); folderToDelete = null }) { Text("Usuń") }
            },
            dismissButton = { TextButton(onClick = { folderToDelete = null }) { Text("Anuluj") } }
        )
    }
}

@Composable
private fun FolderRow(name: String, subtitle: String, accent: Color, onClick: () -> Unit, onLong: (() -> Unit)? = null) {
    Surface(
        color = Card, shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = accent.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Folder, null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(subtitle, color = Mist, fontSize = 13.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Mist)
        }
    }
}

@Composable
fun SearchScreen(
    vm: NotesViewModel, favoriteIds: Set<String>,
    onBack: () -> Unit, onOpen: (Note) -> Unit, onOpenFolder: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    val query by vm.searchText.collectAsState()
    val notes by vm.notes.collectAsState()
    val folders by vm.folders.collectAsState()
    var filter by remember { mutableStateOf("wszystkie") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Column(Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz", tint = White)
                    }
                    Surface(color = Card, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, null, tint = Mist, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            BasicTextField(
                                value = query, onValueChange = vm::search, singleLine = true,
                                textStyle = TextStyle(color = White, fontSize = 16.sp),
                                cursorBrush = SolidColor(Lilac), modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (query.isEmpty()) Text("Szukaj…", color = Mist)
                                    inner()
                                }
                            )
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { vm.search("") }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, null, tint = Mist, modifier = Modifier.size(14.dp))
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
                            color = if (selected) Lilac else Card, shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.clickable { filter = id }
                        ) {
                            Text(
                                label, Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                color = if (selected) Color(0xFF16122A) else White, fontWeight = FontWeight.Medium, fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filter == "foldery") {
                items(folders.filter { query.isBlank() || it.name.contains(query, true) }) { folder ->
                    FolderRow(folder.name, "Folder", FolderColors[(folder.id % FolderColors.size).toInt()], onClick = {
                        onOpenFolder(folder.id)
                    })
                }
            } else {
                items(notes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        isFavorite = favoriteIds.contains(note.id.toString()),
                        onClick = { onOpen(note) },
                        onToggleFavorite = { onToggleFavorite(note.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun EditorScreen(
    note: Note?, folders: List<Folder>, initialFolderId: Long?, attachments: List<NoteAttachment>,
    isFavorite: Boolean, onToggleFavorite: () -> Unit,
    onAddAttachment: (Uri) -> Unit, onDeleteAttachment: (NoteAttachment) -> Unit,
    onBack: () -> Unit,
    onSave: suspend (Long?, String, String, String, Long?, List<Uri>) -> Long,
    onAutoSaved: (Note) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val checklistMarker = "\n\n--MOONNOTE-CHECKLIST--\n"
    var savedNoteId by remember(note?.id) { mutableStateOf(note?.id) }
    var pendingAttachments by remember(note?.id) { mutableStateOf<List<Uri>>(emptyList()) }
    val editorScope = rememberCoroutineScope()
    val saveMutex = remember(note?.id) { Mutex() }
    var cameraFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file = cameraFile
        if (success && file != null) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            if (savedNoteId == null) pendingAttachments = pendingAttachments + uri else onAddAttachment(uri)
        } else file?.delete()
        cameraFile = null
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri -> if (savedNoteId == null) pendingAttachments = pendingAttachments + uri else onAddAttachment(uri) }
    }
    var title by remember(note?.id) { mutableStateOf(note?.title ?: "") }
    var content by remember(note?.id) { mutableStateOf(note?.content ?: "") }
    var editorValue by remember(note?.id) { mutableStateOf(TextFieldValue((note?.content ?: "").substringBefore(checklistMarker))) }
    var saveStatus by remember(note?.id) { mutableStateOf("Zmiany zapisują się automatycznie") }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (result.resultCode == android.app.Activity.RESULT_OK && !spoken.isNullOrBlank()) {
            content = listOf(content.trimEnd(), spoken).filter { it.isNotBlank() }.joinToString("\n")
        }
    }
    var tags by remember(note?.id) { mutableStateOf(note?.tags ?: "") }
    var folderId by remember(note?.id) { mutableStateOf(note?.folderId ?: initialFolderId) }
    fun snapshot(attachmentsToSave: List<Uri> = pendingAttachments): String =
        listOf(title, content, tags, folderId?.toString().orEmpty(), attachmentsToSave.joinToString("|") { it.toString() }).joinToString("\u001F")
    var lastSavedSnapshot by remember(note?.id) {
        mutableStateOf(listOf(note?.title ?: "", note?.content ?: "", note?.tags ?: "", (note?.folderId ?: initialFolderId)?.toString().orEmpty(), "").joinToString("\u001F"))
    }
    suspend fun persistDraft(force: Boolean = false): Boolean = saveMutex.withLock {
        val currentSnapshot = snapshot()
        if (!force && currentSnapshot == lastSavedSnapshot) return@withLock true
        if (!force && title.isBlank() && content.isBlank() && tags.isBlank() && pendingAttachments.isEmpty()) return@withLock true
        saveStatus = "Zapisywanie…"
        runCatching {
            val id = onSave(savedNoteId, title, content, tags, folderId, pendingAttachments)
            savedNoteId = id
            pendingAttachments = emptyList()
            lastSavedSnapshot = snapshot(emptyList())
            onAutoSaved(Note(id = id, title = title.trim().ifBlank { "Bez tytułu" }, content = content, tags = tags, folderId = folderId))
            saveStatus = "Zapisano"
        }.onFailure { saveStatus = "Nie udało się zapisać" }.isSuccess
    }
    LaunchedEffect(title, content, tags, folderId, pendingAttachments) {
        if (snapshot() != lastSavedSnapshot && (title.isNotBlank() || content.isNotBlank() || tags.isNotBlank() || pendingAttachments.isNotEmpty())) {
            delay(850)
            persistDraft()
        }
    }
    fun wrapSelection(prefix: String, suffix: String = prefix) {
        val text = editorValue.text
        val start = editorValue.selection.min.coerceIn(0, text.length)
        val end = editorValue.selection.max.coerceIn(start, text.length)
        val selectedText = text.substring(start, end)
        val insertion = prefix + selectedText + suffix
        val updated = text.substring(0, start) + insertion + text.substring(end)
        val cursor = if (selectedText.isEmpty()) start + prefix.length else start + insertion.length
        editorValue = TextFieldValue(updated, selection = TextRange(cursor))
        content = updated + if (content.contains(checklistMarker)) checklistMarker + content.substringAfter(checklistMarker) else ""
    }
    fun prefixCurrentLine(prefix: String) {
        val text = editorValue.text
        val cursor = editorValue.selection.start.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', (cursor - 1).coerceAtLeast(0)) + 1
        val updated = text.substring(0, lineStart) + prefix + text.substring(lineStart)
        editorValue = TextFieldValue(updated, selection = TextRange(cursor + prefix.length))
        content = updated + if (content.contains(checklistMarker)) checklistMarker + content.substringAfter(checklistMarker) else ""
    }
    var folderMenu by remember { mutableStateOf(false) }
    var showTags by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showDrawing by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz", tint = White)
                }
                Text(
                    if (savedNoteId == null) "Nowa notatka" else "Edycja",
                    color = White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, modifier = Modifier.weight(1f)
                )
                if (note != null) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder, null, tint = if (isFavorite) Gold else Mist)
                    }
                    IconButton(onClick = { showDeleteConfirmation = true }) {
                        Icon(Icons.Default.Delete, "Usuń", tint = Mist)
                    }
                }
                Surface(
                    color = Lilac, shape = CircleShape,
                    modifier = Modifier.padding(end = 10.dp).size(40.dp).clip(CircleShape)
                        .clickable {
                            editorScope.launch {
                                if (persistDraft(force = true)) onBack()
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, "Zapisz i zamknij", tint = Color(0xFF16122A))
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = Color(0xFF0E162C)) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = {
                        runCatching {
                            val dir = File(context.filesDir, "attachments").apply { mkdirs() }
                            val photo = File(dir, "camera_${UUID.randomUUID()}.jpg")
                            cameraFile = photo
                            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photo))
                        }
                    }) { Icon(Icons.Default.CameraAlt, "Zrób zdjęcie", tint = White) }
                    IconButton(onClick = { picker.launch(arrayOf("image/*", "application/pdf", "*/*")) }) {
                        Icon(Icons.Default.Image, "Wybierz zdjęcie lub plik", tint = White)
                    }
                    IconButton(onClick = { picker.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.AttachFile, "Dodaj plik", tint = White)
                    }
                    IconButton(onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pl-PL")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Mów — MoonNote zamieni mowę na tekst")
                            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                        }
                        runCatching { speechLauncher.launch(intent) }
                    }) {
                        Icon(Icons.Default.Mic, "Dyktuj tekst", tint = Lilac)
                    }
                    IconButton(onClick = { showTags = !showTags }) {
                        Icon(Icons.Default.Tag, null, tint = White)
                    }
                    IconButton(onClick = { showDrawing = true }) {
                        Icon(Icons.Default.Edit, "Rysuj szkic", tint = Lilac)
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Surface(color = Card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Edit, null, tint = Lilac, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = title, onValueChange = { title = capitalizeFirstLetter(it) }, singleLine = true,
                        textStyle = TextStyle(color = White, fontSize = 17.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(Lilac), modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (title.isEmpty()) Text("Tytuł notatki…", color = Mist)
                            inner()
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Surface(color = Card, shape = RoundedCornerShape(14.dp), modifier = Modifier.clickable { folderMenu = true }) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            val fname = folders.find { it.id == folderId }?.name ?: "Ogólne"
                            val accent = folderId?.let { FolderColors[(it % FolderColors.size).toInt()] } ?: FolderColors[0]
                            Icon(Icons.Default.Folder, null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(fname, color = White, fontSize = 13.sp)
                        }
                    }
                    DropdownMenu(expanded = folderMenu, onDismissRequest = { folderMenu = false }) {
                        DropdownMenuItem(text = { Text("Bez folderu") }, onClick = { folderId = null; folderMenu = false })
                        folders.forEach { f ->
                            DropdownMenuItem(text = { Text(f.name) }, onClick = { folderId = f.id; folderMenu = false })
                        }
                    }
                }
                Surface(
                    color = Card, shape = CircleShape,
                    modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onToggleFavorite)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder, null, tint = if (isFavorite) Gold else Mist, modifier = Modifier.size(18.dp))
                    }
                }
                Surface(
                    color = Card, shape = CircleShape,
                    modifier = Modifier.size(40.dp).clip(CircleShape).clickable { showTags = !showTags }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tag, null, tint = Mist, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (showTags) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = tags, onValueChange = { tags = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Tagi (przecinek)") }, singleLine = true, shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Card, focusedContainerColor = Card,
                        unfocusedBorderColor = Color.Transparent, focusedBorderColor = Lilac,
                        focusedTextColor = White, unfocusedTextColor = White
                    )
                )
            }
            Spacer(Modifier.height(12.dp))
            Surface(color = Card, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp)) {
                BasicTextField(
                    value = editorValue,
                    onValueChange = { value ->
                        editorValue = value
                        val checklistPart = if (content.contains(checklistMarker)) checklistMarker + content.substringAfter(checklistMarker) else ""
                        content = value.text + checklistPart
                    },
                    textStyle = TextStyle(color = White, fontSize = 16.sp, lineHeight = 24.sp),
                    cursorBrush = SolidColor(Lilac), modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    decorationBox = { inner ->
                        if (editorValue.text.isEmpty()) Text("Twoja notatka…", color = Mist)
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(8.dp))
            Surface(color = CardElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { wrapSelection("**") }) { Text("B", color = White, fontWeight = FontWeight.Black) }
                    TextButton(onClick = { wrapSelection("_") }) { Text("I", color = White, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic) }
                    TextButton(onClick = { wrapSelection("<u>", "</u>") }) { Text("U", color = White, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline) }
                    TextButton(onClick = { prefixCurrentLine("# ") }) { Text("H1", color = Lilac, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { prefixCurrentLine("## ") }) { Text("H2", color = Lilac, fontWeight = FontWeight.Bold) }
                    TextButton(onClick = { prefixCurrentLine("• ") }) { Text("• Lista", color = White) }
                    TextButton(onClick = { prefixCurrentLine("1. ") }) { Text("1. Lista", color = White) }
                }
            }
            Text(saveStatus, color = Mist, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
            Spacer(Modifier.height(16.dp))
            InlineChecklistEditor(content = content, onContentChange = { content = it })
            Spacer(Modifier.height(18.dp))
            Text("Załączniki (${attachments.size + pendingAttachments.size})", color = White, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            if (attachments.isNotEmpty() || pendingAttachments.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    attachments.forEach { a -> AttachmentChip(a, context, onDeleteAttachment) }
                    pendingAttachments.forEachIndexed { index, uri ->
                        val pendingImage = remember(uri) {
                            if (context.contentResolver.getType(uri)?.startsWith("image/") == true) runCatching {
                                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
                            }.getOrNull() else null
                        }
                        Surface(color = CardElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.width(108.dp)) {
                            Box {
                                Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(Modifier.fillMaxWidth().height(82.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A3658)), contentAlignment = Alignment.Center) {
                                        if (pendingImage != null) Image(bitmap = pendingImage, contentDescription = "Podgląd zdjęcia", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        else Icon(Icons.Default.AttachFile, null, tint = Lilac, modifier = Modifier.size(28.dp))
                                    }
                                    Text(if (pendingImage != null) "Zdjęcie" else "Załącznik", color = Mist, fontSize = 10.sp, maxLines = 1)
                                }
                                IconButton(onClick = { pendingAttachments = pendingAttachments.filterIndexed { i, _ -> i != index } }, modifier = Modifier.align(Alignment.TopEnd).size(26.dp)) {
                                    Icon(Icons.Default.Close, null, tint = White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Surface(
                color = Color.Transparent, shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
                    .border(1.dp, Mist.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable { picker.launch(arrayOf("image/*", "application/pdf", "*/*")) }
            ) {
                Box(Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text("+ Dodaj załącznik", color = Mist)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
    if (showDrawing) {
        DrawNoteDialog(
            onDismiss = { showDrawing = false },
            onSave = { bitmap ->
                runCatching {
                    val directory = File(context.filesDir, "attachments").apply { mkdirs() }
                    val drawingFile = File(directory, "szkic_${UUID.randomUUID()}.png")
                    drawingFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", drawingFile)
                    if (savedNoteId == null) pendingAttachments = pendingAttachments + uri else onAddAttachment(uri)
                    showDrawing = false
                }
            }
        )
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Usunąć notatkę?") },
            text = { Text("Notatka zostanie trwale usunięta. Tej czynności nie można cofnąć.") },
            confirmButton = { TextButton(onClick = { showDeleteConfirmation = false; onDelete() }) { Text("Usuń") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirmation = false }) { Text("Anuluj") } }
        )
    }
}

private data class NoteDrawStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
private fun DrawNoteDialog(onDismiss: () -> Unit, onSave: (Bitmap) -> Unit) {
    var strokes by remember { mutableStateOf<List<NoteDrawStroke>>(emptyList()) }
    var selectedColor by remember { mutableStateOf(Color(0xFFF5F3FF)) }
    var brushWidth by remember { mutableStateOf(7f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val palette = listOf(Color(0xFFF5F3FF), Color(0xFFFFC15A), Color(0xFFB8A4FF), Color(0xFF69D4C7), Color(0xFFFF718D))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Szkic w notatce") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    palette.forEach { color ->
                        Surface(
                            color = color,
                            shape = CircleShape,
                            modifier = Modifier.size(28.dp).border(
                                if (selectedColor == color) 2.dp else 0.dp,
                                if (selectedColor == color) Lilac else Color.Transparent,
                                CircleShape
                            ).clickable { selectedColor = color }
                        ) {}
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) }) { Text("Cofnij") }
                    TextButton(onClick = { strokes = emptyList() }) { Text("Wyczyść") }
                }
                Canvas(
                    modifier = Modifier.fillMaxWidth().height(340.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF10182B))
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(selectedColor, brushWidth) {
                            detectDragGestures(
                                onDragStart = { point ->
                                    strokes = strokes + NoteDrawStroke(listOf(point), selectedColor, brushWidth)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val last = strokes.lastOrNull() ?: return@detectDragGestures
                                    strokes = strokes.dropLast(1) + last.copy(points = last.points + change.position)
                                }
                            )
                        }
                ) {
                    strokes.forEach { stroke ->
                        if (stroke.points.size == 1) {
                            drawCircle(stroke.color, radius = stroke.width / 2f, center = stroke.points.first())
                        } else {
                            val path = Path().apply {
                                moveTo(stroke.points.first().x, stroke.points.first().y)
                                stroke.points.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = stroke.color,
                                style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
                Text("Rysuj palcem. Szkic zostanie dodany do załączników notatki.", color = Mist, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(
                enabled = strokes.isNotEmpty() && canvasSize.width > 0 && canvasSize.height > 0,
                onClick = {
                    val bitmap = Bitmap.createBitmap(canvasSize.width, canvasSize.height, Bitmap.Config.ARGB_8888)
                    val canvas = AndroidCanvas(bitmap)
                    canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
                    strokes.forEach { stroke ->
                        val path = AndroidPath()
                        stroke.points.forEachIndexed { index, point ->
                            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                        }
                        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                            color = stroke.color.toArgb()
                            style = AndroidPaint.Style.STROKE
                            strokeWidth = stroke.width
                            strokeCap = AndroidPaint.Cap.ROUND
                            strokeJoin = AndroidPaint.Join.ROUND
                        }
                        if (stroke.points.size == 1) {
                            paint.style = AndroidPaint.Style.FILL
                            canvas.drawCircle(stroke.points.first().x, stroke.points.first().y, stroke.width / 2f, paint)
                        } else canvas.drawPath(path, paint)
                    }
                    onSave(bitmap)
                }
            ) { Text("Dodaj szkic") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
private fun AttachmentChip(attachment: NoteAttachment, context: Context, onDelete: (NoteAttachment) -> Unit) {
    val isImage = attachment.mimeType.startsWith("image/")
    val isPdf = attachment.mimeType.contains("pdf")
    val thumbnail = remember(attachment.fileName) {
        if (isImage) runCatching {
            BitmapFactory.decodeFile(File(File(context.filesDir, "attachments"), attachment.fileName).absolutePath)?.asImageBitmap()
        }.getOrNull() else null
    }
    Surface(color = CardElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.width(108.dp)) {
        Box {
            Column(
                Modifier.padding(10.dp).clickable {
                    runCatching {
                        val file = File(File(context.filesDir, "attachments"), attachment.fileName)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(uri, attachment.mimeType)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        })
                    }
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.fillMaxWidth().height(82.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A3658)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbnail != null) {
                        Image(bitmap = thumbnail, contentDescription = "Podgląd zdjęcia", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(if (isPdf) Icons.Default.PictureAsPdf else Icons.Default.AttachFile, null, tint = if (isPdf) Color(0xFFFF6B6B) else Lilac, modifier = Modifier.size(28.dp))
                            Text(if (isPdf) "PDF" else "PLIK", color = Mist, fontSize = 10.sp)
                        }
                    }
                }
            }
            IconButton(onClick = { onDelete(attachment) }, modifier = Modifier.align(Alignment.TopEnd).size(26.dp)) {
                Icon(Icons.Default.Close, null, tint = Mist, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun SettingsScreen(dark: Boolean, showCalendar: Boolean, onCalendarChange: (Boolean) -> Unit, onDarkChange: (Boolean) -> Unit, onBack: () -> Unit) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { TopBar("Ustawienia", onBack) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Text("Wygląd", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ThemeCard("Jasny", Icons.Outlined.LightMode, !dark, Modifier.weight(1f)) { onDarkChange(false) }
                ThemeCard("Ciemny", Icons.Outlined.DarkMode, dark, Modifier.weight(1f)) { onDarkChange(true) }
            }
            Spacer(Modifier.height(22.dp))
            Text("Nawigacja", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            Surface(color = Card, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Pokaż kalendarz", color = White, fontWeight = FontWeight.SemiBold)
                        Text("Osobna zakładka w dolnym menu.", color = Mist, fontSize = 12.sp)
                    }
                    Switch(checked = showCalendar, onCheckedChange = onCalendarChange)
                }
            }
            Spacer(Modifier.height(18.dp))
            SettingsRow(Icons.Default.Cloud, "Synchronizacja danych", "Dane przechowywane lokalnie na Twoim urządzeniu.")
            Spacer(Modifier.height(10.dp))
            SettingsRow(Icons.Default.Info, "Informacje", "MoonNote v${BuildConfig.VERSION_NAME}")
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ThemeCard(title: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        color = if (selected) CardElevated else Card, shape = RoundedCornerShape(18.dp),
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)
            .then(if (selected) Modifier.border(1.5.dp, Lilac, RoundedCornerShape(18.dp)) else Modifier)
    ) {
        Column(Modifier.padding(vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = if (selected) Lilac else Mist, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = White, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String) {
    Surface(color = Card, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0x332B2450), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Lilac, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Mist, fontSize = 12.sp)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Mist)
        }
    }
}

@Composable
private fun TopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Wstecz", tint = White)
        }
        Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, modifier = Modifier.weight(1f))
        actions()
    }
}

private fun formatRelative(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val day = 24 * 60 * 60 * 1000L
    val time = SimpleDateFormat("HH:mm", Locale("pl", "PL")).format(Date(timestamp))
    val sameDay = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return when {
        sameDay.format(Date(timestamp)) == sameDay.format(Date(now)) -> "Dzisiaj, $time"
        now - timestamp < 2 * day -> "Wczoraj, $time"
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


private fun capitalizeFirstLetter(value: String): String {
    val index = value.indexOfFirst { it.isLetter() }
    if (index < 0) return value
    return value.substring(0, index) + value[index].uppercase(Locale("pl", "PL")) + value.substring(index + 1)
}
