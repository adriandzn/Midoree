package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class redeem_confirmation : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_redeem_confirmation)

        // Checks if an authenticated user is logged in
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val tvGreetUserRC = findViewById<TextView>(R.id.tvGreetUserRC)
        val tvOrderNumber = findViewById<TextView>(R.id.tvOrderNumber)
        val tvRedeemedItemName = findViewById<TextView>(R.id.tvRedeemedItemName)
        val tvPointsUsedRC = findViewById<TextView>(R.id.tvPointsUsedRC)
        val tvRemainingPoints = findViewById<TextView>(R.id.tvRemainingPoints)

        // Read intent extras passed from redeem_item
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        val itemName = intent.getStringExtra("ITEM_NAME") ?: "Redeemed Item"
        val pointsUsed = intent.getIntExtra("POINTS_USED", 0)

        // Set order number display
        if (orderId.isNotEmpty()) {
            tvOrderNumber.text = "#${orderId.takeLast(6).uppercase()}"
        }

        // Set item name & points used
        tvRedeemedItemName.text = "1 × $itemName"
        tvPointsUsedRC.text = "$pointsUsed pts"

        // Fetch user profile from Firestore to get first name and updated points balance
        db.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val firstName = document.getString("firstName") ?: ""
                    if (firstName.isNotEmpty()) {
                        tvGreetUserRC.text = "Thanks, $firstName!"
                    }
                    val pointsBalance = document.getLong("pointsBalance") ?: 0L
                    tvRemainingPoints.text = "$pointsBalance pts"
                }
            }

        // Back to Home Button
        val btnBckHomeRC = findViewById<Button>(R.id.btnBckHomeRC)
        btnBckHomeRC.setOnClickListener {
            val intent = Intent(this, home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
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
                R.id.nav_points -> {
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, UserInformation::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
