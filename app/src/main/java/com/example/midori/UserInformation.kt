package com.example.midori

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Calendar

class UserInformation : AppCompatActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_information)

        val tvUserTitle = findViewById<TextView>(R.id.tvUserTitle)
        val tvFirstName = findViewById<TextView>(R.id.tvFirstName)
        val tvLastName = findViewById<TextView>(R.id.tvLastName)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvBirthday = findViewById<TextView>(R.id.tvDateOfBirth)
        val tvTelephone = findViewById<TextView>(R.id.tvNumber)

        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnLogoutUI = findViewById<Button>(R.id.btnLogOutUI)

        // Checks if an authenticated user is logged in
        if (auth.currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val user = auth.currentUser

        // Retrieve user information
        tvEmail.text = user?.email
        loadUserInfo(tvFirstName, tvLastName, tvBirthday, tvTelephone, tvUserTitle)

        // Edit user information
        btnEdit.setOnClickListener {
            showEditDialog(tvFirstName, tvLastName, tvBirthday, tvTelephone, tvUserTitle)
        }

        // Log out user account
        btnLogoutUI.setOnClickListener {
            showLogoutDialog()
        }

        // Delete user account
        btnDelete.setOnClickListener {
            showDeleteDialog()
        }


        // Order History
        val btnViewOrderHistory = findViewById<Button>(R.id.btnViewOrderHistory)
        btnViewOrderHistory.setOnClickListener {
            startActivity(Intent(this, order_history::class.java))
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

                R.id.nav_profile -> true

                else -> false
            }
        }

    }


    // Retrieve user information from Firestore
    private fun loadUserInfo(
        tvFirstName: TextView,
        tvLastName: TextView,
        tvBirthday: TextView,
        tvTelephone: TextView,
        tvUserTitle: TextView
    ) {

        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->

                if (document.exists()) {
                    val firstName = document.getString("firstName") ?: ""
                    val lastName = document.getString("lastName") ?: ""
                    tvFirstName.text = firstName
                    tvLastName.text = lastName
                    tvBirthday.text = document.getString("birthday") ?: ""
                    tvTelephone.text = document.getString("telephoneNumber") ?: ""
                    tvUserTitle.text = "Hi, $firstName $lastName"
                } else {
                    Toast.makeText(this, "User information not found", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Display custom editing dialog
    private fun showEditDialog(
        tvFirstName: TextView,
        tvLastName: TextView,
        tvBirthday: TextView,
        tvTelephone: TextView,
        tvUserTitle: TextView
    ) {

        // Create dialog
        val dialog = Dialog(this)

        // Load XML layout
        dialog.setContentView(R.layout.dialog_edit_user)

        // Connect dialog components
        val etFirstName = dialog.findViewById<EditText>(R.id.etFirstName)
        val etLastName = dialog.findViewById<EditText>(R.id.etLastName)
        val etBirthday = dialog.findViewById<EditText>(R.id.etBirthday)
        val etTelephone = dialog.findViewById<EditText>(R.id.etTelephone)

        val btnSave = dialog.findViewById<Button>(R.id.btnSave)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)

        // Display current user information
        etFirstName.setText(tvFirstName.text.toString())
        etLastName.setText(tvLastName.text.toString())
        etBirthday.setText(tvBirthday.text.toString())
        etTelephone.setText(tvTelephone.text.toString())

        // Show DatePickerDialog when tapping Date of Birth input field
        etBirthday.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                this,
                R.style.CustomDatePickerDialogTheme,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val formattedDate = SimpleDateFormat("MMMM d, yyyy").format(selectedCalendar.time)
                    etBirthday.setText(formattedDate)
                },
                year,
                month,
                day
            )
            datePickerDialog.show()
        }

        btnSave.setOnClickListener {

            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val birthday = etBirthday.text.toString().trim()
            val telephone = etTelephone.text.toString().trim()

            // Store updated information
            val userData = hashMapOf<String, Any>(
                "firstName" to firstName,
                "lastName" to lastName,
                "birthday" to birthday,
                "telephoneNumber" to telephone
            )

            val userId = auth.currentUser?.uid ?: return@setOnClickListener

            // Update Firestore
            db.collection("users")
                .document(userId)
                .update(userData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Information updated!", Toast.LENGTH_SHORT).show()
                    loadUserInfo(tvFirstName, tvLastName, tvBirthday, tvTelephone, tvUserTitle)
                    dialog.dismiss()
                }
        }

        // Cancel button
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Display dialog
        dialog.show()
    }


    // Display custom delete confirmation dialog
    private fun showDeleteDialog() {

        // Create dialog
        val dialog = Dialog(this)

        // Load XML layout
        dialog.setContentView(R.layout.dialog_delete_user)

        val btnConfirm = dialog.findViewById<Button>(R.id.btnConfirmDelete)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancelDelete)

        // Confirm deletion
        btnConfirm.setOnClickListener {

            val user = auth.currentUser ?: return@setOnClickListener

            // Delete Firestore document
            db.collection("users").document(user.uid)
                .delete()
                .addOnSuccessListener {

                    // Delete Firebase Authentication account
                    user.delete()
                        .addOnSuccessListener {
                            Toast.makeText(this, "Account deleted!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }


    // Display custom logout confirmation dialog
    private fun showLogoutDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_logout)

        val btnConfirm = dialog.findViewById<Button>(R.id.btnConfirmLogout)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancelLogout)

        btnConfirm.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

}