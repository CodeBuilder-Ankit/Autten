package com.ankit.attendy.settings;

import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.ankit.attendy.R;
import com.ankit.attendy.databinding.ActivitySecurityBinding;

public class SecurityActivity extends AppCompatActivity {

    private ActivitySecurityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivitySecurityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupUI();
    }

    private void setupUI() {
        // Optional: Set toolbar title if using toolbar
        setTitle("Security Settings");

        // Switch listener
        binding.securityToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "Login alerts enabled", Toast.LENGTH_SHORT).show();
                // Optionally save state to SharedPreferences or Firebase
            } else {
                Toast.makeText(this, "Login alerts disabled", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
