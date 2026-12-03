package com.example.midori

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    // Initialize Firebase Authentication
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etEmailInput = findViewById<EditText>(R.id.etEmailInput)
        val etPasswdInput = findViewById<EditText>(R.id.etPasswdInput)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnCreateAcc = findViewById<Button>(R.id.btnCreateAcc)

        btnLogin.setOnClickListener {

            val email = etEmailInput.text.toString().trim()
            val password = etPasswdInput.text.toString()

            // Check if fields are empty
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please enter email and password",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                // Authenticate user through Firebase
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(
                                this,
                                "Login Successful!",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(this, UserInformation::class.java)
                            startActivity(intent)

                            finish()
                        } else {
                            val exception = task.exception
                            val message = exception?.message ?: "Login failed"
                            val userFriendlyMessage = if (message.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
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

        // Register Account
        btnCreateAcc.setOnClickListener {
            val intent = Intent(this, Register::class.java)
            startActivity(intent)
            finish()
        }

    }
}