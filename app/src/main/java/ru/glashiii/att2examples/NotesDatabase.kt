package ru.glashiii.att2examples

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.Junction
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class Note(
    val text: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Entity(
    tableName = "comments",
    foreignKeys = [ForeignKey(
        entity = Note::class,
        parentColumns = ["id"],
        childColumns = ["noteId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("noteId")]
)
data class Comment(
    val noteId: Long,
    val text: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Entity(tableName = "tags")
data class Tag(@PrimaryKey val name: String)

@Entity(
    tableName = "note_tags",
    primaryKeys = ["noteId", "tagName"],
    foreignKeys = [
        ForeignKey(
            entity = Note::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["name"],
            childColumns = ["tagName"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tagName")]
)
data class NoteTag(val noteId: Long, val tagName: String)

data class NoteWithDetails(
    @Embedded val note: Note,
    @Relation(parentColumn = "id", entityColumn = "noteId")
    val comments: List<Comment>,

    @Relation(
        parentColumn = "id",
        entityColumn = "name",
        associateBy = Junction(NoteTag::class, parentColumn = "noteId", entityColumn = "tagName")
    )
    val tags: List<Tag>
)

@Dao
interface NotesDao {
    @Transaction
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getNotes(): Flow<List<NoteWithDetails>>

    @Query("""
        SELECT name FROM tags
        WHERE NOT EXISTS (
            SELECT 1 FROM note_tags WHERE noteId = :noteId AND tagName = tags.name
        )
        ORDER BY name
    """)
    suspend fun getAvailableTagNames(noteId: Long): List<String>

    @Insert
    suspend fun insertNote(note: Note)

    @Insert
    suspend fun insertComment(comment: Comment)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteTag(noteTag: NoteTag)

    @Transaction
    suspend fun addTagToNote(noteId: Long, name: String) {
        insertTag(Tag(name))
        insertNoteTag(NoteTag(noteId, name))
    }
}

@Database(entities = [Note::class, Comment::class, Tag::class, NoteTag::class], version = 1, exportSchema = false)
abstract class NotesDatabase : RoomDatabase() {
    abstract fun notesDao(): NotesDao

    companion object {
        private var instance: NotesDatabase? = null

        @Synchronized
        fun getInstance(context: Context): NotesDatabase {
            return instance ?: Room.databaseBuilder(
                context.applicationContext,
                NotesDatabase::class.java,
                "notes.db"
            ).build().also { instance = it }
        }
    }
}
