package com.example.assignment2;

import android.content.Context;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.IntConsumer;

/** Controls one round. Timer callbacks and taps run on the main thread. */
public final class GameLogic {
    private static final long MOLE_DISPLAY_TIME = 1_000L;
    private static final long GAME_DURATION = 30_000L;

    private final Context context;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final Random random = new Random();
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Runnable moleRunnable = this::advanceMole;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = -1;
    private boolean isGameRunning;
    private CountDownTimer gameTimer;
    private long endTime;
    private long nextMoleAt;
    private IntConsumer onGameOver;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;
        if (moleViews.size() != 9) {
            throw new IllegalArgumentException("The board must have nine holes");
        }

        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);
            mole.getImageView().setOnClickListener(view -> handleTap(mole));
        }
    }

    public void setOnGameOver(IntConsumer listener) {
        onGameOver = listener;
    }

    public void startGame() {
        if (isGameRunning) return;
        if (onGameOver == null) {
            throw new IllegalStateException("Set the game-over listener first");
        }
        if (endTime == 0) {
            endTime = SystemClock.elapsedRealtime() + GAME_DURATION;
        }

        isGameRunning = true;
        updateScoreText();
        startTimer();
        if (isGameRunning) startMoleLoop();
    }

    public void startTimer() {
        if (!isGameRunning || gameTimer != null) return;
        long remaining = endTime - SystemClock.elapsedRealtime();
        if (remaining <= 0) {
            endGame();
            return;
        }

        updateTimerText(remaining);
        gameTimer = new CountDownTimer(remaining, 1_000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                updateTimerText(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                endGame();
            }
        }.start();
    }

    private void startMoleLoop() {
        moleRunnable.run();
    }

    private void advanceMole() {
        if (!isGameRunning) return;
        long now = SystemClock.elapsedRealtime();
        if (now >= endTime) {
            endGame();
            return;
        }

        if (now >= nextMoleAt) {
            int nextIndex;
            do {
                nextIndex = random.nextInt(moles.size());
            } while (nextIndex == currentMoleIndex);
            showMole(nextIndex);

            // Align each new appearance to the round clock, even after a slow frame.
            long elapsed = GAME_DURATION - (endTime - now);
            nextMoleAt = now + MOLE_DISPLAY_TIME - elapsed % MOLE_DISPLAY_TIME;
        }
        long delay = Math.max(1L, nextMoleAt - SystemClock.elapsedRealtime());
        moleHandler.postDelayed(moleRunnable, delay);
    }

    private void stopMoleLoop() {
        moleHandler.removeCallbacks(moleRunnable);
    }

    private void showMole(int index) {
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    private void hideMole() {
        if (currentMoleIndex >= 0) {
            moles.get(currentMoleIndex).setVisible(false);
        }
    }

    private void handleTap(Mole mole) {
        if (!isGameRunning || !mole.isVisible() || mole.getIndex() != currentMoleIndex) {
            return;
        }
        // Reject a late tap even if the next callback is still waiting in the queue.
        long now = SystemClock.elapsedRealtime();
        if (now >= nextMoleAt || now >= endTime) return;

        hideMole();
        currentScore++;
        updateScoreText();
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }

    private void updateTimerText(long milliseconds) {
        timeRemaining = (int) ((milliseconds + 999L) / 1_000L);
        timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
    }

    public void pauseGame() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    private void endGame() {
        if (!isGameRunning) return;
        pauseGame();
        hideMole();
        updateTimerText(0);
        onGameOver.accept(currentScore);
    }

    // Save the current appearance too, so rotation cannot give a second hit.
    public void saveState(Bundle out) {
        out.putLong("round_end", endTime);
        out.putLong("next_mole", nextMoleAt);
        out.putInt("score", currentScore);
        out.putInt("mole_index", currentMoleIndex);
        out.putBoolean("mole_visible",
                currentMoleIndex >= 0 && moles.get(currentMoleIndex).isVisible());
    }

    public void restoreState(Bundle state) {
        endTime = state.getLong("round_end");
        nextMoleAt = state.getLong("next_mole");
        currentScore = state.getInt("score");
        currentMoleIndex = state.getInt("mole_index", -1);
        if (currentMoleIndex >= 0 && state.getBoolean("mole_visible")) {
            moles.get(currentMoleIndex).setVisible(true);
        }
    }
}