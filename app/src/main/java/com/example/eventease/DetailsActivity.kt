package com.example.eventease

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

// Anosha Naseri
// SDC340 - Course Project Implementation Part 2
// EventEase - Event Rental Planner
// December 2, 2026

class DetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        supportActionBar?.apply {
            setDisplayShowHomeEnabled(true)
            setDisplayUseLogoEnabled(true)
            setLogo(R.drawable.ic_eventease)
            title = "Browse Rentals"
        }

        val prefs = getSharedPreferences("EventEase", MODE_PRIVATE)

        val itemName = intent.getStringExtra("item_name")
            ?: "Classic Photo Booth"

        val itemDescription = intent.getStringExtra("item_description")
            ?: "Rental item for your special event."

        val itemPrice = intent.getDoubleExtra("item_price", 350.0)

        val itemImage = intent.getIntExtra(
            "item_image",
            R.drawable.img_photo_booth
        )

        val txtItemName = findViewById<TextView>(R.id.txtItemName)
        val txtItemDescription = findViewById<TextView>(R.id.txtItemDescription)
        val txtItemPrice = findViewById<TextView>(R.id.txtItemPrice)
        val imgRentalItem = findViewById<ImageView>(R.id.imgRentalItem)

        val btnSelectDate = findViewById<Button>(R.id.btnSelectDate)
        val btnAddSelection = findViewById<Button>(R.id.btnAddSelection)

        txtItemName.text = itemName
        txtItemDescription.text = itemDescription

        txtItemPrice.text = String.format(
            Locale.US,
            "Estimated rental: $%.2f",
            itemPrice
        )

        imgRentalItem.setImageResource(itemImage)

        var selectedDate = prefs.getString("event_date", "") ?: ""

        if (selectedDate.isNotEmpty()) {
            btnSelectDate.text = "Event Date: $selectedDate"
        }

        btnSelectDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                this,
                { _, year, month, day ->

                    selectedDate = "${month + 1}/$day/$year"

                    btnSelectDate.text = "Event Date: $selectedDate"

                    prefs.edit()
                        .putString("event_date", selectedDate)
                        .apply()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.datePicker.minDate =
                System.currentTimeMillis()

            datePicker.show()
        }

        btnAddSelection.setOnClickListener {

            if (selectedDate.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please select an event date first.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val selections = JSONArray(
                prefs.getString("selections", "[]") ?: "[]"
            )

            val item = JSONObject()

            item.put("name", itemName)
            item.put("description", itemDescription)
            item.put("price", itemPrice)
            item.put("image", itemImage)
            item.put("date", selectedDate)

            selections.put(item)

            prefs.edit()
                .putString("selections", selections.toString())
                .apply()

            Toast.makeText(
                this,
                "$itemName added to your selections!",
                Toast.LENGTH_SHORT
            ).show()

            startActivity(
                Intent(this, SelectionsActivity::class.java)
            )
        }
    }
}
