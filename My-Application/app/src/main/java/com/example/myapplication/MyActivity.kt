package com.example.simplenotes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.simplenotes.adapter.NoteAdapter
import com.example.simplenotes.databinding.ActivityMainBinding
import com.example.simplenotes.databinding.DialogAddNoteBinding
import com.example.simplenotes.model.Note
import com.example.simplenotes.repository.NoteRepository
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: NoteRepository
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = NoteRepository(this)
        setupRecyclerView()
        loadNotes()

        binding.fabAdd.setOnClickListener {
            showAddNoteDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(mutableListOf()) { note ->
            deleteNote(note)
        }

        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun loadNotes() {
        val notes = repository.loadNotes()
        adapter.updateNotes(notes)

        // Update empty state
        if (notes.isEmpty()) {
            binding.tvEmpty.visibility = android.view.View.VISIBLE
            binding.rvNotes.visibility = android.view.View.GONE
        } else {
            binding.tvEmpty.visibility = android.view.View.GONE
            binding.rvNotes.visibility = android.view.View.VISIBLE
        }
    }

    private fun showAddNoteDialog() {
        val dialogBinding = DialogAddNoteBinding.inflate(layoutInflater)

        AlertDialog.Builder(this)
            .setTitle("Tambah Catatan")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val title = dialogBinding.etTitle.text.toString()
                val content = dialogBinding.etContent.text.toString()

                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val note = Note(
                        id = UUID.randomUUID().toString(),
                        title = title,
                        content = content,
                        timestamp = System.currentTimeMillis()
                    )
                    repository.addNote(note)
                    loadNotes()
                    Toast.makeText(this, "Catatan disimpan", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Isi semua field!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteNote(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Catatan")
            .setMessage("Yakin ingin menghapus '${note.title}'?")
            .setPositiveButton("Hapus") { _, _ ->
                repository.deleteNote(note.id)
                loadNotes()
                Toast.makeText(this, "Catatan dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}