package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class redeem_points : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var currentPoints = 146

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_redeem_points)

        // Checks if an authenticated user is logged in
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val tvAvailablePoints = findViewById<TextView>(R.id.tvAvailablePoints)

        // Load points from Firestore
        db.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val points = document.getLong("pointsBalance")?.toInt() ?: 146
                    currentPoints = points
                    tvAvailablePoints.text = "$points Points"
                }
            }

        // Setup card click listeners to redirect to redeem_item
        val cardMatchaLatte = findViewById<LinearLayout>(R.id.cardMatchaLatte)
        val cardStrawberryMatcha = findViewById<LinearLayout>(R.id.cardStrawberryMatcha)
        val cardButterCroissant = findViewById<LinearLayout>(R.id.cardButterCroissant)
        val cardMatchaCookie = findViewById<LinearLayout>(R.id.cardMatchaCookie)

        cardMatchaLatte.setOnClickListener {
            openRedeemItem("Matcha latte", "matcha_latte", 100)
        }

        cardStrawberryMatcha.setOnClickListener {
            openRedeemItem("Strawberry matcha", "strawberry_matcha", 120)
        }

        cardButterCroissant.setOnClickListener {
            openRedeemItem("Butter croissant", "butter_croissant", 80)
        }

        cardMatchaCookie.setOnClickListener {
            openRedeemItem("Matcha cookie", "white_chocolate_matcha_cookie", 60)
        }

        // Nav Bar
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_points

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, home::class.java))
                    finish()
                    true
                }
                R.id.nav_menu -> {
                    startActivity(Intent(this, menu::class.java))
                    finish()
                    true
                }
                R.id.nav_points -> true

                R.id.nav_profile -> {
                    startActivity(Intent(this, UserInformation::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun openRedeemItem(itemName: String, itemImage: String, pointsCost: Int) {
        val intent = Intent(this, redeem_item::class.java).apply {
            putExtra("item_name", itemName)
            putExtra("item_image", itemImage)
            putExtra("points_cost", pointsCost)
            putExtra("user_points", currentPoints)
        }
        startActivity(intent)
    }
}
