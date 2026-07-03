package com.example.mealapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mealapp.R;

/**
 * SplashActivity adalah halaman pembuka aplikasi yang tampil
 * sebentar (2 detik) sebelum berpindah ke HomeActivity.
 */
public class SplashActivity extends AppCompatActivity {

    // Durasi splash screen ditampilkan (dalam milidetik)
    private static final long SPLASH_DELAY_MS = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Handler digunakan untuk menunda perpindahan Activity
        // selama SPLASH_DELAY_MS milidetik.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, HomeActivity.class);
            startActivity(intent);
            finish(); // agar SplashActivity tidak bisa diakses lagi lewat tombol back
        }, SPLASH_DELAY_MS);
    }
}
