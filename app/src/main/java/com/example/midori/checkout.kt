package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class checkout : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var selectedPaymentMethod: String = "Online Wallet"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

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

        // Bind Payment UI
        val rbOnlineWallet = findViewById<RadioButton>(R.id.rbOnlineWallet)
        val rbCardPayment = findViewById<RadioButton>(R.id.rbCardPayment)
        val llOnlineWalletContainer = findViewById<LinearLayout>(R.id.llOnlineWalletContainer)
        val llCardPaymentContainer = findViewById<LinearLayout>(R.id.llCardPaymentContainer)


        // PAYMENT METHOD
            // Default selection
            rbOnlineWallet.isChecked = true
            rbCardPayment.isChecked = false
            selectedPaymentMethod = "Online Wallet"

            // Online Wallet
                llOnlineWalletContainer.setOnClickListener {
                    rbOnlineWallet.isChecked = true
                    rbCardPayment.isChecked = false
                    selectedPaymentMethod = "Online Wallet"
                }
                rbOnlineWallet.setOnClickListener {
                    rbOnlineWallet.isChecked = true
                    rbCardPayment.isChecked = false
                    selectedPaymentMethod = "Online Wallet"
                }

            // Card Payment
                llCardPaymentContainer.setOnClickListener {
                    rbOnlineWallet.isChecked = false
                    rbCardPayment.isChecked = true
                    selectedPaymentMethod = "Card"
                }
                rbCardPayment.setOnClickListener {
                    rbOnlineWallet.isChecked = false
                    rbCardPayment.isChecked = true
                    selectedPaymentMethod = "Card"
                }


        // Populate Order Summary
        displayOrderSummary()


        // PLACE ORDER
        val btnPlaceOrder = findViewById<Button>(R.id.btnPlaceOrder)
        btnPlaceOrder.setOnClickListener {
            // Retrieve cart items
            val items = CartManager.getItems()

            // Check if bag is empty
            if (items.isEmpty()) {
                Toast.makeText(this, "Your bag is empty!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check if user is authenticated before placing order
            val userId = auth.currentUser?.uid
            if (userId == null) {
                Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Disable place order button while order is processing
            btnPlaceOrder.isEnabled = false


            // Calculate total amount
            val totalAmount = CartManager.getTotalAmount()
            // Calculate points earned: every 10 pesos = 1 pt
            val pointsEarned = (totalAmount / 10).toInt()
            // Generate the order date
            val orderDate = SimpleDateFormat("MMMM d, yyyy, h:mm a", Locale.getDefault()).format(Date())


            // Prepare itemsList, which will be stored in Firestore
            val itemsList = items.map { item ->
                hashMapOf(
                    "foodName" to item.foodName,
                    "quantity" to item.quantity,
                    "unitPrice" to item.unitPrice,
                    "totalPrice" to item.totalPrice,
                    "options" to item.getOptionsSummary(),
                    "size" to item.size,
                    "sugarLevel" to item.sugarLevel,
                    "iceLevel" to item.iceLevel,
                    "milkOption" to item.milkOption,
                    "addOns" to item.addOns
                )
            }

            // Save the order in Firestore "orders" collection
            val orderData = hashMapOf(
                "userId" to userId,
                "orderDate" to orderDate,
                "timestamp" to System.currentTimeMillis(),
                "items" to itemsList,
                "totalAmount" to totalAmount,
                "paymentMethod" to selectedPaymentMethod,
                "pointsEarned" to pointsEarned,
                "orderType" to "regular",
                "pointsUsed" to ""
            )

            db.collection("orders")
                .add(orderData)
                .addOnSuccessListener { documentReference ->
                    val orderId = documentReference.id

                    // Update user points balance in Firestore
                    db.collection("users")
                        .document(userId)
                        .update("pointsBalance", FieldValue.increment(pointsEarned.toLong()))
                        .addOnCompleteListener {
                            // Clear cart and navigate to confirmation screen
                            val intent = Intent(this, confirmation::class.java).apply {
                                putExtra("ORDER_ID", orderId)
                                putExtra("TOTAL_AMOUNT", totalAmount)
                                putExtra("PAYMENT_METHOD", selectedPaymentMethod)
                                putExtra("POINTS_EARNED", pointsEarned)
                            }
                            CartManager.clearCart()
                            startActivity(intent)
                            finish()
                        }
                }
                .addOnFailureListener { exception ->
                    btnPlaceOrder.isEnabled = true
                    Toast.makeText(this, "Failed to place order: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }


        // NavBar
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


    // Display summary of each item
    private fun displayOrderSummary() {
        val llOrderItemsContainer = findViewById<LinearLayout>(R.id.llOrderItemsContainer)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val btnPlaceOrder = findViewById<Button>(R.id.btnPlaceOrder)

        // Clear existing items first
        llOrderItemsContainer.removeAllViews()

        // Retrieve cart items from CartManager
        val items = CartManager.getItems()

        // When cart is empty
        if (items.isEmpty()) {
            val emptyView = layoutInflater.inflate(R.layout.item_empty_cart, llOrderItemsContainer, false)
            llOrderItemsContainer.addView(emptyView)
            tvTotal.text = "₱0.00"
            btnPlaceOrder.text = "Place order · ₱0.00"
            return
        }

        // When cart has items
        for ((index, item) in items.withIndex()) {
            val itemView = layoutInflater.inflate(R.layout.item_order_summary, llOrderItemsContainer, false)

            val tvItemName = itemView.findViewById<TextView>(R.id.tvItemName)
            val tvItemPrice = itemView.findViewById<TextView>(R.id.tvItemPrice)
            val btnDelete = itemView.findViewById<TextView>(R.id.btnDelete)
            val tvItemOptions = itemView.findViewById<TextView>(R.id.tvItemOptions)

            tvItemName.text = "${item.quantity} × ${item.foodName}"
            tvItemPrice.text = formatPrice(item.totalPrice)

            val optionsSummary = item.getOptionsSummary()
            if (optionsSummary.isNotEmpty()) {
                tvItemOptions.text = optionsSummary
                tvItemOptions.visibility = View.VISIBLE
            } else {
                tvItemOptions.visibility = View.GONE
            }

            btnDelete.setOnClickListener {
                CartManager.removeItemAt(index)
                displayOrderSummary()
            }

            llOrderItemsContainer.addView(itemView)
        }

        val totalAmount = CartManager.getTotalAmount()
        val formattedTotal = formatPrice(totalAmount)
        tvTotal.text = formattedTotal
        btnPlaceOrder.text = "Place order · $formattedTotal"
    }


    // Format Price
    private fun formatPrice(price: Double): String {
        return if (price % 1.0 == 0.0) {
            "₱${price.toInt()}.00"
        } else {
            "₱${"%.2f".format(price)}"
        }
    }
}