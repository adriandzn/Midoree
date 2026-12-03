package com.example.midori

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ImageButton
import com.google.android.material.bottomnavigation.BottomNavigationView

class order_history : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)


        // Back Button
        val btnArrow = findViewById<ImageButton>(R.id.btnArrow)

        btnArrow.setOnClickListener {
            startActivity(Intent(this, UserInformation::class.java))
            finish()
        }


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
}