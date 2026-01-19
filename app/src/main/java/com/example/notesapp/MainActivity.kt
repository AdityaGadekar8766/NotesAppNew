package com.example.notesapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.notesapp.adapter.NotesAdapter
import com.example.notesapp.databinding.ActivityMainBinding
import com.example.notesapp.model.Note
import com.example.notesapp.repository.NoteRepository
import com.example.notesapp.viewmodel.NotesViewModel
import com.example.notesapp.viewmodel.NotesViewModelFactory
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: NotesViewModel
    private lateinit var notesAdapter: NotesAdapter
    private var deletedNote: Note? = null

   /* private var lastDeletedNote: Note? = null
    private var lastDeletedPosition: Int = -1*/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Adapter
        notesAdapter = NotesAdapter { note ->
            val intent = Intent(this, AddEditNoteActivity::class.java)
            intent.putExtra("noteId", note.id)
            startActivity(intent)
        }

        binding.rvNotes.apply {
            layoutManager = StaggeredGridLayoutManager(
                2,
                StaggeredGridLayoutManager.VERTICAL
            )
            adapter = notesAdapter
        }

        // ViewModel
        val repository = NoteRepository()
        val factory = NotesViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[NotesViewModel::class.java]

        viewModel.notes.observe(this) { notes ->
            notesAdapter.submitList(notes)
        }

        viewModel.fetchNotes()

        // Add Note
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditNoteActivity::class.java))
        }

        fun showDeleteDialog(note: Note, position: Int) {
            AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setCancelable(false)
                .setPositiveButton("Yes") { _, _ ->
                    // 🔥 Delete from Firebase
                    viewModel.deleteNote(note.id)
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                    // 🔥 Restore swipe position
                    notesAdapter.notifyItemChanged(position)
                }
                .show()
        }


        // Search
        binding.searchView.setOnQueryTextListener(object :
            SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                notesAdapter.filter(query ?: "")
                return true
            }



            override fun onQueryTextChange(newText: String?): Boolean {
                notesAdapter.filter(newText ?: "")
                return true
            }
        })


        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val note = notesAdapter.getNoteAt(position)

                // 🔥 SHOW CONFIRMATION DIALOG
                showDeleteDialog(note, position)
            }
        }).attachToRecyclerView(binding.rvNotes)

    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchNotes()
    }

}
