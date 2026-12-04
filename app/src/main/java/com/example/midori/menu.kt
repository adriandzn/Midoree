package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class menu : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var menuAdapter: MenuAdapter
    private val menuList = mutableListOf<MenuItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Setup RecyclerView
        val recyclerViewMenu = findViewById<RecyclerView>(R.id.recyclerViewMenu)
        recyclerViewMenu.layoutManager = LinearLayoutManager(this)

        menuAdapter = MenuAdapter(
            itemList = menuList,
            onItemClick = { item ->
                val intent = Intent(this, order_details::class.java)
                intent.putExtra("menu_item", item)
                startActivity(intent)
            }
        )
        recyclerViewMenu.adapter = menuAdapter

        // Fetch menu items from Firestore collection "menuItems"
        fetchMenuItems()

        // Proceed to Checkout
        val btnViewBagMenu = findViewById<Button>(R.id.btnViewBagMenu)
        btnViewBagMenu.setOnClickListener {
            val intent = Intent(this, checkout::class.java)
            startActivity(intent)
        }

        // Nav Bar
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

    // Retrieve menuItems collection from Firestore
    private fun fetchMenuItems() {
        db.collection("menuItems")
            .get()
            .addOnSuccessListener { result ->
                // Clear the existing list
                menuList.clear()
                // Loops through every document retrieved from Firestore
                for (document in result) {
                    val item = document.toObject(MenuItem::class.java).copy(id = document.id)
                    menuList.add(item)
                }
                menuAdapter.updateData(menuList)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading menu: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
