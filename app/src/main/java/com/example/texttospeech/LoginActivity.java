package com.example.texttospeech;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private LinearLayout btnLogin, btnGoRegister;

    private static final String PREFS_NAME = "VoiceTypePrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername    = findViewById(R.id.etLoginUsername);
        etPassword    = findViewById(R.id.etLoginPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            String savedPassword = prefs.getString("pwd_" + username, null);

            if (savedPassword == null) {
                Toast.makeText(this, "Account not found! Please register.", Toast.LENGTH_SHORT).show();
            } else if (!savedPassword.equals(password)) {
                Toast.makeText(this, "Wrong password!", Toast.LENGTH_SHORT).show();
            } else {
                // Save logged in user
                prefs.edit().putString("logged_in_user", username).apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        });

        btnGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }
}