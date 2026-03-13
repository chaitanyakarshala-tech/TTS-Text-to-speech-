package com.example.texttospeech;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
import android.view.animation.Animation;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        FrameLayout logoFrame = findViewById(R.id.splashLogoFrame);
        TextView title        = findViewById(R.id.splashTitle);
        TextView subtitle     = findViewById(R.id.splashSubtitle);
        TextView dots         = findViewById(R.id.splashDots);

        // Logo scale + fade in
        AnimationSet logoAnim = new AnimationSet(true);
        ScaleAnimation scaleIn = new ScaleAnimation(0.3f, 1f, 0.3f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scaleIn.setDuration(700);
        AlphaAnimation fadeIn1 = new AlphaAnimation(0f, 1f);
        fadeIn1.setDuration(700);
        logoAnim.addAnimation(scaleIn);
        logoAnim.addAnimation(fadeIn1);
        logoAnim.setFillAfter(true);
        logoFrame.startAnimation(logoAnim);

        // Title slide up
        AnimationSet titleAnim = new AnimationSet(true);
        TranslateAnimation slideUp = new TranslateAnimation(0, 0, 80f, 0f);
        slideUp.setDuration(600);
        slideUp.setStartOffset(500);
        AlphaAnimation fadeIn2 = new AlphaAnimation(0f, 1f);
        fadeIn2.setDuration(600);
        fadeIn2.setStartOffset(500);
        titleAnim.addAnimation(slideUp);
        titleAnim.addAnimation(fadeIn2);
        titleAnim.setFillAfter(true);
        title.startAnimation(titleAnim);

        // Subtitle fade in
        AlphaAnimation subtitleAnim = new AlphaAnimation(0f, 1f);
        subtitleAnim.setDuration(600);
        subtitleAnim.setStartOffset(900);
        subtitleAnim.setFillAfter(true);
        subtitle.startAnimation(subtitleAnim);

        // Dots fade in last
        AlphaAnimation dotsAnim = new AlphaAnimation(0f, 1f);
        dotsAnim.setDuration(500);
        dotsAnim.setStartOffset(1200);
        dotsAnim.setFillAfter(true);
        dots.startAnimation(dotsAnim);

        // Open MainActivity after 3 seconds
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3000);
    }
}