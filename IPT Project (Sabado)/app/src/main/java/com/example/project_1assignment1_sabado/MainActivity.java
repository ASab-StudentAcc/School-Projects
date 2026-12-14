package com.example.project_1assignment1_sabado;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private static final String PREFERENCES_NAME = "student_app_preferences";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final int MENU_SETTINGS = 1;
    private static final int MENU_ACCOUNT_SETTINGS = 2;

    private static final String[][] NOTIFICATIONS = {
            {"Intramurals registration", "Registration opens next Monday. Sign up at the Student Affairs office.", "Today • 9:15 AM"},
            {"Tuition payment reminder", "Your next tuition installment is due on November 15, 2026.", "Today • 8:00 AM"},
            {"Grades posted", "Your second-semester grades are now available in the Grades section.", "Yesterday • 4:30 PM"},
            {"Library schedule", "The library will close early this Friday for scheduled maintenance.", "Yesterday • 1:10 PM"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        int themeMode = preferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(themeMode);

        super.onCreate(savedInstanceState);
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        Button profileButton = findViewById(R.id.superButton);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openProfilePage(view);
            }
        });

        Button gradesButton = findViewById(R.id.gradesButton);
        gradesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openGradesPage(view);
            }
        });

        Button accountabilitiesButton = findViewById(R.id.accountabilitiesButton);
        accountabilitiesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openAccountabilitiesPage(view);
            }
        });

        Button evaluationButton = findViewById(R.id.evaluationButton);
        evaluationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openEvaluationPage(view);
            }
        });

        ImageView notificationBell = findViewById(R.id.notificationBell);
        notificationBell.setOnClickListener(this::showNotifications);

        ImageView menuIcon = findViewById(R.id.menuIcon);
        menuIcon.setOnClickListener(this::showSettingsMenu);
    }

    private void openProfilePage(View view) {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    private void openGradesPage(View view) {
        startActivity(new Intent(this, GradesActivity.class));
    }

    private void openAccountabilitiesPage(View view) {
        startActivity(new Intent(this, AccountabilitiesActivity.class));
    }

    private void openEvaluationPage(View view) {
        startActivity(new Intent(this, EvaluationActivity.class));
    }

    private void showNotifications(View anchor) {
        int popupWidth = Math.min(dp(360), getResources().getDisplayMetrics().widthPixels - dp(24));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(10));
        content.setBackground(roundedBackground(R.color.card_color, dp(14)));

        TextView heading = new TextView(this);
        heading.setText("Notifications");
        heading.setTextColor(color(R.color.primary_text));
        heading.setTextSize(18);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        content.addView(heading);

        TextView count = new TextView(this);
        count.setText("You have " + NOTIFICATIONS.length + " recent notifications");
        count.setTextColor(color(R.color.secondary_text));
        count.setTextSize(13);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        countParams.bottomMargin = dp(8);
        content.addView(count, countParams);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout notificationList = new LinearLayout(this);
        notificationList.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < NOTIFICATIONS.length; i++) {
            if (i > 0) {
                View divider = new View(this);
                divider.setBackgroundColor(color(R.color.secondary_text));
                notificationList.addView(divider, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(10), 0, dp(10));

            TextView title = new TextView(this);
            title.setText(NOTIFICATIONS[i][0]);
            title.setTextColor(color(R.color.primary_text));
            title.setTextSize(15);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            row.addView(title);

            TextView message = new TextView(this);
            message.setText(NOTIFICATIONS[i][1]);
            message.setTextColor(color(R.color.secondary_text));
            message.setTextSize(14);
            LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            messageParams.topMargin = dp(3);
            row.addView(message, messageParams);

            TextView timestamp = new TextView(this);
            timestamp.setText(NOTIFICATIONS[i][2]);
            timestamp.setTextColor(color(R.color.secondary_text));
            timestamp.setTextSize(12);
            LinearLayout.LayoutParams timestampParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            timestampParams.topMargin = dp(5);
            row.addView(timestamp, timestampParams);

            notificationList.addView(row);
        }

        scrollView.addView(notificationList);
        content.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(320)));

        PopupWindow popup = new PopupWindow(
                content, popupWidth, LinearLayout.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(10));
        popup.showAsDropDown(anchor, -popupWidth + anchor.getWidth(), dp(6));
    }

    private void showSettingsMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        Menu menu = popupMenu.getMenu();
        menu.add(Menu.NONE, MENU_SETTINGS, Menu.NONE, "Settings");
        menu.add(Menu.NONE, MENU_ACCOUNT_SETTINGS, Menu.NONE, "Account settings");
        popupMenu.setOnMenuItemClickListener(this::onSettingsMenuItemSelected);
        popupMenu.show();
    }

    private boolean onSettingsMenuItemSelected(MenuItem item) {
        if (item.getItemId() == MENU_SETTINGS) {
            showAppearanceSettings();
            return true;
        }
        if (item.getItemId() == MENU_ACCOUNT_SETTINGS) {
            showAccountSettings();
            return true;
        }
        return false;
    }

    private void showAppearanceSettings() {
        SharedPreferences preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE);
        int currentMode = preferences.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        int selectedIndex = currentMode == AppCompatDelegate.MODE_NIGHT_NO ? 0
                : currentMode == AppCompatDelegate.MODE_NIGHT_YES ? 1 : 2;
        String[] modes = {"Light mode", "Dark mode", "Use device setting"};
        int[] modeValues = {
                AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.MODE_NIGHT_YES,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        };

        new AlertDialog.Builder(this)
                .setTitle("Appearance")
                .setSingleChoiceItems(modes, selectedIndex, (dialog, which) -> {
                    preferences.edit().putInt(KEY_THEME_MODE, modeValues[which]).apply();
                    AppCompatDelegate.setDefaultNightMode(modeValues[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAccountSettings() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Account settings")
                .setMessage("Signed in as " + currentUser.getEmail())
                .setPositiveButton("Log out", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(this, AuthActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private GradientDrawable roundedBackground(int colorResource, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color(colorResource));
        background.setCornerRadius(radius);
        return background;
    }

    private int color(int colorResource) {
        return ContextCompat.getColor(this, colorResource);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
