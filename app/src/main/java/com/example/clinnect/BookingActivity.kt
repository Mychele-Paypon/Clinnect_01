package com.example.clinnect

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class BookingActivity : AppCompatActivity() {

    private lateinit var queueNumberTextView: TextView
    private var doctors: ArrayList<Doctor>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.booking_layout)

        val patientNameEditText = findViewById<EditText>(R.id.patientNameEditText)
        val ageEditText = findViewById<EditText>(R.id.ageEditText)
        val sexRadioGroup = findViewById<RadioGroup>(R.id.sexRadioGroup)
        queueNumberTextView = findViewById(R.id.queueNumberTextView)
        val reasonEditText = findViewById<EditText>(R.id.reasonEditText)
        val doctorSpinner = findViewById<Spinner>(R.id.doctorSpinner)
        val scheduleSpinner = findViewById<Spinner>(R.id.scheduleSpinner)
        val bookButton = findViewById<Button>(R.id.bookButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        doctors = intent.getSerializableExtra("doctors") as? ArrayList<Doctor>
        val queueNumber = (doctors?.sumOf { it.schedule.size } ?: 0) + 1
        queueNumberTextView.text = "Your Queue Number: $queueNumber"

        val doctorNames = doctors?.map { it.name } ?: emptyList()
        val doctorAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, doctorNames)
        doctorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        doctorSpinner.adapter = doctorAdapter

        doctorSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedDoctor = doctors?.get(position)
                val allTimeSlots = selectedDoctor?.availability?.flatMap { availabilityString ->
                    val parts = availabilityString.split(" - ")
                    if (parts.size == 2) {
                        getTimeSlots(parts[0], parts[1])
                    } else {
                        emptyList()
                    }
                } ?: emptyList()

                val bookedSlots = selectedDoctor?.schedule?.map { it.substringBefore(" - Queue") } ?: emptyList()
                val scheduleAdapter = TimeSlotAdapter(this@BookingActivity, allTimeSlots, bookedSlots)
                scheduleSpinner.adapter = scheduleAdapter
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        bookButton.setOnClickListener {
            val patientName = patientNameEditText.text.toString()
            val age = ageEditText.text.toString()
            val reason = reasonEditText.text.toString()
            val selectedDoctorName = doctorSpinner.selectedItem as? String
            val selectedTimeSlot = scheduleSpinner.selectedItem as? String
            val selectedRadioButtonId = sexRadioGroup.checkedRadioButtonId

            var errorMessage = ""
            if (patientName.isEmpty()) errorMessage += "- Please enter your name\n"
            if (age.isEmpty()) errorMessage += "- Please enter your age\n"
            if (reason.isEmpty()) errorMessage += "- Please enter a reason for your booking\n"
            if (selectedRadioButtonId == -1) errorMessage += "- Please select your sex\n"
            if (selectedDoctorName == null) errorMessage += "- Please select a doctor\n"
            if (selectedTimeSlot == null) errorMessage += "- Please select a time slot\n"

            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage.trim(), Toast.LENGTH_LONG).show()
            } else {
                val resultIntent = Intent()
                resultIntent.putExtra("doctorName", selectedDoctorName)
                resultIntent.putExtra("schedule", "$selectedTimeSlot - Queue #$queueNumber")
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun getTimeSlots(startTime: String, endTime: String): List<String> {
        val slots = mutableListOf<String>()
        val format = SimpleDateFormat("hh:mm a", Locale.US)
        try {
            val startCal = Calendar.getInstance().apply { time = format.parse(startTime)!! }
            val endCal = Calendar.getInstance().apply { time = format.parse(endTime)!! }

            while (startCal.before(endCal)) {
                val slotStart = format.format(startCal.time)
                startCal.add(Calendar.HOUR, 1)
                val slotEnd = format.format(startCal.time)
                slots.add("$slotStart - $slotEnd")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return slots
    }

    class TimeSlotAdapter(
        context: Context,
        timeSlots: List<String>,
        private val bookedSlots: List<String>
    ) : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, timeSlots) {

        override fun isEnabled(position: Int): Boolean {
            return !bookedSlots.contains(getItem(position))
        }

        override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = super.getDropDownView(position, convertView, parent) as TextView
            if (!isEnabled(position)) {
                view.setBackgroundColor(Color.LTGRAY)
                view.setTextColor(Color.GRAY)
            } else {
                view.setBackgroundColor(Color.WHITE)
                view.setTextColor(Color.BLACK)
            }
            return view
        }
    }
}
