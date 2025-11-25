package com.ankit.attendy;

import static com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.ankit.attendy.attendance.AttendanceData;
import com.ankit.attendy.databinding.ActivityAllfragmentBinding;
import com.ankit.attendy.fragment.AddpersonFragment;
import com.ankit.attendy.fragment.SettingsFragment;
import com.ankit.attendy.fragment.chatbotFragment;
import com.ankit.attendy.fragment.dashBoardFragment;
import com.ankit.attendy.fragment.userprofileFragment;
import com.ankit.attendy.preference.PrefsHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AllFragmentActivity extends AppCompatActivity {

    ActivityAllfragmentBinding binding;
    private BottomSheetDialog bottomSheetDialog;
    private EditText digit1, digit2, digit3, digit4;
    private Button submitBtn;
    public static String lastfour;

    private PrefsHelper prefsHelper;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private DatabaseReference databaseReference;
    private boolean popupShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefsHelper = PrefsHelper.getInstance(this);

        binding = ActivityAllfragmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        createNotificationChannel();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        databaseReference = FirebaseDatabase.getInstance().getReference("attendance");

        String mobile = prefsHelper.getString("mobile","");
        if (mobile != null && mobile.length() >= 4) {
            lastfour = mobile.substring(mobile.length() - 4);
        } else {
            Toast.makeText(getApplicationContext(), "Mobile number is too short or null", Toast.LENGTH_SHORT).show();
        }

        if (savedInstanceState == null) {
            replaceFragment(new AddpersonFragment());
        }

        setupNavigation();

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);

        if (hour >= 8 && hour < 10) {
            if (!"PUNCH_IN_DONE".equals(prefsHelper.getString("markAttendance",""))) {
                showStaticNotification(this, "Attendance Reminder", "Don't forget to punch in!");
                checkLocationAndShowPopup();
            }
        } else if (hour >= 20 && hour < 23) {
            if (!"PUNCH_OUT_DONE".equals(prefsHelper.getString("markAttendance",""))) {
                showStaticNotification(this, "Attendance Reminder", "Time to punch out!");
                checkLocationAndShowPopup();
            }
        } else {
            prefsHelper.saveString("markAttendance", "");
        }

        scheduleReminder("in", 8, 5);
        scheduleReminder("out", 13, 5);
    }

    private void setupNavigation() {
        binding.navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.home) replaceFragment(new AddpersonFragment());
            else if (id == R.id.edit) replaceFragment(new dashBoardFragment());
            else if (id == R.id.profile) replaceFragment(new userprofileFragment());
            else if (id == R.id.setting) replaceFragment(new SettingsFragment());
            else if (id == R.id.help) replaceFragment(new chatbotFragment());
            return true;
        });
    }

    private void replaceFragment(Fragment fragment) {
        try {
            FragmentManager fragmentManager = getSupportFragmentManager();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.replace(R.id.fragLayout, fragment);
            transaction.commit();
        } catch (Exception e) {
            Log.e("Fragment", "Error replacing fragment", e);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "AttendyChannel";
            String description = "Channel for attendance reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("ATTENDY_CHANNEL", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void showStaticNotification(Context context, String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "ATTENDY_CHANNEL")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        Intent intent = new Intent(context, AllFragmentActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private void scheduleReminder(String type, int hour, int minute) {
        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("type", type);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, type.equals("in") ? 100 : 200, intent, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY, pendingIntent);
        }
    }

    private void checkLocationAndShowPopup() {
        if (popupShown) return;

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        LocationRequest locationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10000)
                .setFastestInterval(5000);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);

        LocationServices.getSettingsClient(this).checkLocationSettings(builder.build())
                .addOnSuccessListener(locationSettingsResponse -> {
                    fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                        if (location != null) {
                            double userLat = 28.367145270427855;
                            double userLng = 77.54138271059007;
                            double collegeLat = 28.367145270427855;
                            double collegeLng = 77.54138271059007;

                            Location userLocation = new Location("User");
                            userLocation.setLatitude(userLat);
                            userLocation.setLongitude(userLng);

                            Location collegeLocation = new Location("College");
                            collegeLocation.setLatitude(collegeLat);
                            collegeLocation.setLongitude(collegeLng);

                            float distance = userLocation.distanceTo(collegeLocation);

                            if (distance <= 500 && !popupShown) {
                                popupShown = true;
                                showBottomPopup();
                            } else {
                                Toast.makeText(this, "Too far to punch. You are " + (int) distance + " meters away.", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(this, "Couldn't fetch location. Retrying...", Toast.LENGTH_SHORT).show();
                            requestFreshLocation();
                        }
                    });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Please enable GPS/location services.", Toast.LENGTH_LONG).show());
    }

    private void requestFreshLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getCurrentLocation(PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double userLat = 28.367145270427855;
                        double userLng = 77.54138271059007;
                        double collegeLat = 28.367145270427855;
                        double collegeLng = 77.54138271059007;

                        Location userLocation = new Location("User");
                        userLocation.setLatitude(userLat);
                        userLocation.setLongitude(userLng);

                        Location collegeLocation = new Location("College");
                        collegeLocation.setLatitude(collegeLat);
                        collegeLocation.setLongitude(collegeLng);

                        float distance = userLocation.distanceTo(collegeLocation);

                        if (distance <= 500 && !popupShown) {
                            popupShown = true;
                            showBottomPopup();
                        } else {
                            Toast.makeText(this, "Too far to punch. You are " + (int) distance + " meters away.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(this, "Still couldn't get location. Try again later.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LocationError", "Error fetching location", e);
                    Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showBottomPopup() {
        bottomSheetDialog = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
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
                if (lastfour.equals(otp)) {
                    String type = getAttendanceType();
                    if (type.equals("INVALID")) {
                        Toast.makeText(getApplicationContext(), "Not allowed to punch at this time", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Calendar.getInstance().getTime());
                    String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().getTime());
                    bottomSheetDialog.dismiss();
                    markaAttendance(type, time, date);
                } else {
                    Toast.makeText(getApplicationContext(), "Please enter correct code", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please enter all 4 digits", Toast.LENGTH_SHORT).show();
            }
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.setCancelable(false);
        bottomSheetDialog.show();
    }

    private String getAttendanceType() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 8 && hour < 10) return "PUNCH IN";
        else if (hour >= 20 && hour < 23) return "PUNCH OUT";
        else return "INVALID";
    }

    private void markaAttendance(String type, String time, String date) {
        String phone = prefsHelper.getString("mobile", "Unknown");

        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference("attendance").child(phone).child(date);

        databaseRef.get().addOnSuccessListener(snapshot -> {
            String punchin = "", punchout = "", punchintime = "", punchouttime = "";

            if (snapshot.exists()) {
                AttendanceData data = snapshot.getValue(AttendanceData.class);
                if (data != null) {
                    punchin = data.punchin;
                    punchout = data.punchout;
                    punchintime = data.punchintime;
                    punchouttime = data.punchouttime;
                }
            }

            if (type.equals("PUNCH IN")) {
                punchin = "Yes";
                punchintime = time;
                prefsHelper.saveString("markAttendance", "PUNCH_IN_DONE");
                showNotification("Punch In Successful", "You have punched in at " + time);
            } else if (type.equals("PUNCH OUT")) {
                punchout = "Yes";
                punchouttime = time;
                prefsHelper.saveString("markAttendance", "PUNCH_OUT_DONE");
                showNotification("Punch Out Successful", "You have punched out at " + time);
            }

            AttendanceData attendanceData = new AttendanceData(
                    phone, punchin, punchout, punchintime, punchouttime, date
            );

            databaseRef.setValue(attendanceData)
                    .addOnSuccessListener(unused -> Toast.makeText(this, type + " saved in database.", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Error saving data: " + e.getMessage(), Toast.LENGTH_LONG).show());

        }).addOnFailureListener(e -> Toast.makeText(this, "Failed to fetch existing data.", Toast.LENGTH_SHORT).show());
    }

    private void setupAutoFocus() {
        digit1.addTextChangedListener(new MoveToNextWatcher(digit2));
        digit2.addTextChangedListener(new MoveToNextWatcher(digit3));
        digit3.addTextChangedListener(new MoveToNextWatcher(digit4));
    }

    private static class MoveToNextWatcher implements TextWatcher {
        private final EditText next;
        MoveToNextWatcher(EditText next) { this.next = next; }

        @Override public void afterTextChanged(Editable s) {
            if (s.length() == 1 && next != null) next.requestFocus();
        }

        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkLocationAndShowPopup();
            } else {
                Toast.makeText(this, "Location permission is required to mark attendance.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showNotification(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "ATTENDY_CHANNEL")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        Intent intent = new Intent(this, AllFragmentActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        builder.setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}