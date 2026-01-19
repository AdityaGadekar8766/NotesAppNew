package com.example.notesapp.adapter


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.R

import com.example.notesapp.model.Note

class NotesAdapter(
    private val onItemClick: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    private var notesList = mutableListOf<Note>()
    private var fullList = mutableListOf<Note>() // for search

    fun getNoteAt(position: Int): Note = notesList[position]

    fun removeAt(position: Int) {
        notesList.removeAt(position)
        notifyItemRemoved(position)
    }

    // Add a note at a specific position (for undo)
    fun addAt(position: Int, note: Note) {
        notesList.add(position, note)
        notifyItemInserted(position)
    }


    fun submitList(list: List<Note>) {
        notesList = list.toMutableList()
        fullList = list.toMutableList()
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val filteredList = if (query.isEmpty()) {
            fullList
        } else {
            fullList.filter {
                it.title.contains(query, true) ||
                        it.content.contains(query, true)
            }.toMutableList()
        }

        notesList = filteredList
        notifyDataSetChanged()


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        holder.bind(note)
        holder.itemView.setOnClickListener { onItemClick(note) }


    }

    override fun getItemCount() = notesList.size

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(note: Note) {
            itemView.findViewById<TextView>(R.id.tvNoteTitle).text = note.title
            itemView.findViewById<TextView>(R.id.tvNoteContent).text = note.content
        }


    }
}
