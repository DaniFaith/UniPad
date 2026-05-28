package com.unipad.app.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.database.DatabaseInitializer
import com.unipad.app.databinding.ActivityLoginBinding
import com.unipad.app.utils.ValidationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)

            sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)

            checkAutoLogin()
            setupClickListeners()
            checkAndInitializeDatabase()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndInitializeDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val database = AppDatabase.getDatabase(applicationContext)
                val userDao = database.userDao()
                val existingLandlords = userDao.getAllLandlords()

                if (existingLandlords.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        binding.btnLogin.isEnabled = false
                        binding.btnLogin.text = "Initializing Database..."
                        Toast.makeText(this@LoginActivity, "Setting up UniPad...", Toast.LENGTH_LONG).show()
                    }

                    DatabaseInitializer.initializeDatabase(applicationContext)

                    delay(2000)

                    withContext(Dispatchers.Main) {
                        binding.btnLogin.isEnabled = true
                        binding.btnLogin.text = "Login"
                        Toast.makeText(this@LoginActivity, "✓ Ready!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "Database init error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun checkAutoLogin() {
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
        val userRole = sharedPreferences.getString("userRole", "") ?: ""

        if (isLoggedIn && userRole.isNotEmpty()) {
            Handler(Looper.getMainLooper()).postDelayed({
                navigateBasedOnRole(userRole)
            }, 500)
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            if (!isProcessing) {
                val email = binding.etEmail.text.toString().trim()
                val password = binding.etPassword.text.toString()

                if (validateInputs(email, password)) {
                    performLogin(email, password)
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
        return when {
            email.isEmpty() -> {
                binding.etEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                false
            }
            !ValidationUtils.isValidEmail(email) -> {
                binding.etEmail.error = "Please enter a valid email address"
                binding.etEmail.requestFocus()
                false
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password is required"
                binding.etPassword.requestFocus()
                false
            }
            password.length < 6 -> {
                binding.etPassword.error = "Password must be at least 6 characters"
                binding.etPassword.requestFocus()
                false
            }
            else -> true
        }
    }

    private fun performLogin(email: String, password: String) {
        isProcessing = true
        setLoadingState(true)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val database = AppDatabase.getDatabase(applicationContext)
                val userDao = database.userDao()

                val user = userDao.loginUser(email, password)

                withContext(Dispatchers.Main) {
                    setLoadingState(false)

                    if (user != null) {
                        saveUserSession(user.id, user.fullName, user.email, user.role)

                        Toast.makeText(
                            this@LoginActivity,
                            "Welcome back, ${user.fullName}!",
                            Toast.LENGTH_SHORT
                        ).show()

                        navigateBasedOnRole(user.role)
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Invalid email or password. Please try again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    isProcessing = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    setLoadingState(false)
                    Toast.makeText(
                        this@LoginActivity,
                        "Login failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    isProcessing = false
                }
            }
        }
    }

    private fun saveUserSession(userId: Int, fullName: String, email: String, role: String) {
        sharedPreferences.edit().apply {
            putBoolean("isLoggedIn", true)
            putInt("userId", userId)
            putString("userName", fullName)
            putString("userEmail", email)
            putString("userRole", role)
            putLong("loginTime", System.currentTimeMillis())
            apply()
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        binding.btnLogin.text = if (isLoading) "Logging in..." else "Login"
        binding.etEmail.isEnabled = !isLoading
        binding.etPassword.isEnabled = !isLoading
        binding.tvRegister.isEnabled = !isLoading
    }

    private fun navigateBasedOnRole(role: String) {
        val intent = when (role.uppercase()) {
            "STUDENT" -> Intent(this, MainActivity::class.java)
            "LANDLORD" -> Intent(this, LandlordDashboardActivity::class.java)
            else -> Intent(this, MainActivity::class.java)
        }

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        isProcessing = false
    }
}