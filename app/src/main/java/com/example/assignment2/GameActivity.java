package com.example.assignment2;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {
    private static final long ROUND_MS = 30_000L;
    private static final String STATE_END = "round_end";

    private long endTime;
    private TextView timerText;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScreenLayout.show(this, R.layout.activity_game);
        timerText = findViewById(R.id.tv_timer_text);
        endTime = savedInstanceState == null
                ? SystemClock.elapsedRealtime() + ROUND_MS
                : savedInstanceState.getLong(STATE_END);
    }

    @Override
    protected void onResume() {
        super.onResume();
        long remaining = endTime - SystemClock.elapsedRealtime();
        if (remaining <= 0) {
            finishRound(0);
            return;
        }

        showTime(remaining);
        timer = new CountDownTimer(remaining, 1_000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                showTime(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                // Part C tests navigation. Part D will supply the score from GameLogic.
                finishRound(0);
            }
        }.start();
    }

    private void showTime(long milliseconds) {
        long seconds = (milliseconds + 999L) / 1_000L;
        timerText.setText(getString(R.string.time_format, seconds));
    }

    private void finishRound(int score) {
        if (isFinishing()) return;
        Intent player = new Intent(this, PlayerActivity.class);
        player.putExtra(PlayerActivity.EXTRA_SCORE, score);
        startActivity(player);
        finish();
    }

    @Override
    protected void onPause() {
        // A round left via Back must never open the player screen later.
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putLong(STATE_END, endTime);
        super.onSaveInstanceState(outState);
    }
}