package com.example.assignment2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Objects;

/** Displays the results in the order provided by Leaderboard. */
public final class LeaderboardAdapter extends ArrayAdapter<Player> {
    private final LayoutInflater inflater;

    public LeaderboardAdapter(Context context, List<Player> players) {
        super(context, R.layout.item_leaderboard, players);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        ViewHolder holder;
        if (row == null) {
            row = inflater.inflate(R.layout.item_leaderboard, parent, false);
            holder = new ViewHolder(row);
            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        // A recycled row may have shown a different player. Bind every field again.
        Player player = Objects.requireNonNull(getItem(position));
        holder.avatar.setImageDrawable(player.getPlayerAvatar());
        holder.name.setText(getContext().getString(R.string.player_scored, player.getPlayerName()));
        holder.score.setText(String.valueOf(player.getPlayerScore()));
        return row;
    }

    // Scores are display-only. Tapping a row has no action.
    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public boolean isEnabled(int position) {
        return false;
    }

    private static final class ViewHolder {
        final ImageView avatar;
        final TextView name;
        final TextView score;

        ViewHolder(View row) {
            avatar = row.findViewById(R.id.iv_leaderboard_avatar);
            name = row.findViewById(R.id.tv_leaderboard_name);
            score = row.findViewById(R.id.tv_leaderboard_score);
        }
    }
}