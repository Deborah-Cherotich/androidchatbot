package com.example.debbiechatbot

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.debbiechatbot.databinding.ItemReminderBinding

class ReminderAdapter(
    private val reminders: List<RemindersActivity.Reminder>,
    private val onItemClick: (RemindersActivity.Reminder) -> Unit
) : RecyclerView.Adapter<ReminderAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemReminderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReminderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reminder = reminders[position]
        holder.binding.reminderText.text = reminder.text
        holder.binding.reminderTime.text = reminder.time

        holder.binding.root.setOnClickListener {
            onItemClick(reminder)
        }
    }

    override fun getItemCount() = reminders.size
}
