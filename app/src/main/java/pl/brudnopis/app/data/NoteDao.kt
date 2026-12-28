package pl.brudnopis.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE folderId = :folderId ORDER BY updatedAt DESC")
    fun observeFolder(folderId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE folderId IS NULL ORDER BY updatedAt DESC")
    fun observeUnfiled(): Flow<List<Note>>

    @Query("""
        SELECT * FROM notes
        WHERE (title LIKE '%' || :query || '%'
           OR content LIKE '%' || :query || '%'
           OR tags LIKE '%' || :query || '%')
          AND (:folderId IS NULL OR folderId = :folderId)
        ORDER BY updatedAt DESC
    """)
    fun search(query: String, folderId: Long?): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchAll(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') AND folderId = :folderId ORDER BY updatedAt DESC")
    fun searchFolder(query: String, folderId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') AND folderId IS NULL ORDER BY updatedAt DESC")
    fun searchUnfiled(query: String): Flow<List<Note>>

    @Insert
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): Note?

    @Delete
    suspend fun delete(note: Note)
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Folder>>

    @Insert
    suspend fun insert(folder: Folder): Long

    @Delete
    suspend fun delete(folder: Folder)

    @Query("SELECT COUNT(*) FROM notes WHERE folderId = :folderId")
    suspend fun noteCount(folderId: Long): Int
}


@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments WHERE noteId = :noteId ORDER BY createdAt DESC")
    fun observeForNote(noteId: Long): Flow<List<NoteAttachment>>

    @Insert
    suspend fun insert(attachment: NoteAttachment): Long

    @Delete
    suspend fun delete(attachment: NoteAttachment)
}
