package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.view.View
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

    private fun loadOrderHistory(userId: String) {
        val tvNoOrders = findViewById<TextView>(R.id.tvNoOrders)
        val llOrderHistoryContainer = findViewById<LinearLayout>(R.id.llOrderHistoryContainer)

        db.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                llOrderHistoryContainer.removeAllViews()

                // Display message when order history is empty
                if (result.isEmpty) {
                    tvNoOrders.visibility = View.VISIBLE
                    return@addOnSuccessListener
                } else {
                    tvNoOrders.visibility = View.GONE
                }

                // Sort orders so the latest orders come first
                val dateFormat = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault())

                val sortedDocs = result.documents.sortedByDescending { doc ->
                    val dateStr = doc.getString("orderDate") ?: ""
                    // Converts the text string into a Date object
                    val date = try { dateFormat.parse(dateStr) } catch (_: Exception) { null }
                    // Gets the date in milliseconds
                    date?.time ?: 0L
                }

                // Display order history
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
                    val btnViewDetailsOH = cardView.findViewById<TextView>(R.id.btnViewDetailsOH)

                    val shortId = orderId.takeLast(6).uppercase()
                    tvOrderNumberOH.text = "#$shortId"
                    tvOrderDateOH.text = orderDate

                    // Build items summary text
                    if (rawItems.isNotEmpty()) {
                        val firstItem = rawItems.first()
                        val firstName = firstItem["foodName"] as? String ?: "Item"
                        val firstQty = (firstItem["quantity"] as? Number)?.toInt() ?: 1

                        val itemSummary = if (rawItems.size == 1) {
                            "$firstQty × $firstName"
                        } else {
                            "$firstQty × $firstName + ${rawItems.size - 1} more"
                        }
                        tvOrderItemOH.text = itemSummary
                    } else {
                        tvOrderItemOH.text = "Order Items"
                    }

                    if (isRedeem) {
                        val pts = if (pointsUsed.isNotEmpty()) pointsUsed else "0"
                        tvOrderBadgeOH.text = "$pts pts"

                        // Redeem orders cannot be viewed in full details
                        btnViewDetailsOH.visibility = View.GONE
                        cardView.setOnClickListener(null)
                        cardView.isClickable = false
                    } else {
                        tvOrderBadgeOH.text = formatPrice(totalAmount)

                        // Regular orders can be viewed in full details
                        btnViewDetailsOH.visibility = View.VISIBLE

                        val openDetails = {
                            val intent = Intent(this, view_order_details::class.java)
                            intent.putExtra("ORDER_ID", orderId)
                            startActivity(intent)
                        }

                        cardView.setOnClickListener { openDetails() }
                        btnViewDetailsOH.setOnClickListener { openDetails() }
                    }

                    llOrderHistoryContainer.addView(cardView)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load order history: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatPrice(price: Double): String {
        return "₱${"%.2f".format(price)}"
    }
}
