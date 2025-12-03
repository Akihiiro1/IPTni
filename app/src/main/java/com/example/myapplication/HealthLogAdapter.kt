package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.databinding.ItemHealthLogBinding

class HealthLogAdapter(
    private var logs: List<HealthLog>,
    private val onItemClick: (HealthLog) -> Unit,
    private val onDeleteClick: (HealthLog) -> Unit
) : RecyclerView.Adapter<HealthLogAdapter.LogViewHolder>() {

    inner class LogViewHolder(val binding: ItemHealthLogBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemHealthLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        val currentLog = logs[position]

        holder.binding.tvDate.text = currentLog.date
        holder.binding.tvWeight.text = currentLog.weight

        if (!currentLog.note.isNullOrBlank()) {
            holder.binding.tvNote.visibility = View.VISIBLE
            holder.binding.tvNote.text = currentLog.note
        } else {
            holder.binding.tvNote.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick(currentLog)
        }

        holder.binding.ivDelete.setOnClickListener {
            onDeleteClick(currentLog)
        }
    }

    override fun getItemCount() = logs.size

    fun updateData(newLogs: List<HealthLog>) {
        this.logs = newLogs
        notifyDataSetChanged()
    }
}
