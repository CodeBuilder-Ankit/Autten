package com.ankit.attendy.fragment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.ankit.attendy.R;
import com.ankit.attendy.preference.PrefsHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.*;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class userprofileFragment extends Fragment {

    private ImageView profileImageView;
    private TextView nameTextView, phoneTextView, tvAddress;
    private TextView tvCheckIn, tvCheckOut, tvTotalHours, tvStatus;
    private MaterialButton btnGotoLocation;

    private PrefsHelper prefsHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLat = 0, currentLng = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_userprofile, container, false);

        prefsHelper = PrefsHelper.getInstance(requireContext());


        // UI references
        profileImageView = view.findViewById(R.id.profileImageView);
        nameTextView = view.findViewById(R.id.nameTextView);
        phoneTextView = view.findViewById(R.id.phoneTextView);
        tvAddress = view.findViewById(R.id.tvAddress);
        tvCheckIn = view.findViewById(R.id.tvCheckIn);
        tvCheckOut = view.findViewById(R.id.tvCheckOut);
        tvTotalHours = view.findViewById(R.id.tvTotalHours);
        tvStatus = view.findViewById(R.id.tvStatus);
        btnGotoLocation = view.findViewById(R.id.btnGotoLocation);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());

        loadUserProfile();
        getCurrentLocation();
        loadTodayAttendance(); // 👈 Add this

        btnGotoLocation.setOnClickListener(v -> {
            if (currentLat != 0 && currentLng != 0) {
                String uri = "geo:" + currentLat + "," + currentLng + "?q=" + currentLat + "," + currentLng + "(Current+Location)";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "Location not available yet.", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                fetchAddressFromLocation(location);
            }
        });
    }

    private void fetchAddressFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
        try {
            List<Address> addressList = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addressList != null && !addressList.isEmpty()) {
                String fullAddress = addressList.get(0).getAddressLine(0);
                tvAddress.setText(fullAddress);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadUserProfile() {
        String phoneNumber = prefsHelper.getString("mobile","");
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(phoneNumber);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);
                    String encodedImage = snapshot.child("image").getValue(String.class);

                    nameTextView.setText(name);
                    phoneTextView.setText(phone);

                    if (encodedImage != null && !encodedImage.isEmpty()) {
                        byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                        android.graphics.Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        profileImageView.setImageBitmap(bitmap);
                    }
                } else {
                    Toast.makeText(getContext(), "User not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTodayAttendance() {
        String phoneNumber = prefsHelper.getString("mobile","");
        if (phoneNumber == null || phoneNumber.isEmpty()) return;

        String todayDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                .format(Calendar.getInstance().getTime());

        DatabaseReference attendanceRef = FirebaseDatabase.getInstance()
                .getReference("attendance")
                .child(phoneNumber)
                .child(todayDate);

        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String punchIn = snapshot.child("punchin").getValue(String.class);
                    String punchOut = snapshot.child("punchout").getValue(String.class);
                    String time = snapshot.child("time").getValue(String.class);

                    tvCheckIn.setText(punchIn != null ? punchIn : "--");
                    tvCheckOut.setText(punchOut != null ? punchOut : "--");
                    tvTotalHours.setText(time != null ? time : "--");

                    if (punchIn != null && !punchIn.isEmpty()) {
                        tvStatus.setText("Present");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark)); // green
                    } else {
                        tvStatus.setText("Absent");
                        tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    }
                } else {
                    tvCheckIn.setText("--");
                    tvCheckOut.setText("--");
                    tvTotalHours.setText("--");
                    tvStatus.setText("Absent");
                    tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load today's attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
