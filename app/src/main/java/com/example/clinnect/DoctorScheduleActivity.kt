package com.example.clinnect

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class DoctorScheduleActivity : AppCompatActivity() {

    private val expandedStates = mutableMapOf<Int, Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doctor_schedule_layout)

        val doctorScheduleListView = findViewById<ListView>(R.id.doctorScheduleListView)
        val returnButton = findViewById<Button>(R.id.returnButton)

        val doctors = intent.getSerializableExtra("doctors") as? ArrayList<Doctor>
        
        val doctorSchedules = doctors?.map { DoctorSchedule(it.name, it.availability) } ?: emptyList()

        val adapter = DoctorScheduleAdapter(this, doctorSchedules, expandedStates)
        doctorScheduleListView.adapter = adapter

        doctorScheduleListView.setOnItemClickListener { _, _, position, _ ->
            expandedStates[position] = !(expandedStates[position] ?: false)
            adapter.notifyDataSetChanged()
        }

        returnButton.setOnClickListener {
            val intent = Intent(this, QueueActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }
}

data class DoctorSchedule(val name: String, val availability: List<String>)

class DoctorScheduleAdapter(
    context: Context,
    private val doctorSchedules: List<DoctorSchedule>,
    private val expandedStates: MutableMap<Int, Boolean>
) : ArrayAdapter<DoctorSchedule>(context, 0, doctorSchedules) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val itemView = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_doctor, parent, false)

        val doctorNameTextView = itemView.findViewById<TextView>(R.id.doctorName)
        val scheduleLayout = itemView.findViewById<LinearLayout>(R.id.scheduleLayout)

        val doctorSchedule = getItem(position)
        doctorNameTextView.text = doctorSchedule?.name

        val isExpanded = expandedStates[position] ?: false
        scheduleLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE

        scheduleLayout.removeAllViews()
        if (isExpanded) {
            val availableTimeLabel = TextView(context).apply {
                text = "Available time"
                setTypeface(typeface, Typeface.BOLD)
                setPadding(16, 16, 16, 0)
                textSize = 14f
            }
            scheduleLayout.addView(availableTimeLabel)

            doctorSchedule?.availability?.forEach { timeSlot ->
                val timeSlotTextView = TextView(context).apply {
                    text = timeSlot
                    setPadding(16, 8, 16, 8)
                    textSize = 14f
                }
                scheduleLayout.addView(timeSlotTextView)
            }
        }

        return itemView
    }
}