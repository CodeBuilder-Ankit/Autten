//package com.ankit.attendy;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.text.InputType;
//import android.view.MotionEvent;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ProgressBar;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.view.ViewCompat;
//
//import com.ankit.attendy.preference.PrefsHelper;
//import com.google.firebase.database.DataSnapshot;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//
//public class LoginActivity extends AppCompatActivity {
//
//    EditText phoneEditText, passwordEditText;
//    Button submitButton;
//    TextView forgotPasswordTextView, signUpTextView;
//    ProgressBar progressBar;
//    boolean passwordVisible = false;
//    private PrefsHelper prefs;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_login);
//
//        // Window insets handling
//        View mainContainer = findViewById(R.id.main_container);
//        if (mainContainer != null) {
//            ViewCompat.setOnApplyWindowInsetsListener(mainContainer, (v, insets) -> {
//                v.setPadding(
//                        insets.getSystemWindowInsetLeft(),
//                        insets.getSystemWindowInsetTop(),
//                        insets.getSystemWindowInsetRight(),
//                        insets.getSystemWindowInsetBottom()
//                );
//                return insets;
//            });
//        }
//
//        prefs = new PrefsHelper(this);
//
//        // Initialize views
//        phoneEditText = findViewById(R.id.phone);
//        passwordEditText = findViewById(R.id.password);
//        submitButton = findViewById(R.id.button);
//        forgotPasswordTextView = findViewById(R.id.forgot);
//        signUpTextView = findViewById(R.id.signUp);
//        progressBar = findViewById(R.id.progressBar);
//
//        signUpTextView.setOnClickListener(v -> {
//            startActivity(new Intent(LoginActivity.this, ProfileActivity.class));
//        });
//
//        submitButton.setOnClickListener(v -> {
//            if (validateInput()) {
//                String phone = phoneEditText.getText().toString().trim();
//                String password = passwordEditText.getText().toString().trim();
//                checkLoginFromFirebase(phone, password);
//            }
//        });
//
//        // Toggle password visibility
//        passwordEditText.setOnTouchListener((v, event) -> {
//            final int DRAWABLE_END = 2;
//            if (event.getAction() == MotionEvent.ACTION_UP) {
//                if (event.getRawX() >= (passwordEditText.getRight()
//                        - passwordEditText.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {
//                    togglePasswordVisibility();
//                    return true;
//                }
//            }
//            return false;
//        });
//
//        forgotPasswordTextView.setOnClickListener(v ->
//                Toast.makeText(LoginActivity.this, "Forgot Password Clicked", Toast.LENGTH_SHORT).show()
//        );
//    }
//
//    private void togglePasswordVisibility() {
//        int selection = passwordEditText.getSelectionEnd();
//        if (passwordVisible) {
//            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
//            passwordEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(
//                    getDrawable(R.drawable.lock_password),
//                    null,
//                    getDrawable(R.drawable.baseline_visibility_24),
//                    null
//            );
//        } else {
//            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
//            passwordEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(
//                    getDrawable(R.drawable.lock_password),
//                    null,
//                    getDrawable(R.drawable.baseline_visibility_off_24),
//                    null
//            );
//        }
//        passwordVisible = !passwordVisible;
//        passwordEditText.setSelection(selection);
//    }
//
//    private boolean validateInput() {
//        String phone = phoneEditText.getText().toString().trim();
//        String password = passwordEditText.getText().toString().trim();
//
//        if (phone.isEmpty() || phone.length() != 10) {
//            phoneEditText.setError("Enter valid 10-digit phone number");
//            phoneEditText.requestFocus();
//            return false;
//        }
//
//        if (password.isEmpty() || password.length() < 6) {
//            passwordEditText.setError("Enter minimum 6 character password");
//            passwordEditText.requestFocus();
//            return false;
//        }
//
//        return true;
//    }
//
//    private void checkLoginFromFirebase(String phone, String password) {
//        progressBar.setVisibility(View.VISIBLE);
//        submitButton.setEnabled(false);
//
//        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users").child(phone);
//
//        ref.get().addOnCompleteListener(task -> {
//            progressBar.setVisibility(View.GONE);
//            submitButton.setEnabled(true);
//
//            if (task.isSuccessful()) {
//                DataSnapshot snapshot = task.getResult();
//                if (snapshot.exists()) {
//                    String storedPassword = snapshot.child("password").getValue(String.class);
//                    if (password.equals(storedPassword)) {
//                        prefs.saveString("mobile", phone);
//                        prefs.saveBoolean("IS_LOGGED_IN", true);
//                        prefs.saveBoolean("SHOW_POPUP", true);
//
//                        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
//                        startActivity(new Intent(LoginActivity.this, AllFragmentActivity.class));
//                        finish();
//                    } else {
//                        Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
//                    }
//                } else {
//                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    // ✅ Automatically skip login screen if already logged in
//    @Override
//    protected void onStart() {
//        super.onStart();
//        if (new PrefsHelper(this).getBoolean("IS_LOGGED_IN", false)) {
//            startActivity(new Intent(this, AllFragmentActivity.class));
//            finish();
//        }
//    }
//}


package com.ankit.attendy;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.ankit.attendy.preference.PrefsHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginActivity extends AppCompatActivity {

    EditText phoneEditText, passwordEditText;
    Button submitButton;
    TextView forgotPasswordTextView, signUpTextView;
    ProgressBar progressBar;
    boolean passwordVisible = false;
    private PrefsHelper prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Window insets handling
        View mainContainer = findViewById(R.id.main_container);
        if (mainContainer != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainContainer, (v, insets) -> {
                v.setPadding(
                        insets.getSystemWindowInsetLeft(),
                        insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(),
                        insets.getSystemWindowInsetBottom()
                );
                return insets;
            });
        }

        prefs = PrefsHelper.getInstance(this);


        // Initialize views
        phoneEditText = findViewById(R.id.phone);
        passwordEditText = findViewById(R.id.password);
        submitButton = findViewById(R.id.button);
        forgotPasswordTextView = findViewById(R.id.forgot);
        signUpTextView = findViewById(R.id.signUp);
        progressBar = findViewById(R.id.progressBar);

        // Sign Up Click Listener
        signUpTextView.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ProfileActivity.class));
        });

        // Submit Button Click Listener
        submitButton.setOnClickListener(v -> {
            if (validateInput()) {
                String phone = phoneEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                checkLoginFromFirebase(phone, password);
            }
        });

        // Toggle Password Visibility
        passwordEditText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_END = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (passwordEditText.getRight()
                        - passwordEditText.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {
                    togglePasswordVisibility();
                    return true;
                }
            }
            return false;
        });

        // Forgot Password Click Listener
        forgotPasswordTextView.setOnClickListener(v ->
                Toast.makeText(LoginActivity.this, "Forgot Password Clicked", Toast.LENGTH_SHORT).show()
        );
    }

    private void togglePasswordVisibility() {
        int selection = passwordEditText.getSelectionEnd();
        if (passwordVisible) {
            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            passwordEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    getDrawable(R.drawable.lock_password),
                    null,
                    getDrawable(R.drawable.baseline_visibility_24),
                    null
            );
        } else {
            passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            passwordEditText.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    getDrawable(R.drawable.lock_password),
                    null,
                    getDrawable(R.drawable.baseline_visibility_off_24),
                    null
            );
        }
        passwordVisible = !passwordVisible;
        passwordEditText.setSelection(selection);
    }

    private boolean validateInput() {
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (phone.isEmpty() || phone.length() != 10) {
            phoneEditText.setError("Enter valid 10-digit phone number");
            phoneEditText.requestFocus();
            return false;
        }

        if (password.isEmpty() || password.length() < 6) {
            passwordEditText.setError("Enter minimum 6 character password");
            passwordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void checkLoginFromFirebase(String phone, String password) {
        progressBar.setVisibility(View.VISIBLE);
        submitButton.setEnabled(false);

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users").child(phone);

        ref.get().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            submitButton.setEnabled(true);

            if (task.isSuccessful()) {
                DataSnapshot snapshot = task.getResult();
                if (snapshot.exists()) {
                    String storedPassword = snapshot.child("password").getValue(String.class);
                    if (password.equals(storedPassword)) {
                        // Save login credentials
                        prefs.saveString("mobile", phone);
                        prefs.saveBoolean("IS_LOGGED_IN", true);
                        prefs.saveBoolean("SHOW_POPUP", true);

                        // 1. First popup with full number
                        startActivity(new Intent(LoginActivity.this, AllFragmentActivity.class));
                        finish();
                        Toast.makeText(this, "Login successful\nMobile: " + phone, Toast.LENGTH_LONG).show();



                    } else {
                        Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /*
     * IMPORTANT: Auto-login check REMOVED
     * This was causing the issue where user was redirected to AllFragmentActivity
     * even after logout
     */
    // @Override
    // protected void onStart() {
    //     super.onStart();
    //     if (prefs.getBoolean("IS_LOGGED_IN", false)) {
    //         startActivity(new Intent(this, AllFragmentActivity.class));
    //         finish();
    //     }
    // }
}