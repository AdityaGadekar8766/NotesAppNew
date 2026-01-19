package com.example.notesapp

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.animation.ScaleAnimation
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.notesapp.databinding.ActivityAddEditNoteBinding
import com.example.notesapp.model.Note
import com.example.notesapp.repository.NoteRepository
import com.example.notesapp.viewmodel.NotesViewModel
import com.example.notesapp.viewmodel.NotesViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class AddEditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditNoteBinding
    private lateinit var viewModel: NotesViewModel
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        noteId = intent.getStringExtra("noteId")

        val factory = NotesViewModelFactory(NoteRepository())
        viewModel = ViewModelProvider(this, factory)[NotesViewModel::class.java]

        // ✅ CONFIRM BUTTON IS CLICKED
        binding.fabSave.setOnClickListener {
            saveAndExit()
        }
    }

    private fun saveAndExit() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()

        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Cannot save empty note", Toast.LENGTH_SHORT).show()
            return
        }

        val note = Note(
            id = noteId ?: "",
            title = title,
            content = content
        )

        if (noteId == null) {
            viewModel.saveNote(note){}
        } else {
            viewModel.updateNote(note){}
        }

        // 🔥 ALWAYS GO BACK
        setResult(Activity.RESULT_OK)
        finish()
    }
}
