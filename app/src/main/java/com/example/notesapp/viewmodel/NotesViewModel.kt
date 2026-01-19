package com.example.notesapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.notesapp.model.Note
import com.example.notesapp.repository.NoteRepository

class NotesViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> = _notes


    private var lastDeletedNote: Note? = null

    fun fetchNotes() {
        repository.fetchNotes {
            _notes.value = it
        }
    }

    fun saveNote(note: Note, onDone: () -> Unit) {
        repository.saveNote(note, onDone)
    }

    fun updateNote(note: Note, onDone: () -> Unit) {
        repository.updateNote(note, onDone)
    }

   /* fun deleteNote(id: String, onDone: () -> Unit) {
        repository.deleteNote(id, onDone)
    }*/

    fun deleteNote(noteId: String) {
        repository.deleteNote(notes)
    }

    fun restoreNote(note: Note) {
        repository.saveNote(note)
    }

    fun undoDelete() {
         lastDeletedNote?.let {
            repository.saveNote(it)
            lastDeletedNote = null // 🔥 IMPORTANT
        }
    }

    fun deleteNotePermanently(noteId: String, onDone: () -> Unit = {}) {
        repository.deleteNotePermanently(noteId) {
            onDone()
            fetchNotes() // refresh list
        }
    }
}
