package com.campus.connect.activities

import com.campus.connect.data.AuthRepository
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.campus.connect.R
import io.github.jan.supabase.auth.auth

 
class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
 
        // --- SESSION CHECK ---
        val authRepository = AuthRepository()
        
        // Instant check
        if (authRepository.getCurrentUser() != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Async check (in case session is still restoring)
        lifecycleScope.launchWhenStarted {
            com.campus.connect.utils.SupabaseClient.client.auth.sessionStatus.collect { status ->
                if (status is io.github.jan.supabase.auth.status.SessionStatus.Authenticated) {
                    startActivity(Intent(this@WelcomeActivity, MainActivity::class.java))
                    finish()
                }
            }
        }
 
        setContentView(R.layout.activity_welcome)

        // Find views
        val logo = findViewById<android.widget.ImageView>(R.id.ivLogo)
        val isDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        logo.setImageResource(if (isDark) R.drawable.logo_olive else R.drawable.logo_black)
        val getStartedButton = findViewById<Button>(R.id.btnGetStarted)
        val loginText = findViewById<TextView>(R.id.tvLogin)
        // Note: Title/Tagline are inside LinearLayouts, we could animate the container or find them by ID if needed.
        // For simplicity, let's animate the whole content container if possible, or just the main elements.
        
        // Initial State: Hide or Scale Down
        logo.alpha = 0f
        logo.scaleX = 0.5f
        logo.scaleY = 0.5f
        
        getStartedButton.alpha = 0f
        getStartedButton.translationY = 50f
        
        loginText.alpha = 0f
        loginText.translationY = 50f

        // Animate Logo (Scale Up + Fade In) like Facebook splash
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1200)
            .setInterpolator(android.view.animation.OvershootInterpolator())
            .start()

        // Animate Buttons (Fade In + Slide Up) with delay
        getStartedButton.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(800)
            .setDuration(800)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        loginText.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(1000)
            .setDuration(800)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        // Breathe Animation (Breathing Effect)
        val breatheX = android.animation.ObjectAnimator.ofFloat(logo, "scaleX", 1f, 1.05f)
        val breatheY = android.animation.ObjectAnimator.ofFloat(logo, "scaleY", 1f, 1.05f)
        breatheX.repeatCount = android.animation.ObjectAnimator.INFINITE
        breatheX.repeatMode = android.animation.ObjectAnimator.REVERSE
        breatheY.repeatCount = android.animation.ObjectAnimator.INFINITE
        breatheY.repeatMode = android.animation.ObjectAnimator.REVERSE
        
        val breatheSet = android.animation.AnimatorSet()
        breatheSet.playTogether(breatheX, breatheY)
        breatheSet.duration = 1500
        breatheSet.startDelay = 1200 // Wait for entry animation
        breatheSet.start()

        // Background Animations
        val circleTop = findViewById<android.widget.ImageView>(R.id.ivCircleTop)
        val circleBottom = findViewById<android.widget.ImageView>(R.id.ivCircleBottom)
        
        // Start floating
        com.campus.connect.utils.AnimationUtils.animateFloating(circleTop, 3000, 20f)
        com.campus.connect.utils.AnimationUtils.animateFloating(circleBottom, 4000, -25f)
        
        // Small Bubbles
        val bubble1 = findViewById<android.widget.ImageView>(R.id.ivBubble1)
        val bubble2 = findViewById<android.widget.ImageView>(R.id.ivBubble2)
        com.campus.connect.utils.AnimationUtils.animateFloating(bubble1, 2500, 15f)
        com.campus.connect.utils.AnimationUtils.animateFloating(bubble2, 3500, -15f)
        
        // Interactive Shake
        circleTop.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        circleBottom.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        bubble1.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }
        bubble2.setOnClickListener { com.campus.connect.utils.AnimationUtils.animateShake(it) }

        // Navigate to AuthActivity — Register tab (index 1)
        getStartedButton.setOnClickListener {
            val intent = Intent(this, AuthActivity::class.java)
            intent.putExtra("START_PAGE", 1)
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        // Navigate to AuthActivity — Login tab (index 0)
        loginText.setOnClickListener {
            val intent = Intent(this, AuthActivity::class.java)
            intent.putExtra("START_PAGE", 0)
            startActivity(intent)
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }
}
