package com.example.simplenotes.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.simplenotes.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NoteRepository(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        sharedPreferences.edit().putString("notes_list", json).apply()
    }

    fun loadNotes(): MutableList<Note> {
        val json = sharedPreferences.getString("notes_list", null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Note>>() {}.type
            gson.fromJson(json, type)
        } else {
            mutableListOf()
        }
    }

    fun addNote(note: Note) {
        val notes = loadNotes()
        notes.add(0, note) // Tambah di awal list
        saveNotes(notes)
    }

    fun deleteNote(noteId: String) {
        val notes = loadNotes()
        notes.removeAll { it.id == noteId }
        saveNotes(notes)
    }
}