package com.example.notesapp.repository

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.notesapp.firebase.FirebaseManager
import com.example.notesapp.model.Note

class NoteRepository {

    private val notesRef =
        FirebaseManager.firestore.collection("notes")

    // ✅ ADD or RESTORE note (used for add + undo)
    fun saveNote(note: Note, onSuccess: () -> Unit = {}) {
        val docId = if (note.id.isEmpty())
            notesRef.document().id
        else
            note.id

        val newNote = note.copy(id = docId)

        notesRef.document(docId)
            .set(newNote)
            .addOnSuccessListener { onSuccess() }
    }

    // ✅ UPDATE note
    fun updateNote(note: Note, onSuccess: () -> Unit) {
        notesRef.document(note.id)
            .set(note)
            .addOnSuccessListener { onSuccess() }
    }

    // ✅ DELETE note
    fun deleteNote(id: LiveData<List<Note>>, onSuccess: () -> Unit = {}) {
        notesRef.document()
            .delete()
            .addOnSuccessListener { onSuccess() }
    }

    fun deleteNotePermanently(id: String, onSuccess: () -> Unit) {
        notesRef.document(id)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                Log.e("NoteRepo", "Delete failed: ${e.message}")
            }
    }


    // ✅ FETCH notes (real-time)
    fun fetchNotes(onResult: (List<Note>) -> Unit) {
        notesRef.addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull {
                    it.toObject(Note::class.java)
                        ?.copy(id = it.id)
                }
                onResult(list)
            }
        }
    }
}
