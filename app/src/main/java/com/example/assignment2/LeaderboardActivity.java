package com.example.assignment2;

import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScreenLayout.show(this, R.layout.activity_leaderboard);

        ListView list = findViewById(R.id.lv_leaderboard);
        list.setEmptyView(findViewById(R.id.tv_empty_leaderboard));

        // Each visit reads a new snapshot of the current top five.
        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();
        list.setAdapter(new LeaderboardAdapter(this, players));
    }
}