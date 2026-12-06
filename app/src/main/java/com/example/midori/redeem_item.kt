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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class redeem_item : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var userPoints = 0
    private var pointsCost = 0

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
        pointsCost = intent.getIntExtra("points_cost", 0)
        userPoints = intent.getIntExtra("user_points", 0)

        val ivHomePhoto = findViewById<ImageView>(R.id.ivHomePhoto)
        val tvItemNameRI = findViewById<TextView>(R.id.tvItemNameRI)
        val tvItemSummaryRI = findViewById<TextView>(R.id.tvItemSummaryRI)
        val tvAvailablePointsRI = findViewById<TextView>(R.id.tvAvailablePointsRI)
        val tvPointsToRedeemRI = findViewById<TextView>(R.id.tvPointsToRedeemRI)
        val tvRemainingBalanceRI = findViewById<TextView>(R.id.tvRemainingBalanceRI)
        val btnRedeemPoints = findViewById<Button>(R.id.btnRedeemPoints)

        // Display item details
        tvItemNameRI.text = itemName
        tvItemSummaryRI.text = "1 item · $pointsCost points"
        tvPointsToRedeemRI.text = "- $pointsCost Points"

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
                btnRedeemPoints.isEnabled = false

                val orderDate = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault()).format(Date())

                // Prepare item details for the redeemed item
                val itemsList = listOf(
                    hashMapOf(
                        "foodName" to itemName,
                        "quantity" to 1,
                        "unitPrice" to 0.0,
                        "totalPrice" to 0.0,
                        "options" to "",
                        "size" to "",
                        "sugarLevel" to "",
                        "iceLevel" to "",
                        "milkOption" to "",
                        "addOns" to emptyList<String>()
                    )
                )

                // Order data for redemption
                val orderData = hashMapOf(
                    "userId" to currentUser.uid,
                    "orderDate" to orderDate,
                    "items" to itemsList,
                    "totalAmount" to 0.0,
                    "paymentMethod" to "",
                    "pointsEarned" to 0,
                    "orderType" to "redeem",
                    "pointsUsed" to pointsCost
                )

                // Save redemption order to Firestore "orders" collection
                db.collection("orders")
                    .add(orderData)
                    .addOnSuccessListener { documentReference ->
                        val orderId = documentReference.id

                        // Deduct user's points
                        val newPoints = userPoints - pointsCost
                        db.collection("users").document(currentUser.uid)
                            .update("pointsBalance", newPoints)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Successfully redeemed $itemName!", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this, redeem_confirmation::class.java).apply {
                                    putExtra("ORDER_ID", orderId)
                                    putExtra("ITEM_NAME", itemName)
                                    putExtra("POINTS_USED", pointsCost)
                                }
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener { e ->
                                btnRedeemPoints.isEnabled = true
                                Toast.makeText(this, "Failed to update points: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener { e ->
                        btnRedeemPoints.isEnabled = true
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


    // Display the available points and remaining balance
    private fun updatePointsSummary(
        tvAvailablePointsRI: TextView,
        tvRemainingBalanceRI: TextView
    ) {
        tvAvailablePointsRI.text = "$userPoints Points"
        val remaining = userPoints - pointsCost
        tvRemainingBalanceRI.text = "${if (remaining < 0) 0 else remaining} Points"
    }
}
