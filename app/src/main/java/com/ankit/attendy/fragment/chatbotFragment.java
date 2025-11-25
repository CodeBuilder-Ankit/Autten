//package com.ankit.attendy.fragment;
//
//import android.os.Bundle;
//
//import androidx.fragment.app.Fragment;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import android.os.Handler;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.EditText;
//
//import com.ankit.attendy.R;
//import com.ankit.attendy.adapter.chatAdapter;
//import com.ankit.attendy.model.ChatMessage;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * A simple {@link Fragment} subclass.
// * Use the  factory method to
// * create an instance of this fragment.
// */
//public class chatbotFragment extends Fragment {
//
//
//    private RecyclerView chatRecyclerView;
//    private EditText messageEditText;
//    private Button sendButton;
//    private chatAdapter adapter;
//    private List<ChatMessage> chatList = new ArrayList<>();
//
//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
//        View view = inflater.inflate(R.layout.fragment_chatbot, container, false);
//
//        // Initialize views using 'view'
//        chatRecyclerView = view.findViewById(R.id.chatRecyclerView);
//        messageEditText = view.findViewById(R.id.messageEditText);
//        sendButton = view.findViewById(R.id.sendButton);
//
//        adapter = new chatAdapter(chatList);
//        chatRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
//        chatRecyclerView.setAdapter(adapter);
//
//        sendButton.setOnClickListener(v -> {
//            String userMsg = messageEditText.getText().toString().trim();
//            if (!userMsg.isEmpty()) {
//                chatList.add(new ChatMessage(userMsg, true));
//                adapter.notifyItemInserted(chatList.size() - 1);
//                chatRecyclerView.scrollToPosition(chatList.size() - 1);
//                messageEditText.setText("");
//
//                new Handler().postDelayed(() -> {
//                    String botResponse = getBotResponse(userMsg);
//                    chatList.add(new ChatMessage(botResponse, false));
//                    adapter.notifyItemInserted(chatList.size() - 1);
//                    chatRecyclerView.scrollToPosition(chatList.size() - 1);
//                }, 500);
//            }
//        });
//
//        return view;
//    }
//
//    private String getBotResponse(String input) {
//        input = input.toLowerCase();
//
//        if (input.contains("hi") || input.contains("hello"))
//            return "Hello! I'm your assistant. Ask me anything about using Attendy.";
//
//        if (input.contains("location"))
//            return "You can see your current location on the Home tab. Make sure GPS is turned on.";
//
//        if (input.contains("attendance"))
//            return "Your attendance report is available on the Dashboard tab. You can track your daily and total attendance there.";
//
//        if (input.contains("mark") && input.contains("attendance"))
//            return "Attendance is marked automatically when you're in range. Ensure your location permissions are enabled.";
//
//        if (input.contains("profile") || input.contains("edit profile"))
//            return "You can update your name, ID, or photo in the Profile section.";
//
//        if (input.contains("settings") || input.contains("permissions"))
//            return "Go to Settings to manage app permissions like Location and Notifications.";
//
//        if (input.contains("how to use") || input.contains("help"))
//            return "Navigate using the bottom tabs: Home, Dashboard, Profile, and Help. Ask me anything specific!";
//
//        if (input.contains("app purpose") || input.contains("what is attendy"))
//            return "Attendy is a geolocation-based app to help you mark and manage your attendance easily.";
//
//        if (input.contains("offline") || input.contains("no internet"))
//            return "Some features may require internet. Make sure you're online for full functionality.";
//
//        if (input.contains("developer") || input.contains("created"))
//            return "Attendy was developed by Ankit Kumar. For feedback, check the Profile or Settings tab.";
//
//        return "Sorry, I didn't understand that. Please try asking something else like 'How to mark attendance?'.";
//    }
//}


package com.ankit.attendy.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ankit.attendy.R;
import com.ankit.attendy.adapter.chatAdapter;
import com.ankit.attendy.model.ChatMessage;

import java.util.ArrayList;
import java.util.List;

public class chatbotFragment extends Fragment {

    private RecyclerView chatRecyclerView;
    private EditText messageEditText;
    private Button sendButton;
    private chatAdapter adapter;
    private List<ChatMessage> chatList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chatbot, container, false);

        chatRecyclerView = view.findViewById(R.id.chatRecyclerView);
        messageEditText = view.findViewById(R.id.messageEditText);
        sendButton = view.findViewById(R.id.sendButton);

        adapter = new chatAdapter(chatList);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        chatRecyclerView.setAdapter(adapter);

        sendButton.setOnClickListener(v -> {
            String userMsg = messageEditText.getText().toString().trim();
            if (!userMsg.isEmpty()) {
                addMessage(userMsg, true);
                messageEditText.setText("");

                new Handler().postDelayed(() -> {
                    String botResponse = getBotResponse(userMsg);
                    addMessage(botResponse, false);
                }, 500);
            } else {
                Toast.makeText(requireContext(), "Please enter a message", Toast.LENGTH_SHORT).show();
            }
        });

        greetUser();

        return view;
    }

    private void greetUser() {
        addMessage("Hi! 👋 I'm Attendy Assistant. Ask me anything related to this app.", false);
        addMessage("For example, try asking: 'How to mark attendance?', 'Where is my profile?', 'What is this app for?'", false);
    }

    private void addMessage(String text, boolean isUser) {
        chatList.add(new ChatMessage(text, isUser));
        adapter.notifyItemInserted(chatList.size() - 1);
        chatRecyclerView.scrollToPosition(chatList.size() - 1);
    }

    private String getBotResponse(String input) {
        input = input.toLowerCase();

        if (input.matches(".*\\b(hi|hello|hey)\\b.*"))
            return "Hey there! 👋 I’m AttendyBot. Need help with attendance, profile, or location? Just ask!";

        if (input.contains("how to mark") || input.contains("punch in") || input.contains("mark attendance"))
            return "To mark your attendance, just open the Home tab with GPS on. Punch in/out is automatic when you're in the valid location.";

        if (input.contains("view attendance") || input.contains("dashboard"))
            return "Go to the Dashboard tab 📊. You'll see your monthly attendance percentage and recent history.";

        if (input.contains("edit profile") || input.contains("update profile"))
            return "Head to the Profile tab 👤 to update your name, ID, photo, or password.";

        if (input.contains("change language"))
            return "Go to Settings > Language 🌐 to change the app’s language anytime.";

        if (input.contains("location issue") || input.contains("gps not working"))
            return "If your location isn’t detected, make sure:\n• GPS is ON\n• App has Location Permission\n• You're in a good signal area 📡.";

        if (input.contains("security") || input.contains("privacy") || input.contains("lock"))
            return "Visit Settings > Security 🔐 to enable app lock or manage privacy settings.";

        if (input.contains("logout"))
            return "To logout, go to Settings > Logout. You’ll be redirected to the login screen 🔐.";

        if (input.contains("developer") || input.contains("made by"))
            return "Attendy was developed by Ankit Kumar 💻. Drop your feedback via the Profile section!";

        if (input.contains("offline") || input.contains("internet"))
            return "Some features require internet 🌐. Make sure you're online and location services are active.";

        // New useful commands
        if (input.contains("forgot password") || input.contains("reset password"))
            return "Password reset is handled via the Profile section 🔐. You can update your password after verifying identity.";

        if (input.contains("app features") || input.contains("what can this do"))
            return "Attendy helps you:\n• Mark attendance 📍\n• View reports 📊\n• Track location-based entries 🌐\n• Secure with lock 🔒";

        if (input.contains("night mode") || input.contains("dark mode"))
            return "Attendy currently uses system default theme. Dark mode support will be available soon 🌙.";

        if (input.contains("update app"))
            return "You can check for app updates in the Play Store 🛠️. Latest features are rolled out regularly.";

        if (input.contains("email") || input.contains("contact"))
            return "Need to reach out? Contact: ankit.attendy.support@gmail.com 📩 (demo).";

        if (input.contains("share") || input.contains("refer"))
            return "You can refer Attendy to others using the Share option in the Settings tab 🤝.";

        if (input.contains("home tab") || input.contains("main screen"))
            return "The Home tab shows your current location, punch status, and allows manual refresh 📍.";

        if (input.contains("history"))
            return "Attendance history is available under Dashboard 📅. Scroll down to view daily logs.";

        if (input.contains("issue") || input.contains("problem") || input.contains("bug"))
            return "Facing any issue? Try restarting the app or check your permissions. Still stuck? Contact support 🙋.";

        return "Hmm... I didn’t get that 😅. You can try asking:\n• How to mark attendance?\n• View attendance history\n• Change language\n• Reset password\n• Contact support";
    }
}



