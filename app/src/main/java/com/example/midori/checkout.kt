package com.example.midori

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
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
            val emptyTv = TextView(this).apply {
                text = "Your bag is currently empty."
                setTextColor(Color.WHITE)
                textSize = 15f
                setPadding(dpToPx(20), dpToPx(12), dpToPx(20), dpToPx(12))
            }
            llOrderItemsContainer.addView(emptyTv)
            tvTotal.text = "₱0.00"
            btnPlaceOrder.text = "Place order · ₱0.00"
            return
        }

        // When cart has items
        for ((index, item) in items.withIndex()) {
            // Container for item name + price + delete button
            val itemRowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(dpToPx(20), dpToPx(12), dpToPx(20), 0)
                }
            }

            val tvItemName = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                )
                text = "${item.quantity} × ${item.foodName}"
                setTextColor(Color.WHITE)
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
            }

            val tvItemPrice = TextView(this).apply {
                text = formatPrice(item.totalPrice)
                setTextColor(Color.WHITE)
                textSize = 16f
            }

            // Functional delete item from cart
            val btnDelete = TextView(this).apply {
                text = "✕"
                setTextColor(Color.parseColor("#FFCAD9"))
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setPadding(dpToPx(12), 0, 0, 0)
                setOnClickListener {
                    CartManager.removeItemAt(index)
                    displayOrderSummary()
                }
            }

            itemRowLayout.addView(tvItemName)
            itemRowLayout.addView(tvItemPrice)
            itemRowLayout.addView(btnDelete)
            llOrderItemsContainer.addView(itemRowLayout)

            // Options summary description text
            val optionsSummary = item.getOptionsSummary()
            if (optionsSummary.isNotEmpty()) {
                val tvOptions = TextView(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(dpToPx(20), dpToPx(4), dpToPx(20), 0)
                    }
                    text = optionsSummary
                    setTextColor(Color.parseColor("#FFCAD9"))
                    textSize = 13f
                }
                llOrderItemsContainer.addView(tvOptions)
            }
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


    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }
}