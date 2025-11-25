package com.ankit.attendy.attendance;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ankit.attendy.R;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<AttendanceData> attendanceList;

    public AttendanceAdapter(List<AttendanceData> attendanceList) {
        this.attendanceList = attendanceList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceData data = attendanceList.get(position);

        String[] dateParts = data.date.split("-"); // dd-MM-yyyy
        holder.dateText.setText(dateParts[0]); // Only day

        holder.punchInTime.setText(data.punchintime != null && !data.punchintime.isEmpty() ? data.punchintime : "Not Mark");
        holder.punchOutTime.setText(data.punchouttime != null && !data.punchouttime.isEmpty() ? data.punchouttime : "Not Mark");
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateText, punchInTime, punchOutTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateTextView);
            punchInTime = itemView.findViewById(R.id.punchInTextView);
            punchOutTime = itemView.findViewById(R.id.punchOutTextView);
        }
    }
}
