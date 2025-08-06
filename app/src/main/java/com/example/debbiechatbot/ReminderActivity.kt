package com.example.debbiechatbot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.EditText
import android.widget.TimePicker
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.debbiechatbot.databinding.ActivityRemindersBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar

class RemindersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRemindersBinding
    private lateinit var reminderAdapter: ReminderAdapter
    private val reminders = mutableListOf<Reminder>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRemindersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupAddReminder()
        setupNavigation()
        loadReminders()
    }

    private fun setupRecyclerView() {
        reminderAdapter = ReminderAdapter(reminders) { reminder ->
            showEditReminderDialog(reminder)
        }

        binding.remindersRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@RemindersActivity)
            adapter = reminderAdapter
            addItemDecoration(
                DividerItemDecoration(
                    this@RemindersActivity,
                    DividerItemDecoration.VERTICAL
                )
            )
        }
    }

    private fun setupAddReminder() {
        binding.btnAddReminder.setOnClickListener {
            showAddReminderDialog()
        }
    }

    private fun showAddReminderDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reminder, null)
        val editText = dialogView.findViewById<EditText>(R.id.etReminderText)
        val timePicker = dialogView.findViewById<TimePicker>(R.id.timePicker)

        // ✅ Fix: set 24-hour view here
        timePicker.setIs24HourView(true)

        MaterialAlertDialogBuilder(this)
            .setTitle("Add New Reminder")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val hour = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    timePicker.hour
                } else {
                    timePicker.currentHour
                }
                val minute = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    timePicker.minute
                } else {
                    timePicker.currentMinute
                }
                val reminderText = editText.text.toString()

                if (reminderText.isNotEmpty()) {
                    val reminder = Reminder(
                        id = System.currentTimeMillis().toInt(),
                        text = reminderText,
                        time = String.format("%02d:%02d", hour, minute),
                        isEnabled = true
                    )
                    reminders.add(reminder)
                    reminderAdapter.notifyItemInserted(reminders.size - 1)
                    scheduleReminder(reminder)
                    saveReminders()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditReminderDialog(reminder: Reminder) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_reminder, null)
        val editText = dialogView.findViewById<EditText>(R.id.etReminderText)
        val timePicker = dialogView.findViewById<TimePicker>(R.id.timePicker)

        // ✅ Fix: ensure 24-hour mode
        timePicker.setIs24HourView(true)

        editText.setText(reminder.text)
        val (hour, minute) = reminder.time.split(":").map { it.toInt() }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            timePicker.hour = hour
            timePicker.minute = minute
        } else {
            timePicker.currentHour = hour
            timePicker.currentMinute = minute
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Reminder")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newHour = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    timePicker.hour
                } else {
                    timePicker.currentHour
                }
                val newMinute = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    timePicker.minute
                } else {
                    timePicker.currentMinute
                }
                val newText = editText.text.toString()

                if (newText.isNotEmpty()) {
                    val index = reminders.indexOfFirst { it.id == reminder.id }
                    if (index != -1) {
                        reminders[index] = reminder.copy(
                            text = newText,
                            time = String.format("%02d:%02d", newHour, newMinute)
                        )
                        reminderAdapter.notifyItemChanged(index)
                        scheduleReminder(reminders[index])
                        saveReminders()
                    }
                }
            }
            .setNegativeButton("Delete") { _, _ ->
                val index = reminders.indexOfFirst { it.id == reminder.id }
                if (index != -1) {
                    cancelReminder(reminders[index])
                    reminders.removeAt(index)
                    reminderAdapter.notifyItemRemoved(index)
                    saveReminders()
                }
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    private fun scheduleReminder(reminder: Reminder) {
        val (hour, minute) = reminder.time.split(":").map { it.toInt() }
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(this, ReminderBroadcastReceiver::class.java).apply {
            putExtra("reminder_text", reminder.text)
            putExtra("reminder_id", reminder.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT -> {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
            else -> {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        }
    }

    private fun cancelReminder(reminder: Reminder) {
        val intent = Intent(this, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    private fun saveReminders() {
        val sharedPref = getSharedPreferences("RemindersPref", Context.MODE_PRIVATE)
        val json = Gson().toJson(reminders)
        sharedPref.edit().putString("reminders_list", json).apply()
    }

    private fun loadReminders() {
        val sharedPref = getSharedPreferences("RemindersPref", Context.MODE_PRIVATE)
        val json = sharedPref.getString("reminders_list", null)
        if (json != null) {
            val type = object : TypeToken<List<Reminder>>() {}.type
            val savedReminders: List<Reminder> = Gson().fromJson(json, type)
            reminders.clear()
            reminders.addAll(savedReminders)
            reminderAdapter.notifyDataSetChanged()
            reminders.forEach { scheduleReminder(it) }
        }
    }

    private fun setupNavigation() {
        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.slide_down)
        }
    }

    data class Reminder(
        val id: Int,
        val text: String,
        val time: String,
        val isEnabled: Boolean
    )
}
