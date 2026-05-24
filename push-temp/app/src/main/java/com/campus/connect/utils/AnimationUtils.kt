package com.campus.connect.utils

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

object AnimationUtils {

    fun animateFloating(view: View, duration: Long = 2000, distance: Float = 20f) {
        val animX = ObjectAnimator.ofFloat(view, "translationX", 0f, distance, -distance, 0f)
        val animY = ObjectAnimator.ofFloat(view, "translationY", 0f, distance, -distance, 0f)

        // Make Y start slightly offset so it's not perfectly diagonal
        animY.startDelay = duration / 4
        
        animX.repeatCount = ObjectAnimator.INFINITE
        animX.repeatMode = ObjectAnimator.REVERSE
        animY.repeatCount = ObjectAnimator.INFINITE
        animY.repeatMode = ObjectAnimator.REVERSE

        val set = AnimatorSet()
        set.playTogether(animX, animY)
        set.duration = duration
        set.interpolator = AccelerateDecelerateInterpolator()
        set.start()
    }

    fun animateShake(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", 0f, 15f, -15f, 10f, -10f, 0f)
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 1f)

        val set = AnimatorSet()
        set.playTogether(rotate, scaleX, scaleY)
        set.duration = 500
        set.start()
    }
}
