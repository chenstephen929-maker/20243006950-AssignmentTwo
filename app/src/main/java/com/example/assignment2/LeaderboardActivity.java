package com.example.assignment2;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {
    // Each row in the Part B layout has a container, an avatar, a name and a score.
    private static final int[][] ROWS = {
            {R.id.row_leaderboard_1, R.id.iv_leaderboard_avatar1,
                    R.id.tv_leaderboard_name1, R.id.tv_leaderboard_score1},
            {R.id.row_leaderboard_2, R.id.iv_leaderboard_avatar2,
                    R.id.tv_leaderboard_name2, R.id.tv_leaderboard_score2},
            {R.id.row_leaderboard_3, R.id.iv_leaderboard_avatar3,
                    R.id.tv_leaderboard_name3, R.id.tv_leaderboard_score3},
            {R.id.row_leaderboard_4, R.id.iv_leaderboard_avatar4,
                    R.id.tv_leaderboard_name4, R.id.tv_leaderboard_score4},
            {R.id.row_leaderboard_5, R.id.iv_leaderboard_avatar5,
                    R.id.tv_leaderboard_name5, R.id.tv_leaderboard_score5}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScreenLayout.show(this, R.layout.activity_leaderboard);

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();
        findViewById(R.id.tv_empty_leaderboard).setVisibility(
                players.isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < players.size(); i++) {
            showPlayer(ROWS[i], players.get(i));
        }
    }

    private void showPlayer(int[] ids, Player player) {
        View row = findViewById(ids[0]);
        ImageView avatar = row.findViewById(ids[1]);
        TextView name = row.findViewById(ids[2]);
        TextView score = row.findViewById(ids[3]);

        avatar.setImageDrawable(player.getPlayerAvatar());
        name.setText(getString(R.string.player_scored, player.getPlayerName()));
        score.setText(String.valueOf(player.getPlayerScore()));
        row.setVisibility(View.VISIBLE);
    }
}