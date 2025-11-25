package com.ankit.attendy.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ankit.attendy.R;
import com.ankit.attendy.attendance.AttendanceAdapter;
import com.ankit.attendy.attendance.AttendanceData;
import com.ankit.attendy.preference.PrefsHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AddpersonFragment extends Fragment {

    private RecyclerView recyclerView;
    private AttendanceAdapter adapter;
    private List<AttendanceData> attendanceList = new ArrayList<>();

    private DatabaseReference databaseReference;
    private PrefsHelper prefsHelper;

    private ImageView imageProfile;
    private TextView textTitle;

    public AddpersonFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_addperson, container, false);

        // Initialize Views
        recyclerView = view.findViewById(R.id.recyclerView);
        imageProfile = view.findViewById(R.id.imageProfile);
        textTitle = view.findViewById(R.id.textTitle);

        // Set title
        textTitle.setText("Attendance History");

        // Init helper
        prefsHelper = PrefsHelper.getInstance(requireContext());

        String phone = prefsHelper.getString("mobile", "Unknown");

        if (!phone.equals("Unknown")) {
            // Load profile image from Firebase Users node
            loadUserProfileImage(phone);

            // Load attendance data
            databaseReference = FirebaseDatabase.getInstance().getReference("attendance").child(phone);
            loadCurrentMonthData();
        } else {
            Toast.makeText(getContext(), "Phone number not found", Toast.LENGTH_SHORT).show();
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AttendanceAdapter(attendanceList);
        recyclerView.setAdapter(adapter);

        return view;
    }

    private void loadUserProfileImage(String phone) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(phone);
        userRef.child("image").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String encodedImage = snapshot.getValue(String.class);
                if (encodedImage != null && !encodedImage.isEmpty()) {
                    byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    imageProfile.setImageBitmap(bitmap);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load profile image", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCurrentMonthData() {
        String currentMonth = new SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().getTime());

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceList.clear();
                for (DataSnapshot dateSnapshot : snapshot.getChildren()) {
                    String date = dateSnapshot.getKey();
                    if (date != null && date.endsWith(currentMonth)) {
                        AttendanceData data = dateSnapshot.getValue(AttendanceData.class);
                        if (data != null) {
                            attendanceList.add(data);
                        }
                    }
                }
                Collections.reverse(attendanceList);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
