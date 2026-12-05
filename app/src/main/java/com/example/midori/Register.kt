package com.example.midori

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar

class Register : AppCompatActivity() {
    // Initialize Firebase Authentication
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etFirstName = findViewById<EditText>(R.id.etFirstNameInput)
        val etLastName = findViewById<EditText>(R.id.etLastNameInput)
        val etBirthday = findViewById<EditText>(R.id.etBirthdayInputRg)
        val etTelephone = findViewById<EditText>(R.id.etPhoneNumberInputRg)

        val etEmailInputRg = findViewById<EditText>(R.id.etEmailInputRg)
        val etPasswdInputRg = findViewById<EditText>(R.id.etPasswdInputRg)
        val etPasswdInputConfirm = findViewById<EditText>(R.id.etPasswdInputConfirm)
        val btnCreateAccRg = findViewById<Button>(R.id.btnCreateAccRg)
        val btnLoginRg = findViewById<ImageButton>(R.id.btnArrow)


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


        // Create Account
        btnCreateAccRg.setOnClickListener {
            val firstName = etFirstName.text.toString().trim()
            val lastName = etLastName.text.toString().trim()
            val birthday = etBirthday.text.toString().trim()
            val telephone = etTelephone.text.toString().trim()
            val email = etEmailInputRg.text.toString().trim()
            val password = etPasswdInputRg.text.toString()
            val confirmPassword = etPasswdInputConfirm.text.toString()

            // Check if fields are empty
            if (
                firstName.isEmpty() ||
                lastName.isEmpty() ||
                birthday.isEmpty() ||
                telephone.isEmpty() ||
                email.isEmpty() ||
                password.isEmpty() ||
                confirmPassword.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Check if passwords match
            else if (password != confirmPassword) {

                Toast.makeText(
                    this,
                    "Passwords do not match",
                    Toast.LENGTH_SHORT
                ).show()

            }

            // Check password length
            else if (password.length < 8) {

                Toast.makeText(
                    this,
                    "Password must be at least 8 characters",
                    Toast.LENGTH_SHORT
                ).show()

            }

            else {

                // Create Firebase account
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->

                        if (task.isSuccessful) {

                            // Get the newly created user's UID
                            val user = auth.currentUser
                            if (user != null) {

                                val userData = hashMapOf(
                                    "firstName" to firstName,
                                    "lastName" to lastName,
                                    "birthday" to birthday,
                                    "telephoneNumber" to telephone,
                                    "pointsBalance" to 0
                                )

                                // Save user information to Firestore
                                db.collection("users")
                                    .document(user.uid)
                                    .set(userData)
                                    .addOnSuccessListener {
                                        Toast.makeText(
                                            this,
                                            "Registration Successful!",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        startActivity(Intent(this, MainActivity::class.java))
                                        finish()
                                    }
                                    .addOnFailureListener { exception ->
                                        Toast.makeText(
                                            this,
                                            "Account created, but profile saving failed: ${exception.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }

                            } else {
                                val exception = task.exception
                                val message = exception?.message ?: "Registration failed"
                                val userFriendlyMessage = if (message.contains(
                                        "CONFIGURATION_NOT_FOUND",
                                        ignoreCase = true
                                    )
                                ) {
                                    "Email/Password sign-in is not enabled in Firebase Console. Please enable it in Authentication > Sign-in method."
                                } else {
                                    message
                                }
                                Toast.makeText(
                                    this,
                                    userFriendlyMessage,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
            }
        }

        // Go Back to Login
        btnLoginRg.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

    }
}