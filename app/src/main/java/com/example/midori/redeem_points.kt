package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Configurable points cost for redeemable items (Pastries only)
object RedeemPointsConfig {
    var BUTTER_CROISSANT = 129
    var WHITE_CHOCOLATE_MATCHA_COOKIE = 99
    var CHOCOLATE_CHUNK_COOKIE = 99
    var DUBAI_MOCHI = 119
    var MATCHA_BASQUE_CHEESECAKE = 189
    var PISTACHIO_MATCHA_TIRAMISU = 219
}

class redeem_points : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var currentPoints = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_redeem_points)

        // Checks if an authenticated user is logged in
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Bind item points TextViews
        val tvButterCroissantPoints = findViewById<TextView>(R.id.tvButterCroissantPoints)
        val tvWhiteChocoMatchaCookiePoints = findViewById<TextView>(R.id.tvWhiteChocoMatchaCookiePoints)
        val tvChocolateChunkCookiePoints = findViewById<TextView>(R.id.tvChocolateChunkCookiePoints)
        val tvDubaiMochiPoints = findViewById<TextView>(R.id.tvDubaiMochiPoints)
        val tvMatchaBasqueCheesecakePoints = findViewById<TextView>(R.id.tvMatchaBasqueCheesecakePoints)
        val tvPistachioMatchaTiramisuPoints = findViewById<TextView>(R.id.tvPistachioMatchaTiramisuPoints)

        // Populate item points from Kotlin configuration
        tvButterCroissantPoints.text = "${RedeemPointsConfig.BUTTER_CROISSANT} points"
        tvWhiteChocoMatchaCookiePoints.text = "${RedeemPointsConfig.WHITE_CHOCOLATE_MATCHA_COOKIE} points"
        tvChocolateChunkCookiePoints.text = "${RedeemPointsConfig.CHOCOLATE_CHUNK_COOKIE} points"
        tvDubaiMochiPoints.text = "${RedeemPointsConfig.DUBAI_MOCHI} points"
        tvMatchaBasqueCheesecakePoints.text = "${RedeemPointsConfig.MATCHA_BASQUE_CHEESECAKE} points"
        tvPistachioMatchaTiramisuPoints.text = "${RedeemPointsConfig.PISTACHIO_MATCHA_TIRAMISU} points"

        // Load points from Firestore
        loadUserPoints()

        // Setup card click listeners to redirect to redeem_item
        val cardButterCroissant = findViewById<LinearLayout>(R.id.cardButterCroissant)
        val cardMatchaCookie = findViewById<LinearLayout>(R.id.cardMatchaCookie)
        val cardChocolateChunkCookie = findViewById<LinearLayout>(R.id.cardChocolateChunkCookie)
        val cardDubaiMochi = findViewById<LinearLayout>(R.id.cardDubaiMochi)
        val cardMatchaBasqueCheesecake = findViewById<LinearLayout>(R.id.cardMatchaBasqueCheesecake)
        val cardPistachioMatchaTiramisu = findViewById<LinearLayout>(R.id.cardPistachioMatchaTiramisu)

        cardButterCroissant.setOnClickListener {
            openRedeemItem("Butter Croissant", "butter_croissant", RedeemPointsConfig.BUTTER_CROISSANT)
        }

        cardMatchaCookie.setOnClickListener {
            openRedeemItem("White Chocolate Matcha Cookie", "white_chocolate_matcha_cookie", RedeemPointsConfig.WHITE_CHOCOLATE_MATCHA_COOKIE)
        }

        cardChocolateChunkCookie.setOnClickListener {
            openRedeemItem("Chocolate Chunk Cookie", "chocolate_chunk_cookie", RedeemPointsConfig.CHOCOLATE_CHUNK_COOKIE)
        }

        cardDubaiMochi.setOnClickListener {
            openRedeemItem("Dubai Mochi", "dubai_mochi", RedeemPointsConfig.DUBAI_MOCHI)
        }

        cardMatchaBasqueCheesecake.setOnClickListener {
            openRedeemItem("Matcha Basque Cheesecake", "matcha_basque_cheesecake", RedeemPointsConfig.MATCHA_BASQUE_CHEESECAKE)
        }

        cardPistachioMatchaTiramisu.setOnClickListener {
            openRedeemItem("Pistachio Matcha Tiramisu", "pistachio_matcha_tiramisu", RedeemPointsConfig.PISTACHIO_MATCHA_TIRAMISU)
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

    override fun onResume() {
        super.onResume()
        loadUserPoints()
    }

    private fun loadUserPoints() {
        val currentUser = auth.currentUser ?: return
        val tvAvailablePoints = findViewById<TextView>(R.id.tvAvailablePoints)

        db.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val points = document.getLong("pointsBalance")?.toInt() ?: 0
                    currentPoints = points
                    tvAvailablePoints.text = "$points Points"
                }
            }
    }

    private fun openRedeemItem(itemName: String, itemImage: String, pointsCost: Int) {
        val intent = Intent(this, redeem_item::class.java).apply {
            putExtra("item_name", itemName)
            putExtra("item_image", itemImage)
            putExtra("points_cost", pointsCost)
            putExtra("user_points", currentPoints)
        }
        startActivity(intent)
    }
}
