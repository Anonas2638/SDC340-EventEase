package com.example.eventease

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

// Anosha Naseri
// SDC340 - Course Project Implementation Part 2
// EventEase - Event Rental Planner
// December 2, 2026

class MainActivity : AppCompatActivity() {

    private lateinit var btnEventDate: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.apply {
            setDisplayShowHomeEnabled(true)
            setDisplayUseLogoEnabled(true)
            setLogo(R.drawable.ic_eventease)
            title = "EventEase"
        }

        btnEventDate = findViewById(R.id.btnEventDate)

        val btnPhotoBooths =
            findViewById<Button>(R.id.btnPhotoBooths)

        val btnFlowerWalls =
            findViewById<Button>(R.id.btnFlowerWalls)

        val btnSignsDecor =
            findViewById<Button>(R.id.btnSignsDecor)

        val btnMySelections =
            findViewById<Button>(R.id.btnMySelections)

        updateEventDate()

        btnEventDate.setOnClickListener {
            selectEventDate()
        }

        btnPhotoBooths.setOnClickListener {
            openCatalog("Photo Booths")
        }

        btnFlowerWalls.setOnClickListener {
            openCatalog("Flower Walls")
        }

        btnSignsDecor.setOnClickListener {
            openCatalog("Signs & Decor")
        }

        btnMySelections.setOnClickListener {

            startActivity(
                Intent(this, SelectionsActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        updateEventDate()
    }

    private fun updateEventDate() {

        val prefs = getSharedPreferences(
            "EventEase",
            MODE_PRIVATE
        )

        val savedDate = prefs.getString(
            "event_date",
            ""
        ) ?: ""

        btnEventDate.text = if (savedDate.isEmpty()) {
            "Select Event Date"
        } else {
            "Event Date: $savedDate"
        }
    }

    private fun selectEventDate() {

        val calendar = Calendar.getInstance()

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, day ->

                val selectedDate =
                    "${month + 1}/$day/$year"

                getSharedPreferences(
                    "EventEase",
                    MODE_PRIVATE
                ).edit()
                    .putString("event_date", selectedDate)
                    .apply()

                updateEventDate()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.minDate =
            System.currentTimeMillis()

        datePicker.show()
    }

    private fun openCatalog(category: String) {

        val intent = Intent(
            this,
            CatalogActivity::class.java
        )

        intent.putExtra("category", category)

        startActivity(intent)
    }
}
