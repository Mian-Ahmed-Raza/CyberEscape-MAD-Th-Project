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
 * LoginActivity handles user authentication against SQLite database using PBKDF2 salt verification.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etIdentifier, etPassword;
    private TextView tvErrorMessage;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        etIdentifier = findViewById(R.id.etIdentifier);
        etPassword = findViewById(R.id.etPassword);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);

        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> performLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performLogin() {
        String identifier = etIdentifier.getText() != null ? etIdentifier.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        tvErrorMessage.setVisibility(View.GONE);

        if (!ValidationUtils.isNotEmpty(identifier)) {
            showError("Please enter your Username or Email.");
            return;
        }

        if (!ValidationUtils.isNotEmpty(password)) {
            showError("Please enter your password.");
            return;
        }

        User user = dbHelper.loginUser(identifier, password);
        if (user != null) {
            sessionManager.createLoginSession(user.getUserId(), user.getUsername(), user.getEmail(), user.getFullName());
            Toast.makeText(this, "Welcome back, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            showError("Invalid Username/Email or Password. Please try again.");
        }
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
    }
}
