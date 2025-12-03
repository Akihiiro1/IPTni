package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityHealthLogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HealthLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHealthLogBinding
    private lateinit var healthLogDao: HealthLogDao
    private lateinit var adapter: HealthLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHealthLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        healthLogDao = AppDatabase.getDatabase(applicationContext).healthLogDao()

        setupToolbar()
        setupRecyclerView()
        setupFab()

        observeLogs()
    }

    private fun setupToolbar() {
        binding.toolbar.title = "My Health Log (Local)"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = HealthLogAdapter(
            logs = emptyList(),
            onItemClick = { logToEdit ->
                showEditLogDialog(logToEdit)
            },
            onDeleteClick = { logToDelete ->
                showDeleteConfirmationDialog(logToDelete)
            }
        )
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupFab() {
        binding.fabAddLog.setOnClickListener {
            showAddLogDialog()
        }
    }

    private fun observeLogs() {
        lifecycleScope.launch {
            healthLogDao.getAllLogs().collectLatest { logs ->
                adapter.updateData(logs)
                binding.tvEmptyState.visibility = if (logs.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun showAddLogDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_log, null)
        val etWeight = dialogView.findViewById<EditText>(R.id.etDialogWeight)
        val etNote = dialogView.findViewById<EditText>(R.id.etDialogNote)

        MaterialAlertDialogBuilder(this)
            .setTitle("Add New Log")
            .setView(dialogView)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val weight = etWeight.text.toString()
                val note = etNote.text.toString()
                if (weight.isNotBlank()) {
                    val newLog = HealthLog(
                        date = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date()),
                        weight = "$weight kg",
                        note = note
                    )
                    lifecycleScope.launch {
                        healthLogDao.insert(newLog)
                    }
                }
            }
            .show()
    }

    private fun showEditLogDialog(log: HealthLog) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_log, null)
        val etWeight = dialogView.findViewById<EditText>(R.id.etDialogWeight)
        val etNote = dialogView.findViewById<EditText>(R.id.etDialogNote)

        etWeight.setText(log.weight.replace(" kg", "").trim())
        etNote.setText(log.note)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Log")
            .setView(dialogView)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val updatedWeight = etWeight.text.toString()
                val updatedNote = etNote.text.toString()

                if (updatedWeight.isNotBlank()) {
                    val updatedLog = log.copy(
                        weight = "$updatedWeight kg",
                        note = updatedNote
                    )

                    lifecycleScope.launch {
                        healthLogDao.insert(updatedLog)
                    }
                }
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(log: HealthLog) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Log")
            .setMessage("Are you sure you want to delete this log entry?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    healthLogDao.delete(log)
                }
            }
            .show()
    }
}
