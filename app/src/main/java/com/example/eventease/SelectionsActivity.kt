package com.example.eventease

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.util.Locale

// Anosha Naseri
// SDC340 - Course Project Implementation Part 2
// EventEase - Event Rental Planner
// December 2, 2026

class SelectionsActivity : AppCompatActivity() {

    private lateinit var containerSelectedItems: LinearLayout
    private lateinit var txtEstimatedTotal: TextView
    private lateinit var txtSelectedDate: TextView

    private var selections = JSONArray()
    private var total = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_selections)

        supportActionBar?.apply {
            setDisplayShowHomeEnabled(true)
            setDisplayUseLogoEnabled(true)
            setLogo(R.drawable.ic_eventease)
            title = "Browse Rentals"
        }

        containerSelectedItems =
            findViewById(R.id.containerSelectedItems)

        txtEstimatedTotal =
            findViewById(R.id.txtEstimatedTotal)

        txtSelectedDate =
            findViewById(R.id.txtSelectedDate)

        val btnPrepareInquiry =
            findViewById<Button>(R.id.btnPrepareInquiry)

        val btnContinueBrowsing =
            findViewById<Button>(R.id.btnContinueBrowsing)

        loadSelections()

        btnPrepareInquiry.setOnClickListener {
            prepareInquiry()
        }

        btnContinueBrowsing.setOnClickListener {

            val intent = Intent(this, MainActivity::class.java)

            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadSelections()
    }

    private fun loadSelections() {

        val prefs = getSharedPreferences(
            "EventEase",
            MODE_PRIVATE
        )

        selections = JSONArray(
            prefs.getString("selections", "[]") ?: "[]"
        )

        val eventDate = prefs.getString(
            "event_date",
            ""
        ) ?: ""

        txtSelectedDate.text = if (eventDate.isEmpty()) {
            "Event Date: Not selected"
        } else {
            "Event Date: $eventDate"
        }

        displaySelections()
    }

    private fun displaySelections() {

        containerSelectedItems.removeAllViews()

        total = 0.0

        if (selections.length() == 0) {

            val emptyMessage = TextView(this)

            emptyMessage.text =
                "No rental items selected yet."

            emptyMessage.textSize = 18f

            emptyMessage.setTextColor(
                Color.parseColor("#6750A4")
            )

            containerSelectedItems.addView(emptyMessage)
        }

        for (i in 0 until selections.length()) {

            val item = selections.getJSONObject(i)

            val name = item.getString("name")
            val price = item.getDouble("price")
            val date = item.optString("date", "")

            total += price

            val itemName = TextView(this)

            itemName.text = name
            itemName.textSize = 20f

            itemName.setTypeface(
                null,
                Typeface.BOLD
            )

            itemName.setTextColor(
                Color.parseColor("#382554")
            )

            val itemPrice = TextView(this)

            itemPrice.text = formatPrice(price)
            itemPrice.textSize = 18f

            itemPrice.setTextColor(
                Color.parseColor("#6750A4")
            )

            val itemDate = TextView(this)

            itemDate.text = "Rental Date: $date"
            itemDate.textSize = 14f

            itemDate.setTextColor(
                Color.parseColor("#62576F")
            )

            val removeButton = Button(this)

            removeButton.text = "Remove Item"

            removeButton.setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Remove Rental")
                    .setMessage("Remove $name from your selections?")
                    .setPositiveButton("Remove") { _, _ ->

                        removeItem(i)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            containerSelectedItems.addView(itemName)
            containerSelectedItems.addView(itemPrice)
            containerSelectedItems.addView(itemDate)
            containerSelectedItems.addView(removeButton)
        }

        txtEstimatedTotal.text = formatPrice(total)
    }

    private fun removeItem(position: Int) {

        val updatedSelections = JSONArray()

        for (i in 0 until selections.length()) {

            if (i != position) {
                updatedSelections.put(
                    selections.getJSONObject(i)
                )
            }
        }

        selections = updatedSelections

        val prefs = getSharedPreferences(
            "EventEase",
            MODE_PRIVATE
        )

        prefs.edit()
            .putString(
                "selections",
                selections.toString()
            )
            .apply()

        displaySelections()

        Toast.makeText(
            this,
            "Rental item removed.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun prepareInquiry() {

        if (selections.length() == 0) {

            Toast.makeText(
                this,
                "Please select at least one rental item.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val summary = StringBuilder()

        summary.append("EventEase Rental Inquiry\n\n")

        summary.append("Selected Rentals:\n\n")

        for (i in 0 until selections.length()) {

            val item = selections.getJSONObject(i)

            summary.append(
                "${i + 1}. ${item.getString("name")}\n"
            )

            summary.append(
                "Rental Date: ${item.optString("date")}\n"
            )

            summary.append(
                "Price: ${formatPrice(item.getDouble("price"))}\n\n"
            )
        }

        summary.append(
            "Estimated Total: ${formatPrice(total)}\n\n"
        )

        summary.append(
            "Availability and final pricing are subject to confirmation."
        )

        AlertDialog.Builder(this)
            .setTitle("Rental Inquiry Summary")
            .setMessage(summary.toString())
            .setPositiveButton("Share Inquiry") { _, _ ->

                val shareIntent = Intent(Intent.ACTION_SEND)

                shareIntent.type = "text/plain"

                shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    summary.toString()
                )

                startActivity(
                    Intent.createChooser(
                        shareIntent,
                        "Share Rental Inquiry"
                    )
                )
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun formatPrice(price: Double): String {

        return String.format(
            Locale.US,
            "$%.2f",
            price
        )
    }
}
