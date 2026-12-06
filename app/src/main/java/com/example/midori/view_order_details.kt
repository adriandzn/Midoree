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

class view_order_details : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_order_details)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Back Button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)
        btnArrow.setOnClickListener {
            finish()
        }

        // Get Order ID from Intent
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""
        if (orderId.isEmpty()) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Load details from Firestore
        loadOrderDetails(orderId)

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
                    startActivity(Intent(this, UserInformation::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadOrderDetails(orderId: String) {
        db.collection("orders").document(orderId).get()
            .addOnSuccessListener { document ->
                if (document == null || !document.exists()) {
                    Toast.makeText(this, "Order details not found", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                // Bind included item_order_history card views
                val tvOrderNumberOH = findViewById<TextView>(R.id.tvOrderNumberOH)
                val tvOrderBadgeOH = findViewById<TextView>(R.id.tvOrderBadgeOH)
                val tvOrderDateOH = findViewById<TextView>(R.id.tvOrderDateOH)
                val tvOrderItemOH = findViewById<TextView>(R.id.tvOrderItemOH)
                val btnViewDetailsOH = findViewById<TextView>(R.id.btnViewDetailsOH)

                // Hide View Details button on the details page itself
                btnViewDetailsOH?.visibility = View.GONE

                val tvItemsSectionTitle = findViewById<TextView>(R.id.tvItemsSectionTitle)
                val llOrderItemsVOD = findViewById<LinearLayout>(R.id.llOrderItemsVOD)

                // Retrieve Firestore document values
                val orderDate = document.getString("orderDate") ?: ""
                val orderType = document.getString("orderType") ?: "regular"
                val totalAmount = document.getDouble("totalAmount") ?: 0.0
                val pointsUsed = document.get("pointsUsed")?.toString() ?: ""
                val rawItems = document.get("items") as? List<Map<String, Any>> ?: emptyList()

                val isRedeem = orderType.lowercase() == "redeem"

                // Populate top order card (repeating item_order_history)
                val shortId = orderId.takeLast(6).uppercase()
                tvOrderNumberOH.text = "#$shortId"
                tvOrderDateOH.text = orderDate

                if (isRedeem) {
                    val pts = if (pointsUsed.isNotEmpty()) pointsUsed else "0"
                    tvOrderBadgeOH.text = "$pts pts"
                } else {
                    tvOrderBadgeOH.text = formatPrice(totalAmount)
                }

                // Build items summary text for top card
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

                // Render list of items for regular orders
                llOrderItemsVOD.removeAllViews()

                if (!isRedeem && rawItems.isNotEmpty()) {
                    tvItemsSectionTitle.visibility = View.VISIBLE
                    llOrderItemsVOD.visibility = View.VISIBLE

                    for (itemMap in rawItems) {
                        val foodName = itemMap["foodName"] as? String ?: "Item"
                        val quantity = (itemMap["quantity"] as? Number)?.toInt() ?: 1
                        val totalPrice = (itemMap["totalPrice"] as? Number)?.toDouble() ?: 0.0
                        val options = itemMap["options"] as? String ?: ""

                        val itemView = layoutInflater.inflate(R.layout.item_order_summary, llOrderItemsVOD, false)
                        val tvItemName = itemView.findViewById<TextView>(R.id.tvItemName)
                        val tvItemPrice = itemView.findViewById<TextView>(R.id.tvItemPrice)
                        val btnDelete = itemView.findViewById<TextView>(R.id.btnDelete)
                        val tvItemOptions = itemView.findViewById<TextView>(R.id.tvItemOptions)

                        tvItemName.text = "$quantity × $foodName"
                        tvItemPrice.text = formatPrice(totalPrice)
                        btnDelete.visibility = View.GONE

                        if (options.isNotEmpty()) {
                            tvItemOptions.text = options
                            tvItemOptions.visibility = View.VISIBLE
                        } else {
                            tvItemOptions.visibility = View.GONE
                        }

                        llOrderItemsVOD.addView(itemView)
                    }
                } else {
                    // Points redemption item details are already shown in the top card
                    tvItemsSectionTitle.visibility = View.GONE
                    llOrderItemsVOD.visibility = View.GONE
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load order: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatPrice(price: Double): String {
        return "₱${"%.2f".format(price)}"
    }
}
