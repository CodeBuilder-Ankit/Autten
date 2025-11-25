package com.ankit.attendy;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.ankit.attendy.preference.PrefsHelper;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;

public class ProfileActivity extends AppCompatActivity {

    EditText nameInput, dobInput, phoneInput, passwordInput;
    ImageView profileImage;
    String encodedImage = "";

    final int IMAGE_PICK_CODE = 1000;

    private PrefsHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        prefsHelper = PrefsHelper.getInstance(this);
        nameInput = findViewById(R.id.name);
        dobInput = findViewById(R.id.datepicker);
        phoneInput = findViewById(R.id.phone);
        passwordInput = findViewById(R.id.password);
        profileImage = findViewById(R.id.profileImage);

        dobInput.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (DatePicker view, int y, int m, int d) -> {
                    String selectedDate = d + "/" + (m + 1) + "/" + y;
                    dobInput.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    public void selectImage(View view) {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                profileImage.setImageBitmap(bitmap);
                encodedImage = encodeToBase64(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String encodeToBase64(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] bytes = stream.toByteArray();
        return Base64.encodeToString(bytes, Base64.DEFAULT);
    }

    public void gotoNext(View view) {
        String name = nameInput.getText().toString().trim();
        String dob = dobInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (name.isEmpty() || dob.isEmpty() || phone.isEmpty() || password.isEmpty() || encodedImage.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, String> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("dob", dob);
        userMap.put("phone", phone);
        userMap.put("password", password);
        userMap.put("image", encodedImage);

        FirebaseDatabase.getInstance().getReference("Users")
                .child(phone)
                .setValue(userMap)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(ProfileActivity.this, "Data saved", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(ProfileActivity.this, AllFragmentActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}