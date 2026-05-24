package com.campus.connect.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campus.connect.databinding.ActivityLoginBinding
import com.campus.connect.data.AuthRepository
import com.campus.connect.models.User

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val authRepository = AuthRepository()

        // Check if user is already logged in
        if (authRepository.getCurrentUser() != null) {
            checkUserRoleAndNavigate()
            return
        }

        // Background Animations
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivCircleTop, 3000, 20f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivCircleBottom, 4000, -25f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivBubble1, 2500, 15f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivBubble2, 3500, -15f)
        
        binding.ivCircleTop.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivCircleBottom.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivBubble1.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivBubble2.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }

        // Google Sign In (Placeholder)
        binding.buttonGoogle.setOnClickListener {
             Toast.makeText(this, "Google Sign-In Clicked", Toast.LENGTH_SHORT).show()
        }



        binding.buttonLogin.setOnClickListener {
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            authRepository.login(email, password) { success, message ->
                if (success) {
                    checkUserRoleAndNavigate()
                } else {
                    Toast.makeText(this, message ?: "Login Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.textRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun checkUserRoleAndNavigate() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
