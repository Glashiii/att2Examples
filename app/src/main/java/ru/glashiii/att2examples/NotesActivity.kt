package ru.glashiii.att2examples

import android.os.Bundle
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class NotesActivity : DemoActivity(R.layout.activity_notes) {
    private val dao by lazy { NotesDatabase.getInstance(this).notesDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<Button>(R.id.add_note).setOnClickListener {
            askForText(R.string.add_note) { text -> dao.insertNote(Note(text)) }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getNotes().collect(::showNotes)
            }
        }
    }

    private fun showNotes(notes: List<NoteWithDetails>) {
        val list = findViewById<LinearLayout>(R.id.note_list)
        list.removeAllViews()
        for ((note, comments, tags) in notes) {
            val row = layoutInflater.inflate(R.layout.item_note, list, false)
            row.findViewById<TextView>(R.id.note_text).text = note.text
            row.findViewById<TextView>(R.id.note_comments).text = getString(
                R.string.note_comments, comments.sortedBy { it.id }.joinToString("\n") { it.text }
            )
            row.findViewById<TextView>(R.id.note_tags).text = getString(
                R.string.note_tags, tags.map { it.name }.sorted().joinToString(", ")
            )
            row.findViewById<Button>(R.id.add_comment).setOnClickListener {
                askForText(R.string.add_comment) { text -> dao.insertComment(Comment(note.id, text)) }
            }
            row.findViewById<Button>(R.id.add_tag).setOnClickListener {
                showTagPicker(note.id)
            }
            list.addView(row)
        }
    }

    private fun showTagPicker(noteId: Long) {
        lifecycleScope.launch {
            val tags = dao.getAvailableTagNames(noteId)
            val dialog = AlertDialog.Builder(this@NotesActivity)
                .setTitle(R.string.add_tag)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.new_tag) { _, _ ->
                    askForText(R.string.new_tag) { name -> dao.addTagToNote(noteId, name) }
                }

            if (tags.isEmpty()) {
                dialog.setMessage(R.string.no_available_tags)
            } else {
                dialog.setItems(tags.toTypedArray()) { _, index ->
                    lifecycleScope.launch { dao.insertNoteTag(NoteTag(noteId, tags[index])) }
                }
            }
            dialog.show()
        }
    }

    private fun askForText(@StringRes title: Int, save: suspend (String) -> Unit) {
        val input = EditText(this).apply { isSingleLine = true }
        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()
        input.requestFocus()
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isEmpty()) {
                input.error = getString(R.string.empty_input)
            } else {
                dialog.dismiss()
                lifecycleScope.launch { save(text) }
            }
        }
    }
}
