package com.example.subnetiq;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class HomeActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvQuestionsStat, tvAccuracyStat, tvAvgTimeStat, tvTierLevel, tvStreakStatus;
    private ProgressBar pbStreak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);

        // Bind UI
        tvQuestionsStat = findViewById(R.id.tvQuestionsStat);
        tvAccuracyStat = findViewById(R.id.tvAccuracyStat);
        tvAvgTimeStat = findViewById(R.id.tvAvgTimeStat);
        tvTierLevel = findViewById(R.id.tvTierLevel);
        tvStreakStatus = findViewById(R.id.tvStreakStatus);
        pbStreak = findViewById(R.id.pbStreak);

        MaterialButton btnStartDrill = findViewById(R.id.btnStartDrill);
        btnStartDrill.setOnClickListener(v -> {
            startActivity(new Intent(this, DrillActivity.class));
            overridePendingTransition(0, 0);
        });

        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardStats();
    }

    private void refreshDashboardStats() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT total_attempts, total_correct, correct_streak FROM learner_progress WHERE id = 1", null);

        int attempts = 0;
        int correct = 0;
        int streak = 0;

        if (cursor.moveToFirst()) {
            attempts = cursor.getInt(0);
            correct = cursor.getInt(1);
            streak = cursor.getInt(2);
        }
        cursor.close();

        // Calculate and set metrics
        tvQuestionsStat.setText(String.valueOf(attempts));
        int accuracy = (attempts > 0) ? (int) (((float) correct / attempts) * 100) : 0;
        tvAccuracyStat.setText(accuracy + "%");
        tvAvgTimeStat.setText("--s"); // Hardcoded until timer tracking is added to DB

        // Adaptive Tier Logic
        int tier = 1;
        int maxStreak = 3;

        if (streak >= 10) { tier = 4; maxStreak = 10; }
        else if (streak >= 6) { tier = 3; maxStreak = 10; }
        else if (streak >= 3) { tier = 2; maxStreak = 6; }

        tvTierLevel.setText("Tier " + tier + " of 5");
        pbStreak.setMax(maxStreak);
        pbStreak.setProgress(streak);

        int needed = maxStreak - streak;
        if (tier == 4) {
            tvStreakStatus.setText("Current streak: " + streak + " correct (Mastery Level)");
        } else {
            tvStreakStatus.setText("Current streak: " + streak + " correct (" + needed + " more to Tier " + (tier + 1) + ")");
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_drill) {
                startActivity(new Intent(this, DrillActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return itemId == R.id.nav_home;
        });
    }
}