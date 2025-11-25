package com.ankit.attendy;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.ankit.attendy.preference.PrefsHelper;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_SCREEN_TIME = 3000; // 3 seconds
    private PrefsHelper prefs;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);
        prefs =PrefsHelper.getInstance(this);

//        ImageView logoImage = findViewById(R.id.logoImage);
//        TextView splashText = findViewById(R.id.splashText);
//
//        // Load animations
//        Animation topAnimation = AnimationUtils.loadAnimation(this, R.anim.top_to_center);
//        Animation bottomAnimation = AnimationUtils.loadAnimation(this, R.anim.bottom_to_center);
//
//        // Apply animations
//        logoImage.startAnimation(topAnimation);
//        splashText.startAnimation(bottomAnimation);

        ImageView logoImage = findViewById(R.id.logoImage);
        TextView splashText = findViewById(R.id.splashText);

// Load different animations
        Animation topAnimation = AnimationUtils.loadAnimation(this, R.anim.top_to_center);
        Animation bottomAnimation = AnimationUtils.loadAnimation(this, R.anim.bottom_to_center);

        logoImage.setAnimation(topAnimation);
        splashText.setAnimation(bottomAnimation);


        // Move to next Activity after delay
        new Handler().postDelayed(() -> {

            // Check login status
            if (prefs.getBoolean("IS_LOGGED_IN", false)) {
                // User is logged in, go to MainActivity
                startActivity(new Intent(SplashActivity.this, AllFragmentActivity.class));
            } else {
                // User is not logged in, go to LoginActivity
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, SPLASH_SCREEN_TIME);
    }
}
