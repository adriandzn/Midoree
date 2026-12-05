package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class confirmation : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        // Checks if an authenticated user is logged in
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val tvGreetUserOC = findViewById<TextView>(R.id.tvGreetUserOC)
        val tvOrderNumber = findViewById<TextView>(R.id.tvOrderNumber)
        val tvPaymentMethod = findViewById<TextView>(R.id.tvPaymentMethod)
        val tvPriceOC = findViewById<TextView>(R.id.tvPriceOC)
        val tvEarnedPoints = findViewById<TextView>(R.id.tvEarnedPoints)
        val tvNewPoints = findViewById<TextView>(R.id.tvNewPoints)

        // Read intent extras passed from checkout
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        val totalAmount = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0)
        val paymentMethod = intent.getStringExtra("PAYMENT_METHOD") ?: "Online Wallet"
        val pointsEarned = intent.getIntExtra("POINTS_EARNED", (totalAmount / 10).toInt())

        // Set order number display
        if (orderId.isNotEmpty()) {
            tvOrderNumber.text = "#MH${orderId.takeLast(6).uppercase()}"
        }

        // Set payment method & price
        tvPaymentMethod.text = "Paid with $paymentMethod"
        tvPriceOC.text = formatPrice(totalAmount)

        // Set earned points text
        tvEarnedPoints.text = "You Earned $pointsEarned points"

        // Fetch user profile from Firestore to get first name and updated points balance
        db.collection("users").document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val firstName = document.getString("firstName") ?: ""
                    if (firstName.isNotEmpty()) {
                        tvGreetUserOC.text = "Thanks, $firstName!"
                    }
                    val pointsBalance = document.getLong("pointsBalance") ?: 0L
                    tvNewPoints.text = "$pointsBalance pts"
                }
            }

        // Proceed to Home
        val btnBckHomeOC = findViewById<Button>(R.id.btnBckHomeOC)
        btnBckHomeOC.setOnClickListener {
            val intent = Intent(this, home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Nav Bar
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_menu
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, home::class.java))
                    finish()
                    true
                }
                R.id.nav_menu -> true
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

    private fun formatPrice(price: Double): String {
        return if (price % 1.0 == 0.0) {
            "₱${price.toInt()}.00"
        } else {
            "₱${"%.2f".format(price)}"
        }
    }
}