package com.example.eventease

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Anosha Naseri
// SDC340 - Course Project Implementation Part 2
// EventEase - Event Rental Planner
// December 2, 2026

class CatalogActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalog)

        supportActionBar?.apply {
            setDisplayShowHomeEnabled(true)
            setDisplayUseLogoEnabled(true)
            setLogo(R.drawable.ic_eventease)
            title = "Browse Rentals"
        }

        val category = intent.getStringExtra("category")
            ?: "All Rentals"

        findViewById<TextView>(
            R.id.txtCategory
        ).text = category

        val photoBoothViews = listOf(
            R.id.imgPhotoBooth,
            R.id.txtPhotoBoothName,
            R.id.txtPhotoBoothPrice,
            R.id.btnPhotoBoothDetails
        )

        val flowerWallViews = listOf(
            R.id.imgFlowerWall,
            R.id.txtFlowerWallName,
            R.id.txtFlowerWallPrice,
            R.id.btnFlowerWallDetails
        )

        val welcomeSignViews = listOf(
            R.id.imgWelcomeSign,
            R.id.txtWelcomeSignName,
            R.id.txtWelcomeSignPrice,
            R.id.btnWelcomeSignDetails
        )

        when (category) {

            "Photo Booths" -> {
                hideViews(flowerWallViews)
                hideViews(welcomeSignViews)
            }

            "Flower Walls" -> {
                hideViews(photoBoothViews)
                hideViews(welcomeSignViews)
            }

            "Signs & Decor" -> {
                hideViews(photoBoothViews)
                hideViews(flowerWallViews)
            }
        }

        findViewById<Button>(
            R.id.btnPhotoBoothDetails
        ).setOnClickListener {

            openDetails(
                "Classic Photo Booth",
                "Capture unforgettable memories with a classic photo booth, perfect for weddings, birthdays and special events.",
                350.0,
                R.drawable.img_photo_booth
            )
        }

        findViewById<Button>(
            R.id.btnFlowerWallDetails
        ).setOnClickListener {

            openDetails(
                "Elegant Flower Wall",
                "A beautiful floral backdrop that adds elegance to weddings, celebrations and special occasions.",
                250.0,
                R.drawable.img_flower_wall
            )
        }

        findViewById<Button>(
            R.id.btnWelcomeSignDetails
        ).setOnClickListener {

            openDetails(
                "Personalized Welcome Sign",
                "A stylish welcome sign for weddings, birthdays and special events. Personalize your event entrance with a beautiful decorative display.",
                100.0,
                R.drawable.img_welcome_sign
            )
        }

        findViewById<Button>(
            R.id.btnCatalogSelections
        ).setOnClickListener {

            startActivity(
                Intent(this, SelectionsActivity::class.java)
            )
        }
    }

    private fun hideViews(viewIds: List<Int>) {

        viewIds.forEach {
            findViewById<View>(it).visibility = View.GONE
        }
    }

    private fun openDetails(
        name: String,
        description: String,
        price: Double,
        image: Int
    ) {

        val intent = Intent(
            this,
            DetailsActivity::class.java
        )

        intent.putExtra("item_name", name)
        intent.putExtra("item_description", description)
        intent.putExtra("item_price", price)
        intent.putExtra("item_image", image)

        startActivity(intent)
    }
}
