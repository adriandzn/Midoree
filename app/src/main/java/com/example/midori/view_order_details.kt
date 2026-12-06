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

                val tvOrderNumberVOD = findViewById<TextView>(R.id.tvOrderNumberVOD)
                val tvOrderTypeVOD = findViewById<TextView>(R.id.tvOrderTypeVOD)
                val tvOrderDateVOD = findViewById<TextView>(R.id.tvOrderDateVOD)
                val tvPaymentMethodVOD = findViewById<TextView>(R.id.tvPaymentMethodVOD)

                val tvTotalLabelVOD = findViewById<TextView>(R.id.tvTotalLabelVOD)
                val tvTotalValueVOD = findViewById<TextView>(R.id.tvTotalValueVOD)
                val llPointsRowVOD = findViewById<LinearLayout>(R.id.llPointsRowVOD)
                val tvPointsLabelVOD = findViewById<TextView>(R.id.tvPointsLabelVOD)
                val tvPointsValueVOD = findViewById<TextView>(R.id.tvPointsValueVOD)
                val llOrderItemsVOD = findViewById<LinearLayout>(R.id.llOrderItemsVOD)

                // Retrieve Firestore document values
                val orderDate = document.getString("orderDate") ?: ""
                val orderType = document.getString("orderType") ?: "regular"
                val paymentMethod = document.getString("paymentMethod") ?: ""
                val totalAmount = document.getDouble("totalAmount") ?: 0.0
                val pointsEarned = document.getLong("pointsEarned")?.toInt() ?: 0
                val pointsUsed = document.get("pointsUsed")?.toString() ?: "0"

                // Display order number and date
                val shortId = orderId.takeLast(6).uppercase()
                tvOrderNumberVOD.text = "#$shortId"
                tvOrderDateVOD.text = orderDate

                val isRedeem = orderType.lowercase() == "redeem"

                // Display details based on order type
                if (isRedeem) {
                    tvOrderTypeVOD.text = "Points Redemption"
                    tvPaymentMethodVOD.visibility = View.GONE

                    tvTotalLabelVOD.text = "Points Used"
                    val pts = if (pointsUsed.isNotEmpty()) pointsUsed else "0"
                    tvTotalValueVOD.text = "$pts pts"

                    llPointsRowVOD.visibility = View.GONE
                } else {
                    tvOrderTypeVOD.text = "Regular Order"
                    tvPaymentMethodVOD.text = "Payment: $paymentMethod"
                    tvPaymentMethodVOD.visibility = View.VISIBLE

                    tvTotalLabelVOD.text = "Total Paid"
                    tvTotalValueVOD.text = formatPrice(totalAmount)

                    if (pointsEarned > 0) {
                        tvPointsLabelVOD.text = "Points Earned"
                        tvPointsValueVOD.text = "+$pointsEarned pts"
                        llPointsRowVOD.visibility = View.VISIBLE
                    } else {
                        llPointsRowVOD.visibility = View.GONE
                    }
                }

                // Render list of items
                llOrderItemsVOD.removeAllViews()
                val rawItems = document.get("items") as? List<Map<String, Any>> ?: emptyList()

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
                    tvItemPrice.text = if (isRedeem) "Free" else formatPrice(totalPrice)
                    btnDelete.visibility = View.GONE

                    if (options.isNotEmpty()) {
                        tvItemOptions.text = options
                        tvItemOptions.visibility = View.VISIBLE
                    } else {
                        tvItemOptions.visibility = View.GONE
                    }

                    llOrderItemsVOD.addView(itemView)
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
