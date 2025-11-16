package com.example.clinnect

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.Serializable

data class Doctor(val name: String, val availability: List<String>, var schedule: MutableList<String>) : Serializable

class QueueActivity : AppCompatActivity() {

    private lateinit var adapter: DoctorAdapter
    private val doctors = mutableListOf(
        Doctor("Dr. John Doe", listOf("08:00 AM - 12:00 PM", "01:00 PM - 05:00 PM"), mutableListOf()),
        Doctor("Dr. Jane Smith", listOf("09:00 AM - 01:00 PM", "02:00 PM - 06:00 PM"), mutableListOf()),
        Doctor("Dr. Peter Jones", listOf("10:00 AM - 02:00 PM", "03:00 PM - 07:00 PM"), mutableListOf())
    )
    private val expandedStates = mutableMapOf<Int, Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.queue_layout)

        val doctorsListView = findViewById<ListView>(R.id.doctorsListView)
        val bookingsButton = findViewById<Button>(R.id.bookingsButton)
        val doctorsSchedButton = findViewById<Button>(R.id.doctorsSchedButton)

        adapter = DoctorAdapter(this, doctors, expandedStates)
        doctorsListView.adapter = adapter

        doctorsListView.setOnItemClickListener { parent, view, position, id ->
            val isExpanded = expandedStates[position] ?: false
            expandedStates[position] = !isExpanded
            adapter.notifyDataSetChanged()
        }

        bookingsButton.setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            intent.putExtra("doctors", ArrayList(doctors))
            startActivityForResult(intent, 1)
        }

        doctorsSchedButton.setOnClickListener {
            val intent = Intent(this, DoctorScheduleActivity::class.java)
            intent.putExtra("doctors", ArrayList(doctors))
            startActivity(intent)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            data?.let { 
                val doctorName = it.getStringExtra("doctorName")
                val schedule = it.getStringExtra("schedule")
                if (doctorName != null && schedule != null) {
                    val doctor = doctors.find { it.name == doctorName }
                    doctor?.schedule?.add(schedule)
                    adapter.notifyDataSetChanged()
                }
            }
        }
    }
}

class DoctorAdapter(
    context: Context,
    private val doctors: List<Doctor>,
    private val expandedStates: MutableMap<Int, Boolean>
) : ArrayAdapter<Doctor>(context, 0, doctors) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val itemView = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_doctor, parent, false)

        val doctorNameTextView = itemView.findViewById<TextView>(R.id.doctorName)
        val scheduleLayout = itemView.findViewById<LinearLayout>(R.id.scheduleLayout)

        val doctor = getItem(position)
        doctorNameTextView.text = doctor?.name

        val isExpanded = expandedStates[position] ?: false
        scheduleLayout.visibility = if (isExpanded) View.VISIBLE else View.GONE

        scheduleLayout.removeAllViews()
        if (isExpanded) {
            if (doctor?.schedule?.isNotEmpty() == true) {
                doctor.schedule.forEach { scheduleItem ->
                    val scheduleTextView = TextView(context).apply {
                        text = scheduleItem
                        setPadding(16, 8, 16, 8)
                        textSize = 14f
                    }
                    scheduleLayout.addView(scheduleTextView)
                }
            } else {
                val noBookingTextView = TextView(context).apply {
                    text = "No Booking"
                    setPadding(16, 8, 16, 8)
                    textSize = 14f
                }
                scheduleLayout.addView(noBookingTextView)
            }
        }

        return itemView
    }
}