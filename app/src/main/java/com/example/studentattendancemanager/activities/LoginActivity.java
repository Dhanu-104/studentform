package com.example.studentattendancemanager.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentattendancemanager.R;
import com.example.studentattendancemanager.utils.Constants;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Login screen for Admin/Teacher. Validates credentials against the demo
 * values in {@link Constants} and stores a simple session flag.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Skip login if already signed in.
        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(Constants.PREF_IS_LOGGED_IN, false)) {
            goToDashboard();
            return;
        }

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        tilUsername.setError(null);
        tilPassword.setError(null);

        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // Input validation with user-friendly messages.
        if (TextUtils.isEmpty(username)) {
            tilUsername.setError("Please enter your username");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Please enter your password");
            return;
        }

        if (Constants.DEFAULT_USERNAME.equals(username) && Constants.DEFAULT_PASSWORD.equals(password)) {
            SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                    .putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                    .putString(Constants.PREF_USERNAME, username)
                    .apply();
            goToDashboard();
        } else {
            tilPassword.setError("Invalid username or password");
        }
    }

    private void goToDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
