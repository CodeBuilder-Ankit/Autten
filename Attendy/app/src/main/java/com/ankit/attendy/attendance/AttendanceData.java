package com.ankit.attendy.attendance;




public class AttendanceData {
    public String phone;
    public String punchin;
    public String punchout;
    public String punchintime;
    public String punchouttime;
    public String date;

    public AttendanceData() {
        // Required for Firebase
    }

    public AttendanceData(String phone, String punchin, String punchout, String punchintime, String punchouttime, String date) {
        this.phone = phone;
        this.punchin = punchin;
        this.punchout = punchout;
        this.punchintime = punchintime;
        this.punchouttime = punchouttime;
        this.date = date;
    }
}


