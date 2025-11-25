package com.ankit.attendy.test;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ankit.attendy.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class TestActivity extends AppCompatActivity {

    private EditText digit1, digit2, digit3, digit4;
    private Button submitBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showBottomPopup(); // Show the OTP dialog directly when activity starts
    }

    private void showBottomPopup() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_popup, null);

        digit1 = sheetView.findViewById(R.id.digit1);
        digit2 = sheetView.findViewById(R.id.digit2);
        digit3 = sheetView.findViewById(R.id.digit3);
        digit4 = sheetView.findViewById(R.id.digit4);
        submitBtn = sheetView.findViewById(R.id.submitOtpBtn);

        setupAutoFocus();

        submitBtn.setOnClickListener(v -> {
            String otp = digit1.getText().toString() +
                    digit2.getText().toString() +
                    digit3.getText().toString() +
                    digit4.getText().toString();

            if (otp.length() == 4) {
                Toast.makeText(this, "OTP Submitted: " + otp, Toast.LENGTH_SHORT).show();
                bottomSheetDialog.dismiss();
            } else {
                Toast.makeText(this, "Please enter all 4 digits", Toast.LENGTH_SHORT).show();
            }
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.setCancelable(false); // Optional: force user to enter OTP
        bottomSheetDialog.show();
    }

    private void setupAutoFocus() {
        digit1.addTextChangedListener(new MoveToNextWatcher(digit2));
        digit2.addTextChangedListener(new MoveToNextWatcher(digit3));
        digit3.addTextChangedListener(new MoveToNextWatcher(digit4));
    }

    private static class MoveToNextWatcher implements TextWatcher {
        private final EditText next;

        MoveToNextWatcher(EditText next) {
            this.next = next;
        }

        @Override
        public void afterTextChanged(Editable s) {
            if (s.length() == 1 && next != null) {
                next.requestFocus();
            }
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
