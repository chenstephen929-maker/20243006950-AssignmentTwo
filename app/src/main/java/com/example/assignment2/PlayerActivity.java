package com.example.assignment2;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class PlayerActivity extends AppCompatActivity {
    public static final String EXTRA_SCORE = "com.example.assignment2.FINAL_SCORE";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;
    private int finalScore;
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScreenLayout.show(this, R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        // Appendix A spells the XML id "avator". The Java field follows Appendix D.
        rg_avatar = findViewById(R.id.rg_avator);
        finalScore = getIntent().getIntExtra(EXTRA_SCORE, 0);
        leaderboardInstance = Leaderboard.getInstance();

        tv_playerscore.setText(getString(R.string.score_format, finalScore));
        findViewById(R.id.btn_submit).setOnClickListener(this::onclickSubmit);
    }

    public void onclickSubmit(View view) {
        String name = et_playername.getText().toString().trim();
        if (name.isEmpty()) {
            et_playername.setError(getString(R.string.name_required));
            et_playername.requestFocus();
            return;
        }

        int avatarId = avatarFor(rg_avatar.getCheckedRadioButtonId());
        if (avatarId == 0) {
            Toast.makeText(this, R.string.avatar_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // Prevent a second tap from recording the same round twice.
        view.setEnabled(false);
        Drawable avatar = ContextCompat.getDrawable(getApplicationContext(), avatarId);
        leaderboardInstance.updateLeaderboard(new Player(name, avatar, finalScore));
        startActivity(new Intent(this, LeaderboardActivity.class));
        finish();
    }

    private int avatarFor(int optionId) {
        if (optionId == R.id.rb_grey) return R.drawable.img_grey_mole;
        if (optionId == R.id.rb_blue) return R.drawable.img_blue_mole;
        if (optionId == R.id.rb_orange) return R.drawable.img_orange_mole;
        if (optionId == R.id.rb_green) return R.drawable.img_green_mole;
        if (optionId == R.id.rb_purple) return R.drawable.img_purple_mole;
        if (optionId == R.id.rb_pink) return R.drawable.img_pink_mole;
        return 0;
    }
}