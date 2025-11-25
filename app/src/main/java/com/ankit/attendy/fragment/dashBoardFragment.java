package com.ankit.attendy.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.ankit.attendy.R;
import com.ankit.attendy.attendance.AttendanceData;
import com.ankit.attendy.preference.PrefsHelper;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class dashBoardFragment extends Fragment {

    private ImageView profileImageView;
    private TextView textName, textPhone;
    private PrefsHelper prefsHelper;
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dash_board, container, false);

        // FIXED: Pass Context instead of "this"
        prefsHelper = PrefsHelper.getInstance(requireContext());

        profileImageView = view.findViewById(R.id.dash_imageProfile);
        textName = view.findViewById(R.id.textName);
        textPhone = view.findViewById(R.id.textPhone);

        loadUserProfile();
        calculateMonthlyAttendance(view);

        return view;
    }

    private void loadUserProfile() {
        String phoneNumber = prefsHelper.getString("mobile","");
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        textPhone.setText(phoneNumber);

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(phoneNumber);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        textName.setText(name);
                    }

                    String encodedImage = snapshot.child("image").getValue(String.class);
                    if (encodedImage != null && !encodedImage.isEmpty()) {
                        byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                        Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                        profileImageView.setImageBitmap(bitmap);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load profile: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    /*
    private void calculateMonthlyAttendance(View view) {
        String phoneNumber = prefsHelper.getString("mobile");
        if (phoneNumber == null || phoneNumber.isEmpty()) return;

        String currentMonth = new SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(new Date());

        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("attendance").child(phoneNumber);
        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalDays = 0;
                int presentDays = 0;

                for (DataSnapshot dateSnap : snapshot.getChildren()) {
                    String dateKey = dateSnap.getKey(); // e.g. "03-06-2025"

                    if (dateKey != null && dateKey.endsWith(currentMonth)) {
                        totalDays++;

                        AttendanceData data = dateSnap.getValue(AttendanceData.class);
                        if (data != null &&
                                "Yes".equalsIgnoreCase(data.punchin) &&
                                "Yes".equalsIgnoreCase(data.punchout)) {
                            presentDays++;
                        }
                    }
                }

                int absentDays = totalDays - presentDays;
                float percentage = totalDays > 0 ? (presentDays * 100f / totalDays) : 0f;

                ((TextView) view.findViewById(R.id.textTotalClasses)).setText("Total Days\n" + totalDays);
                ((TextView) view.findViewById(R.id.textPresent)).setText("Present Days\n" + presentDays);
                ((TextView) view.findViewById(R.id.textAbsent)).setText("Absent Days\n" + absentDays);
                ((TextView) view.findViewById(R.id.textOverallPercentage)).setText(String.format(Locale.getDefault(), "%.1f%%", percentage));

                showAttendancePieChart(view, presentDays, absentDays);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load attendance data", Toast.LENGTH_SHORT).show();
            }
        });
    }

     */
    private void calculateMonthlyAttendance(View view) {
        String phoneNumber = prefsHelper.getString("mobile","");
        if (phoneNumber == null || phoneNumber.isEmpty()) return;

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        Calendar today = Calendar.getInstance();

        int currentDay = today.get(Calendar.DAY_OF_MONTH); // e.g., 5 (if today is 5th June)
        int currentMonth = today.get(Calendar.MONTH); // 0-based
        int currentYear = today.get(Calendar.YEAR);

        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("attendance").child(phoneNumber);
        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int presentDays = 0;

                // Iterate over days 1 to today
                for (int day = 1; day <= currentDay; day++) {
                    Calendar date = Calendar.getInstance();
                    date.set(currentYear, currentMonth, day);
                    String formattedDate = sdf.format(date.getTime()); // e.g., 03-06-2025

                    if (snapshot.hasChild(formattedDate)) {
                        AttendanceData data = snapshot.child(formattedDate).getValue(AttendanceData.class);
                        if (data != null &&
                                "Yes".equalsIgnoreCase(data.punchin) &&
                                "Yes".equalsIgnoreCase(data.punchout)) {
                            presentDays++;
                        }
                    }
                }

                int totalDays = currentDay;
                int absentDays = totalDays - presentDays;
                float percentage = totalDays > 0 ? (presentDays * 100f / totalDays) : 0f;

                ((TextView) view.findViewById(R.id.textTotalClasses)).setText("Total Days\n" + totalDays);
                ((TextView) view.findViewById(R.id.textPresent)).setText("Present Days\n" + presentDays);
                ((TextView) view.findViewById(R.id.textAbsent)).setText("Absent Days\n" + absentDays);
                ((TextView) view.findViewById(R.id.textOverallPercentage)).setText(String.format(Locale.getDefault(), "%.1f%%", percentage));

                showAttendancePieChart(view, presentDays, absentDays);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load attendance data", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void showAttendancePieChart(View view, int present, int absent) {
        PieChart pieChart = view.findViewById(R.id.pieChart);

        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(present, "Present"));
        entries.add(new PieEntry(absent, "Absent"));

        PieDataSet dataSet = new PieDataSet(entries, "Attendance");
        dataSet.setColors(Color.GREEN, Color.RED);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(14f);

        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);

        Description desc = new Description();
        desc.setText("This Month's Attendance");
        pieChart.setDescription(desc);
        pieChart.setDrawHoleEnabled(false);
        pieChart.invalidate();
    }
}
