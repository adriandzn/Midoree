package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class order_details : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_details)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Back button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)
        btnArrow.setOnClickListener {
            finish()
        }

        // Get passed MenuItem details
        val menuItem = intent.getSerializableExtra("menu_item") as? MenuItem
        if (menuItem != null) {
            val tvProductNameOD = findViewById<TextView>(R.id.tvProductNameOD)
            val tvProductPriceOD = findViewById<TextView>(R.id.tvProductPriceOD)
            val ivProductPhotoOD = findViewById<ImageView>(R.id.ivProductPhotoOD)
            val btnAddBagMenu = findViewById<Button>(R.id.btnAddBagMenu)

            tvProductNameOD.text = menuItem.foodName

            val price = menuItem.priceAsDouble
            val priceStr = if (price % 1.0 == 0.0) {
                "₱ ${price.toInt()}.00"
            } else {
                "₱ $price"
            }
            tvProductPriceOD.text = priceStr
            btnAddBagMenu.text = "Add to Bag · $priceStr"

            val imageResId = resources.getIdentifier(menuItem.image, "drawable", packageName)
            if (imageResId != 0) {
                ivProductPhotoOD.setImageResource(imageResId)
            } else {
                ivProductPhotoOD.setImageResource(R.drawable.matcha_latte)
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
