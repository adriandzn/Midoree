package com.example.midori

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class order_history : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        // Checks if an authenticated user is logged in
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Back Button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)
        btnArrow.setOnClickListener {
            finish()
        }

        // Load Order History from Firestore
        loadOrderHistory(currentUser.uid)

        // Nav Bar
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_profile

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
                    startActivity(Intent(this, redeem_points::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            loadOrderHistory(currentUser.uid)
        }
    }

    private fun loadOrderHistory(userId: String) {
        val llOrderHistoryContainer = findViewById<LinearLayout>(R.id.llOrderHistoryContainer)

        db.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                llOrderHistoryContainer.removeAllViews()

                if (result.isEmpty) {
                    val emptyTv = TextView(this).apply {
                        text = "You have no past orders."
                        setTextColor(Color.WHITE)
                        textSize = 15f
                        val paddingPx = (20 * resources.displayMetrics.density).toInt()
                        val paddingPy = (12 * resources.displayMetrics.density).toInt()
                        setPadding(paddingPx, paddingPy, paddingPx, paddingPy)
                    }
                    llOrderHistoryContainer.addView(emptyTv)
                    return@addOnSuccessListener
                }

                // Sort documents descending (latest orders first)
                val sortedDocs = result.documents.sortedByDescending { doc ->
                    val timestamp = doc.getLong("timestamp")
                    if (timestamp != null) {
                        timestamp
                    } else {
                        val dateStr = doc.getString("orderDate") ?: ""
                        try {
                            SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault()).parse(dateStr)?.time ?: 0L
                        } catch (e: Exception) {
                            0L
                        }
                    }
                }

                for (doc in sortedDocs) {
                    val orderId = doc.id
                    val orderDate = doc.getString("orderDate") ?: ""
                    val orderType = doc.getString("orderType") ?: "regular"
                    val totalAmount = doc.getDouble("totalAmount") ?: 0.0
                    val pointsUsed = doc.get("pointsUsed")?.toString() ?: ""
                    val rawItems = doc.get("items") as? List<Map<String, Any>> ?: emptyList()

                    val isRedeem = orderType.lowercase() == "redeem"

                    // Create view from item_order_history.xml
                    val cardView = layoutInflater.inflate(R.layout.item_order_history, llOrderHistoryContainer, false)

                    val tvOrderNumberOH = cardView.findViewById<TextView>(R.id.tvOrderNumberOH)
                    val tvOrderBadgeOH = cardView.findViewById<TextView>(R.id.tvOrderBadgeOH)
                    val tvOrderDateOH = cardView.findViewById<TextView>(R.id.tvOrderDateOH)
                    val tvOrderItemOH = cardView.findViewById<TextView>(R.id.tvOrderItemOH)

                    val shortId = if (orderId.length >= 6) orderId.takeLast(6).uppercase() else orderId.uppercase()
                    tvOrderNumberOH.text = "#$shortId"
                    tvOrderDateOH.text = orderDate

                    if (isRedeem) {
                        val pts = if (pointsUsed.isNotEmpty()) pointsUsed else "0"
                        tvOrderBadgeOH.text = "$pts pts"
                    } else {
                        tvOrderBadgeOH.text = formatPrice(totalAmount)
                    }

                    // Build items summary text
                    if (rawItems.isNotEmpty()) {
                        val firstItem = rawItems.first()
                        val firstName = firstItem["foodName"] as? String ?: "Item"
                        val firstQty = (firstItem["quantity"] as? Long)?.toInt() ?: 1

                        val itemSummary = if (rawItems.size == 1) {
                            "$firstQty × $firstName"
                        } else {
                            "$firstQty × $firstName + ${rawItems.size - 1} more"
                        }
                        tvOrderItemOH.text = itemSummary
                    } else {
                        tvOrderItemOH.text = "Order Items"
                    }

                    // On click: navigate to view_order_details
                    cardView.setOnClickListener {
                        val intent = Intent(this, view_order_details::class.java).apply {
                            putExtra("ORDER_ID", orderId)
                        }
                        startActivity(intent)
                    }

                    llOrderHistoryContainer.addView(cardView)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load order history: ${e.message}", Toast.LENGTH_SHORT).show()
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
