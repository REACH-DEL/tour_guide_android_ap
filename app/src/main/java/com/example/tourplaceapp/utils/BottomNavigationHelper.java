package com.example.tourplaceapp.utils;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.example.tourplaceapp.R;

public class BottomNavigationHelper {

    public static void updateBottomNavIcon(ImageView icon, View indicator, boolean selected) {
        if (selected) {
            // Cancel any ongoing animations
            icon.clearAnimation();
            indicator.clearAnimation();
            
            // Animate icon scale up smoothly
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(icon, "scaleX", icon.getScaleX(), 1.1f, 1.0f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(icon, "scaleY", icon.getScaleY(), 1.1f, 1.0f);
            scaleX.setDuration(300);
            scaleY.setDuration(300);
            scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
            
            AnimatorSet iconAnim = new AnimatorSet();
            iconAnim.playTogether(scaleX, scaleY);
            iconAnim.start();
            
            // Show indicator with smooth animation
            indicator.setVisibility(View.VISIBLE);
            indicator.setAlpha(0f);
            indicator.setScaleX(0f);
            
            ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(indicator, "alpha", 0f, 1f);
            ObjectAnimator scaleXAnim = ObjectAnimator.ofFloat(indicator, "scaleX", 0f, 1f);
            alphaAnim.setDuration(300);
            scaleXAnim.setDuration(300);
            alphaAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleXAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            
            AnimatorSet indicatorAnim = new AnimatorSet();
            indicatorAnim.playTogether(alphaAnim, scaleXAnim);
            indicatorAnim.start();
            
            // Change icon color to black (selected) with smooth transition
            int blackColor = ContextCompat.getColor(icon.getContext(), android.R.color.black);
            icon.animate()
                .setDuration(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withStartAction(() -> icon.setColorFilter(blackColor))
                .start();
        } else {
            // Cancel any ongoing animations
            icon.clearAnimation();
            
            // Animate icon scale down smoothly
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(icon, "scaleX", icon.getScaleX(), 0.9f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(icon, "scaleY", icon.getScaleY(), 0.9f);
            scaleX.setDuration(250);
            scaleY.setDuration(250);
            scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
            
            AnimatorSet iconAnim = new AnimatorSet();
            iconAnim.playTogether(scaleX, scaleY);
            iconAnim.start();
            
            // Hide indicator with smooth animation
            ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(indicator, "alpha", indicator.getAlpha(), 0f);
            ObjectAnimator scaleXAnim = ObjectAnimator.ofFloat(indicator, "scaleX", indicator.getScaleX(), 0f);
            alphaAnim.setDuration(250);
            scaleXAnim.setDuration(250);
            alphaAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleXAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            
            AnimatorSet indicatorAnim = new AnimatorSet();
            indicatorAnim.playTogether(alphaAnim, scaleXAnim);
            indicatorAnim.addListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animation) {}
                
                @Override
                public void onAnimationEnd(Animator animation) {
                    indicator.setVisibility(View.GONE);
                    indicator.setAlpha(1f);
                    indicator.setScaleX(1f);
                }
                
                @Override
                public void onAnimationCancel(Animator animation) {
                    indicator.setVisibility(View.GONE);
                    indicator.setAlpha(1f);
                    indicator.setScaleX(1f);
                }
                
                @Override
                public void onAnimationRepeat(Animator animation) {}
            });
            indicatorAnim.start();
            
            // Change icon color to gray (unselected) with smooth transition
            int grayColor = ContextCompat.getColor(icon.getContext(), R.color.medium_gray);
            icon.animate()
                .setDuration(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withStartAction(() -> icon.setColorFilter(grayColor))
                .start();
        }
    }
}

