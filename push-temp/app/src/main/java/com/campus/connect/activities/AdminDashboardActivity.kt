package com.campus.connect.activities

import android.content.Intent
import com.campus.connect.data.AuthRepository
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campus.connect.databinding.ActivityAdminDashboardBinding

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonAddEvent.setOnClickListener {
            startActivity(Intent(this, AddEventActivity::class.java))
        }

        binding.buttonPostAnnouncement.setOnClickListener {
            Toast.makeText(this, "Feature coming soon", Toast.LENGTH_SHORT).show()
            // Implement Add Announcement Activity similarly to Add Event
        }

        binding.buttonUpdateTransport.setOnClickListener {
            Toast.makeText(this, "Feature coming soon", Toast.LENGTH_SHORT).show()
        }

        binding.buttonVerificationCenter.setOnClickListener {
            startActivity(Intent(this, AdminVerificationActivity::class.java))
        }

        binding.buttonLogout.setOnClickListener {
            val authRepository = AuthRepository()
            authRepository.logout()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
        }

    }
}
