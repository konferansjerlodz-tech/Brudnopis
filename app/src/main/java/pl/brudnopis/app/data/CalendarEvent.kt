package pl.brudnopis.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "calendar_events",
    foreignKeys = [ForeignKey(
        entity = Note::class,
        parentColumns = ["id"],
        childColumns = ["noteId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("noteId"), Index("dateTime")]
)
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dateTime: Long,
    val noteId: Long? = null,
    val isDone: Boolean = false,
    val reminderMinutes: Int? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateTime ASC")
    fun observeAll(): Flow<List<CalendarEvent>>

    @Insert
    suspend fun insert(event: CalendarEvent): Long

    @Update
    suspend fun update(event: CalendarEvent)

    @Delete
    suspend fun delete(event: CalendarEvent)
}
