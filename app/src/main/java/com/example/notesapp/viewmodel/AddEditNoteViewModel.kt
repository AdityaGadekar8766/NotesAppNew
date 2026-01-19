package com.example.notesapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.notesapp.firebase.FirebaseManager
import com.example.notesapp.model.Note

class AddEditNoteViewModel : ViewModel() {

    private val notesRef =
        FirebaseManager.firestore.collection("notes")

    fun saveNote(note: Note, onDone: () -> Unit) {
        notesRef
            .add(note)
            .addOnSuccessListener { onDone() }
    }

    fun updateNote(note: Note, onDone: () -> Unit) {
        notesRef
            .document(note.id)
            .set(note)
            .addOnSuccessListener { onDone() }
    }

    fun deleteNote(noteId: String, onDone: () -> Unit) {
        notesRef
            .document(noteId)
            .delete()
            .addOnSuccessListener { onDone() }
    }
}
