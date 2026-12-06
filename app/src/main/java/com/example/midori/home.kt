package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class home : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Checks if an authenticated user is logged in
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val tvUserTitleHome = findViewById<TextView>(R.id.tvUserTitleHome)
        val tvPoints = findViewById<TextView>(R.id.tvPoints)

        // Fetch user info from Firestore to display user's name and points
        db.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val firstName = document.getString("firstName")
                    if (!firstName.isNullOrBlank()) {
                        tvUserTitleHome.text = "Hi, $firstName!"
                    } else {
                        tvUserTitleHome.text = "Hi, User!"
                    }

                    val points = document.getLong("pointsBalance")
                    if (points != null) {
                        tvPoints.text = "$points pts"
                    }
                }
            }

        // Redeem button and Points Card click listener to open redeem_points activity
        val llPointsContainer = findViewById<LinearLayout>(R.id.llPointsContainer)
        val btnRedeemHome = findViewById<TextView>(R.id.btnRedeemHome)

        llPointsContainer.setOnClickListener {
            val intent = Intent(this, redeem_points::class.java)
            startActivity(intent)
        }

        btnRedeemHome.setOnClickListener {
            val intent = Intent(this, redeem_points::class.java)
            startActivity(intent)
        }

        // Proceed to Menu
        val btnExpMenuHome = findViewById<Button>(R.id.btnExpMenuHome)

        btnExpMenuHome.setOnClickListener {
            val intent = Intent(this, menu::class.java)
            startActivity(intent)
        }

        // Nav Bar
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.selectedItemId = R.id.nav_home

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    true
                }

                R.id.nav_menu -> {
                    startActivity(Intent(this, menu::class.java))
                    finish()
                    true
                }

                R.id.nav_points -> {
                    startActivity(Intent(this, redeem_points::class.java))
                    finish()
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
