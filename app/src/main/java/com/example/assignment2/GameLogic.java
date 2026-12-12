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
    private static final int HOLE_COUNT = 9;
    private static final int NO_MOLE = -1;
    private static final long SECOND_MS = 1_000L;
    private static final long MOLE_DISPLAY_TIME = SECOND_MS;
    private static final long GAME_DURATION = 30 * SECOND_MS;

    private static final String STATE_END = "round_end";
    private static final String STATE_NEXT_MOLE = "next_mole";
    private static final String STATE_SCORE = "score";
    private static final String STATE_INDEX = "mole_index";
    private static final String STATE_VISIBLE = "mole_visible";

    private final Context context;
    private final TextView scoreTextView;
    private final TextView timerTextView;
    private final ArrayList<Mole> moles = new ArrayList<>();
    private final Random random = new Random();
    private final Handler moleHandler = new Handler(Looper.getMainLooper());
    private final Runnable moleRunnable = this::advanceMole;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = NO_MOLE;
    private boolean isGameRunning;
    private CountDownTimer gameTimer;
    // Both deadlines use elapsedRealtime(), so a pause cannot extend the round.
    private long endTime;
    private long nextMoleAt;
    private IntConsumer onGameOver;

    public GameLogic(Context context, ArrayList<ImageView> moleViews,
                     TextView scoreText, TextView timerText) {
        this.context = context;
        scoreTextView = scoreText;
        timerTextView = timerText;
        if (moleViews.size() != HOLE_COUNT) {
            throw new IllegalArgumentException("Expected " + HOLE_COUNT + " holes");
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

    /** Start a new round or resume the saved one without resetting its score. */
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
        // A round may already have expired while the activity was in the background.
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
        gameTimer = new CountDownTimer(remaining, SECOND_MS) {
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
            showMole(chooseNextHole());
            long elapsed = GAME_DURATION - (endTime - now);
            nextMoleAt = now + millisUntilNextMole(elapsed);
        }
        long delay = Math.max(1L, nextMoleAt - SystemClock.elapsedRealtime());
        moleHandler.postDelayed(moleRunnable, delay);
    }

    private int chooseNextHole() {
        int nextIndex;
        do {
            nextIndex = random.nextInt(moles.size());
        } while (nextIndex == currentMoleIndex);
        return nextIndex;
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
        if (currentMoleIndex != NO_MOLE) {
            moles.get(currentMoleIndex).setVisible(false);
        }
    }

    private void handleTap(Mole mole) {
        if (!isGameRunning || !mole.isVisible() || mole.getIndex() != currentMoleIndex) {
            return;
        }
        // Reject a late tap even if the next callback is still waiting in the queue.
        long now = SystemClock.elapsedRealtime();
        if (!isTapInTime(now, nextMoleAt, endTime)) return;

        hideMole();
        currentScore++;
        updateScoreText();
    }

    private void updateScoreText() {
        scoreTextView.setText(context.getString(R.string.score_format, currentScore));
    }

    private void updateTimerText(long milliseconds) {
        timeRemaining = secondsForDisplay(milliseconds);
        timerTextView.setText(context.getString(R.string.time_format, timeRemaining));
    }

    // Keep a partial second visible until its final millisecond has passed.
    static int secondsForDisplay(long remainingMs) {
        if (remainingMs <= 0) return 0;
        return (int) ((remainingMs - 1) / SECOND_MS + 1);
    }

    // Align the next appearance to the round clock even after a delayed callback.
    static long millisUntilNextMole(long elapsedMs) {
        return MOLE_DISPLAY_TIME - elapsedMs % MOLE_DISPLAY_TIME;
    }

    // A tap at either deadline is already too late.
    static boolean isTapInTime(long now, long moleDeadline, long roundDeadline) {
        return now < moleDeadline && now < roundDeadline;
    }

    /** Stop UI callbacks while the screen is away. Keep the original deadlines. */
    public void pauseGame() {
        isGameRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    private void endGame() {
        // The timer and the mole loop can reach the deadline on the same frame.
        if (!isGameRunning) return;
        pauseGame();
        hideMole();
        updateTimerText(0);
        onGameOver.accept(currentScore);
    }

    // Save the current appearance too, so rotation cannot give a second hit.
    public void saveState(Bundle out) {
        out.putLong(STATE_END, endTime);
        out.putLong(STATE_NEXT_MOLE, nextMoleAt);
        out.putInt(STATE_SCORE, currentScore);
        out.putInt(STATE_INDEX, currentMoleIndex);
        out.putBoolean(STATE_VISIBLE,
                currentMoleIndex != NO_MOLE && moles.get(currentMoleIndex).isVisible());
    }

    public void restoreState(Bundle state) {
        endTime = state.getLong(STATE_END);
        nextMoleAt = state.getLong(STATE_NEXT_MOLE);
        currentScore = state.getInt(STATE_SCORE);
        currentMoleIndex = state.getInt(STATE_INDEX, NO_MOLE);
        if (currentMoleIndex != NO_MOLE && state.getBoolean(STATE_VISIBLE)) {
            moles.get(currentMoleIndex).setVisible(true);
        }
    }
}