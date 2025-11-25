package com.ankit.attendy.fragment;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.ankit.attendy.LoginActivity;
import com.ankit.attendy.R;
import com.ankit.attendy.preference.PrefsHelper;
import com.ankit.attendy.settings.SecurityActivity;
import com.ankit.attendy.utils.LocaleHelper;

public class SettingsFragment extends Fragment {
    private PrefsHelper prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        prefs = PrefsHelper.getInstance(requireContext());

        TextView logoutBtn = view.findViewById(R.id.logout);
        TextView securityOption = view.findViewById(R.id.tvSecurity);
        TextView languageOption = view.findViewById(R.id.changelang);

        // Security option
        securityOption.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SecurityActivity.class);
            startActivity(intent);
        });

        // Language option
        languageOption.setOnClickListener(v -> showLanguageDialog());

        // Logout option
        logoutBtn.setOnClickListener(v -> showLogoutDialog());

        return view;
    }

    // ------------------------------
    // Language selection
    // ------------------------------
    private void showLanguageDialog() {
        String[] languages = getResources().getStringArray(R.array.language_options);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Choose Language");

        builder.setItems(languages, (dialog, which) -> {
            String selectedLang = languages[which];
            String langCode = "en"; // default English

            switch (selectedLang) {
                case "हिंदी":
                    langCode = "hi";
                    break;
                case "தமிழ்":
                    langCode = "tl";
                    break;
                case "ગુજરાતી":
                    langCode = "gu"; // fallback
                    break;
                case "भोजपुरी":
                    langCode = "bh"; // ISO code if available
                    break;
                case"ಕನ್ನಡ":
                    langCode="kn";
                    break;
            }

            // Save selected language
            prefs.setValue("selected_language", langCode);

            // Apply locale
            LocaleHelper.setLocale(requireContext(), langCode);

            // Restart activity for language changes
            Intent intent = requireActivity().getIntent();
            requireActivity().finish();
            startActivity(intent);

            Toast.makeText(requireContext(),
                    "Language changed to: " + selectedLang, Toast.LENGTH_SHORT).show();
        });

        builder.show();
    }

    // ------------------------------
    // Logout Dialog
    // ------------------------------
    private void showLogoutDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.logout_dailog, null);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        dialogView.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            performLogout();
            dialog.dismiss();
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void performLogout() {
        // Clear prefs
        prefs.clearAll();

        // Redirect to LoginActivity
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        // Finish current activity
        requireActivity().finish();

        // Add animation
        requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
