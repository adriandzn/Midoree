package com.example.midori

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class menu : AppCompatActivity() {

    private enum class Category { ALL, BEVERAGES, PASTRIES }

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var menuAdapter: MenuAdapter
    private val allMenuList = mutableListOf<MenuItem>()

    private var currentCategory = Category.ALL

    private lateinit var btnAll: Button
    private lateinit var btnBeverages: Button
    private lateinit var btnPastries: Button
    private lateinit var etMenuSearchBar: EditText


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Initialize UI components
        btnAll = findViewById(R.id.btnAll)
        btnBeverages = findViewById(R.id.btnBeverages)
        btnPastries = findViewById(R.id.btnPastries)
        etMenuSearchBar = findViewById(R.id.etMenuSearchBar)

        // Setup RecyclerView
        val recyclerViewMenu = findViewById<RecyclerView>(R.id.recyclerViewMenu)
        recyclerViewMenu.layoutManager = LinearLayoutManager(this)

        menuAdapter = MenuAdapter(
            itemList = emptyList(),
            onItemClick = { item ->
                val intent = Intent(this, order_details::class.java)
                intent.putExtra("menu_item", item)
                startActivity(intent)
            }
        )
        recyclerViewMenu.adapter = menuAdapter

        // Category Filter Button Click Listeners
        btnAll.setOnClickListener {
            currentCategory = Category.ALL
            updateCategoryButtonsUI()
            filterAndDisplayMenu()
        }

        btnBeverages.setOnClickListener {
            currentCategory = Category.BEVERAGES
            updateCategoryButtonsUI()
            filterAndDisplayMenu()
        }

        btnPastries.setOnClickListener {
            currentCategory = Category.PASTRIES
            updateCategoryButtonsUI()
            filterAndDisplayMenu()
        }

        // Live Search Bar Listener
        // Detects changes whenever the user types or deletes text in the search bar
        etMenuSearchBar.addTextChangedListener(object : TextWatcher {

            // Called before the text is changed
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            // Called whenever the text changes, triggering the menu filtering function
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAndDisplayMenu() // Filters the menu items in real-time based on the search input
            }

            // Called after the text has been completely changed
            override fun afterTextChanged(s: Editable?) {}
        })

        // Soft Keyboard Search Action Listener
        etMenuSearchBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filterAndDisplayMenu()
                true
            } else {
                false
            }
        }

        // Initial Category UI Setup
        updateCategoryButtonsUI()

        // Fetch menu items from Firestore collection "menuItems"
        fetchMenuItems()

        // Proceed to Checkout
        val btnViewCartMenu = findViewById<Button>(R.id.btnViewCartMenu)
        btnViewCartMenu.setOnClickListener {
            val intent = Intent(this, checkout::class.java)
            startActivity(intent)
        }
        updateViewCartButton()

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
                // Clear existing full list
                allMenuList.clear()
                // Loops through every document retrieved from Firestore
                for (document in result) {
                    val item = document.toObject(MenuItem::class.java).copy(id = document.id)
                    allMenuList.add(item)
                }
                // Filter and update menu adapter
                filterAndDisplayMenu()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading menu: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterAndDisplayMenu() {
        val searchQuery = etMenuSearchBar.text.toString().trim()

        // 1. Filter by category
        val categoryFilteredList = when (currentCategory) {
            Category.ALL -> {
                // All items: products with category "beverages" displayed first
                val beverages = allMenuList.filter { isBeverage(it) }
                val nonBeverages = allMenuList.filter { !isBeverage(it) }
                beverages + nonBeverages
            }
            Category.BEVERAGES -> {
                allMenuList.filter { isBeverage(it) }
            }
            Category.PASTRIES -> {
                allMenuList.filter { isPastry(it) }
            }
        }

        // 2. Filter by search query (matching foodName)
        val finalFilteredList = if (searchQuery.isNotEmpty()) {
            categoryFilteredList.filter { item ->
                item.foodName.contains(searchQuery, ignoreCase = true)
            }
        } else {
            categoryFilteredList
        }

        // 3. Update adapter
        menuAdapter.updateData(finalFilteredList)
    }

    private fun updateCategoryButtonsUI() {
        val activeColor = ColorStateList.valueOf(Color.parseColor("#FFCAD9"))
        val inactiveColor = ColorStateList.valueOf(Color.parseColor("#FFFFFF"))

        btnAll.backgroundTintList = if (currentCategory == Category.ALL) activeColor else inactiveColor
        btnBeverages.backgroundTintList = if (currentCategory == Category.BEVERAGES) activeColor else inactiveColor
        btnPastries.backgroundTintList = if (currentCategory == Category.PASTRIES) activeColor else inactiveColor
    }

    private fun isBeverage(item: MenuItem): Boolean {
        val cat = item.category.trim().lowercase()
        return cat.contains("beverage")
    }

    private fun isPastry(item: MenuItem): Boolean {
        val cat = item.category.trim().lowercase()
        return cat.contains("pastry")
    }

    override fun onResume() {
        super.onResume()
        updateViewCartButton()
    }

    private fun updateViewCartButton() {
        val btnViewCartMenu = findViewById<Button>(R.id.btnViewCartMenu) ?: return
        val itemCount = CartManager.getItemCount()
        val total = CartManager.getTotalAmount()
        if (itemCount > 0) {
            val formattedTotal = "₱${"%.2f".format(total)}"
            btnViewCartMenu.text = "View Cart ($itemCount item${if (itemCount > 1) "s" else ""}) · $formattedTotal"
        } else {
            btnViewCartMenu.text = "View Cart · ₱0.00"
        }
    }
}
