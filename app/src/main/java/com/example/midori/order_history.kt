package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class order_history : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var orderAdapter: OrderHistoryAdapter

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

        // Setup RecyclerView
        val recyclerViewOrderHistory = findViewById<RecyclerView>(R.id.recyclerViewOrderHistory)
        recyclerViewOrderHistory.layoutManager = LinearLayoutManager(this)

        orderAdapter = OrderHistoryAdapter(
            orderList = emptyList(),
            onItemClick = { orderId ->
                val intent = Intent(this, view_order_details::class.java)
                intent.putExtra("ORDER_ID", orderId)
                startActivity(intent)
            }
        )
        recyclerViewOrderHistory.adapter = orderAdapter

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
        val recyclerViewOrderHistory = findViewById<RecyclerView>(R.id.recyclerViewOrderHistory)

        db.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                // Display message when order history is empty
                if (result.isEmpty) {
                    tvNoOrders.visibility = View.VISIBLE
                    recyclerViewOrderHistory.visibility = View.GONE
                    orderAdapter.updateData(emptyList())
                    return@addOnSuccessListener
                } else {
                    tvNoOrders.visibility = View.GONE
                    recyclerViewOrderHistory.visibility = View.VISIBLE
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

                // Build list of OrderHistoryItem objects
                val orderItems = sortedDocs.map { doc ->
                    OrderHistoryItem(
                        orderId = doc.id,
                        orderDate = doc.getString("orderDate") ?: "",
                        orderType = doc.getString("orderType") ?: "regular",
                        totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                        pointsUsed = doc.get("pointsUsed")?.toString() ?: "",
                        items = (doc.get("items") as? List<Map<String, Any>>) ?: emptyList()
                    )
                }

                // Update RecyclerView adapter
                orderAdapter.updateData(orderItems)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load order history: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
