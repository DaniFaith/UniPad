package com.unipad.app.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityRegisterBinding
import com.unipad.app.entities.User
import com.unipad.app.repository.UserRepository
import com.unipad.app.utils.ValidationUtils
import com.unipad.app.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    private val userViewModel by viewModels<UserViewModel> {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val userDao = AppDatabase.getDatabase(applicationContext).userDao()
                val repository = UserRepository(userDao)
                return UserViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupSpinner() {
        val roles = listOf("STUDENT", "LANDLORD")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRole.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val fullName = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()
            val role = binding.spinnerRole.selectedItem.toString()

            if (!validateInputs(fullName, email, phone, password, confirmPassword)) {
                return@setOnClickListener
            }

            val user = User(
                fullName = fullName,
                email = email,
                password = password,
                phone = phone,
                role = role
            )

            userViewModel.register(user)
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun validateInputs(name: String, email: String, phone: String, password: String, confirmPassword: String): Boolean {
        return when {
            name.isEmpty() -> {
                binding.etName.error = "Full name is required"
                false
            }
            email.isEmpty() -> {
                binding.etEmail.error = "Email is required"
                false
            }
            !ValidationUtils.isValidEmail(email) -> {
                binding.etEmail.error = "Invalid email format"
                false
            }
            phone.isEmpty() -> {
                binding.etPhone.error = "Phone number is required"
                false
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password is required"
                false
            }
            !ValidationUtils.isValidPassword(password) -> {
                binding.etPassword.error = "Password must be at least 6 characters"
                false
            }
            password != confirmPassword -> {
                binding.etConfirmPassword.error = "Passwords do not match"
                false
            }
            else -> true
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            userViewModel.registerResult.collect { result ->
                result?.let {
                    if (it.isSuccess) {
                        Toast.makeText(this@RegisterActivity, "Registration Successful! Please login.", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@RegisterActivity, "Registration failed: ${it.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}