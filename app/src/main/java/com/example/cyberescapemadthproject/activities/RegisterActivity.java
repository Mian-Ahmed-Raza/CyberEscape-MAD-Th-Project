package com.example.cyberescapemadthproject.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cyberescapemadthproject.R;
import com.example.cyberescapemadthproject.database.DatabaseHelper;
import com.example.cyberescapemadthproject.models.User;
import com.example.cyberescapemadthproject.utils.SessionManager;
import com.example.cyberescapemadthproject.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

/**
 * RegisterActivity validates user registration inputs, hashes passwords with PBKDF2, and saves to SQLite.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etUsername, etPassword, etConfirmPassword;
    private TextView tvErrorMessage;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);

        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnRegister.setOnClickListener(v -> performRegistration());

        tvGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performRegistration() {
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        tvErrorMessage.setVisibility(View.GONE);

        if (!ValidationUtils.isNotEmpty(fullName)) {
            showError("Please enter your Full Name.");
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            showError("Please enter a valid Email Address.");
            return;
        }

        if (!ValidationUtils.isValidUsername(username)) {
            showError("Username must be at least 3 characters long.");
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            showError("Password must be at least 6 characters long.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }

        long userId = dbHelper.registerUser(fullName, email, username, password);
        if (userId != -1) {
            sessionManager.createLoginSession(userId, username.toLowerCase(), email.toLowerCase(), fullName);
            Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            showError("Registration failed. Email or Username may already be in use.");
        }
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
    }
}
