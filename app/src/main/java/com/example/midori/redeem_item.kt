package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class redeem_item : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var userPoints = 146
    private var pointsCost = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_redeem_item)

        // Checks if an authenticated user is logged in
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Back button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)
        btnArrow.setOnClickListener {
            finish()
        }

        // Get passed intent data
        val itemName = intent.getStringExtra("item_name") ?: "Matcha Latte"
        val itemImage = intent.getStringExtra("item_image") ?: "matcha_latte"
        pointsCost = intent.getIntExtra("points_cost", 100)
        userPoints = intent.getIntExtra("user_points", 146)

        val ivHomePhoto = findViewById<ImageView>(R.id.ivHomePhoto)
        val tvItemNameRI = findViewById<TextView>(R.id.tvItemNameRI)
        val tvItemSummaryRI = findViewById<TextView>(R.id.tvItemSummaryRI)
        val tvAvailablePointsRI = findViewById<TextView>(R.id.tvAvailablePointsRI)
        val tvPointsToRedeemRI = findViewById<TextView>(R.id.tvPointsToRedeemRI)
        val tvRemainingBalanceRI = findViewById<TextView>(R.id.tvRemainingBalanceRI)
        val btnRedeemPoints = findViewById<Button>(R.id.btnRedeemPoints)

        // Set UI values
        tvItemNameRI.text = itemName
        tvItemSummaryRI.text = "1 item · $pointsCost points"
        tvPointsToRedeemRI.text = "$pointsCost Points"

        val imageResId = resources.getIdentifier(itemImage, "drawable", packageName)
        if (imageResId != 0) {
            ivHomePhoto.setImageResource(imageResId)
        }

        // Update Points from Firestore if available
        db.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val points = document.getLong("pointsBalance")?.toInt() ?: userPoints
                    userPoints = points
                    updatePointsSummary(tvAvailablePointsRI, tvRemainingBalanceRI)
                }
            }

        updatePointsSummary(tvAvailablePointsRI, tvRemainingBalanceRI)

        btnRedeemPoints.setOnClickListener {
            if (userPoints >= pointsCost) {
                val newPoints = userPoints - pointsCost
                db.collection("users").document(currentUser.uid)
                    .update("pointsBalance", newPoints)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Successfully redeemed $itemName!", Toast.LENGTH_SHORT).show()
                        userPoints = newPoints
                        updatePointsSummary(tvAvailablePointsRI, tvRemainingBalanceRI)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to redeem: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Insufficient points to redeem this item.", Toast.LENGTH_SHORT).show()
            }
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

    private fun updatePointsSummary(
        tvAvailablePointsRI: TextView,
        tvRemainingBalanceRI: TextView
    ) {
        tvAvailablePointsRI.text = "$userPoints Points"
        val remaining = userPoints - pointsCost
        tvRemainingBalanceRI.text = "${if (remaining < 0) 0 else remaining} Points"
    }
}
