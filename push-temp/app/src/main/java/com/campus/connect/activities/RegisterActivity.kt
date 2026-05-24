package com.campus.connect.activities

import com.campus.connect.data.AuthRepository
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.campus.connect.databinding.ActivityRegisterBinding
import com.campus.connect.models.User

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Background Animations
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivCircleTop, 3000, 20f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivCircleBottom, 4000, -25f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivBubble1, 2500, 15f)
        com.campus.connect.utils.AnimationUtils.animateFloating(binding.ivBubble2, 3500, -15f)
        
        binding.ivCircleTop.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivCircleBottom.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivBubble1.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        binding.ivBubble2.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }

        // Google Sign Up (Placeholder)
        binding.buttonGoogle.setOnClickListener {
             Toast.makeText(this, "Google Sign-Up Clicked", Toast.LENGTH_SHORT).show()
        }

        val authRepository = AuthRepository()

        binding.buttonRegister.setOnClickListener {
            val name = binding.editName.text.toString().trim()
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            authRepository.register(email, password, name, name) { success: Boolean, message: String? ->
                if (success) {
                    Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, message ?: "Registration Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.textLogin.setOnClickListener {
            finish() // Go back to login
        }
    }
}
