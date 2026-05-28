package com.unipad.app.fragments

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.activities.BankingDetailsActivity
import com.unipad.app.activities.EditProfileActivity
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.FragmentProfileBinding
import com.unipad.app.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var userRepository: UserRepository
    private var userId: Int = 0
    private var userRole: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)
        userRole = sharedPreferences.getString("userRole", "") ?: ""

        val userDao = AppDatabase.getDatabase(requireContext()).userDao()
        userRepository = UserRepository(userDao)

        // Set person icon color
        binding.ivProfile.setColorFilter(ContextCompat.getColor(requireContext(), android.R.color.white))

        loadUserProfile()
        setupClickListeners()
    }

    private fun loadUserProfile() {
        lifecycleScope.launch {
            try {
                val user = userRepository.getUserById(userId)
                user?.let {
                    binding.tvName.text = it.fullName
                    binding.tvEmail.text = it.email
                    binding.tvPhone.text = it.phone
                    binding.tvRole.text = it.role

                    // Load profile image or use person icon
                    if (!it.profileImage.isNullOrEmpty()) {
                        Glide.with(requireContext())
                            .load(it.profileImage)
                            .placeholder(R.drawable.ic_person)
                            .error(R.drawable.ic_person)
                            .circleCrop()
                            .into(binding.ivProfile)
                    } else {
                        binding.ivProfile.setImageResource(R.drawable.ic_person)
                        binding.ivProfile.setColorFilter(ContextCompat.getColor(requireContext(), android.R.color.white))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Error loading profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupClickListeners() {
        // Edit Profile Button (for both student and landlord)
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        // Banking Details Button (Only for Students)
        if (userRole == "STUDENT") {
            binding.btnBankingDetails.visibility = View.VISIBLE
            binding.btnBankingDetails.setOnClickListener {
                startActivity(Intent(requireContext(), BankingDetailsActivity::class.java))
            }
        } else {
            binding.btnBankingDetails.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}