package com.example.subnetiq;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.Random;

public class DrillActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvTimer, tvQuestionCount, tvCurrentStreak, tvTargetIp, tvMaskFeedback;
    private EditText etSubnetMask;
    private CountDownTimer timer;

    private int currentCidr;
    private int questionCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drill);

        dbHelper = new DatabaseHelper(this);

        tvTimer = findViewById(R.id.tvTimer);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvCurrentStreak = findViewById(R.id.tvCurrentStreak);
        tvTargetIp = findViewById(R.id.tvTargetIp);
        tvMaskFeedback = findViewById(R.id.tvMaskFeedback);
        etSubnetMask = findViewById(R.id.etSubnetMask);

        // Core Constraint: Programmatically disable default Android keyboard
        etSubnetMask.setShowSoftInputOnFocus(false);
        etSubnetMask.requestFocus();

        initializeCustomKeypad();
        setupBottomNavigation();
        loadNextQuestion();
    }

    private void initializeCustomKeypad() {
        // Dynamically bind 0-9 keys to avoid boilerplate
        for (int i = 0; i <= 9; i++) {
            int resId = getResources().getIdentifier("btnKey" + i, "id", getPackageName());
            if (resId != 0) {
                final String val = String.valueOf(i);
                findViewById(resId).setOnClickListener(v -> appendToActiveInput(val));
            }
        }

        View btnDot = findViewById(R.id.btnKeyDot);
        if (btnDot != null) btnDot.setOnClickListener(v -> appendToActiveInput("."));

        View btnSubmit = findViewById(R.id.btnKeySubmit);
        if (btnSubmit != null) btnSubmit.setOnClickListener(v -> verifyUserSubmission());
    }

    private void appendToActiveInput(String value) {
        View focused = getCurrentFocus();
        if (focused instanceof EditText) {
            EditText et = (EditText) focused;
            int start = Math.max(et.getSelectionStart(), 0);
            int end = Math.max(et.getSelectionEnd(), 0);
            et.getText().replace(Math.min(start, end), Math.max(start, end), value, 0, value.length());
        }
    }

    private void loadNextQuestion() {
        questionCount++;
        tvQuestionCount.setText("QUESTION " + questionCount + "/10");

        int streak = dbHelper.getCorrectStreak();
        tvCurrentStreak.setText("STREAK: " + streak + " \u2713");

        // Adaptive generation based on current user streak
        Random rand = new Random();
        String currentIp = "192.168." + rand.nextInt(256) + "." + rand.nextInt(256);
        currentCidr = SubnetEngine.getAdaptiveCidrDifficulty(streak);

        tvTargetIp.setText(currentIp + " /" + currentCidr);

        // Reset fields
        etSubnetMask.setText("");
        tvMaskFeedback.setText("");

        start60sTimer();
    }

    private void start60sTimer() {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                tvTimer.setText(String.valueOf(millisUntilFinished / 1000));
            }
            public void onFinish() {
                tvTimer.setText("0");
                processIncorrectAnswer();
            }
        }.start();
    }

    private void verifyUserSubmission() {
        String userAnswer = etSubnetMask.getText().toString().trim();

        // Calculate the actual mask using the engine
        long maskLong = (0xFFFFFFFFL << (32 - currentCidr)) & 0xFFFFFFFFL;
        String correctMask = SubnetEngine.longToIp(maskLong);

        if (userAnswer.equals(correctMask)) {
            tvMaskFeedback.setText("\u2713 Correct");
            tvMaskFeedback.setTextColor(getResources().getColor(R.color.status_correct_green));
            dbHelper.updateProgress(true);

            // Advance to next parameter or next IP drill after brief delay
            etSubnetMask.postDelayed(this::loadNextQuestion, 800);
        } else {
            processIncorrectAnswer();
        }
    }

    private void processIncorrectAnswer() {
        tvMaskFeedback.setText("\u2715 Error");
        tvMaskFeedback.setTextColor(getResources().getColor(R.color.status_error_red));
        dbHelper.updateProgress(false);
        tvCurrentStreak.setText("STREAK: 0");
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_drill);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return itemId == R.id.nav_drill;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}