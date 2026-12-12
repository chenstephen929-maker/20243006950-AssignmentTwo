package com.example.assignment2;

import java.util.ArrayList;

/** Both activities use the same in-memory top five for this app process. */
public final class Leaderboard {
    private static final int MAX_LEADERBOARD_SIZE = 5;
    private static final Leaderboard leaderboardInstance = new Leaderboard();

    private final ArrayList<Player> leaderboard = new ArrayList<>();

    private Leaderboard() {}

    public static Leaderboard getInstance() {
        return leaderboardInstance;
    }

    public void updateLeaderboard(Player newPlayer) {
        // Pass entries with equal scores so the earlier submission keeps its position.
        int index = 0;
        while (index < leaderboard.size()
                && leaderboard.get(index).getPlayerScore() >= newPlayer.getPlayerScore()) {
            index++;
        }
        leaderboard.add(index, newPlayer);
        if (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(MAX_LEADERBOARD_SIZE);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}