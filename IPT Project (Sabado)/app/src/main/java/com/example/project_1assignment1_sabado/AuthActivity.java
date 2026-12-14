package com.example.project_1assignment1_sabado;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class AuthActivity extends AppCompatActivity {
    private FirebaseAuth auth;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private Button submitButton;
    private TextView modeSwitch;
    private boolean registering;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        auth = FirebaseAuth.getInstance();
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        submitButton = findViewById(R.id.authSubmitButton);
        modeSwitch = findViewById(R.id.authModeSwitch);

        submitButton.setOnClickListener(view -> submitCredentials());
        modeSwitch.setOnClickListener(view -> {
            registering = !registering;
            updateMode();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() != null) {
            openHome();
        }
    }

    private void updateMode() {
        submitButton.setText(registering ? "Create account" : "Log in");
        modeSwitch.setText(registering
                ? "Already registered? Log in"
                : "New here? Create an account");
    }

    private void submitCredentials() {
        String email = emailInput.getText() == null
                ? "" : emailInput.getText().toString().trim();
        String password = passwordInput.getText() == null
                ? "" : passwordInput.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Enter a valid email address");
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            return;
        }

        submitButton.setEnabled(false);
        if (registering) {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> finishAuthentication(task.isSuccessful(),
                            task.getException(), "Registration successful"));
        } else {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> finishAuthentication(task.isSuccessful(),
                            task.getException(), "Login successful"));
        }
    }

    private void finishAuthentication(boolean successful, Exception error, String successMessage) {
        submitButton.setEnabled(true);
        if (successful) {
            Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show();
            openHome();
            return;
        }

        String message = error == null ? null : error.getLocalizedMessage();
        if (message == null || message.trim().isEmpty()) {
            message = "Authentication failed. Please try again.";
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void openHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
