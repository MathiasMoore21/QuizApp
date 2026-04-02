package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ScoreActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        int score   = getIntent().getIntExtra("SCORE", 0);
        int total   = getIntent().getIntExtra("TOTAL", 5);
        int avgTime = getIntent().getIntExtra("AVG_TIME", 0);
        String topic = getIntent().getStringExtra("TOPIC");

        // Bind views
        TextView tvTopic      = findViewById(R.id.tv_score_topic);
        TextView tvScoreNum   = findViewById(R.id.tv_score_num);
        TextView tvScoreDenom = findViewById(R.id.tv_score_denom);
        TextView tvTitle      = findViewById(R.id.tv_result_title);
        TextView tvSub        = findViewById(R.id.tv_result_sub);
        TextView tvCorrect    = findViewById(R.id.tv_stat_correct);
        TextView tvWrong      = findViewById(R.id.tv_stat_wrong);
        TextView tvTime       = findViewById(R.id.tv_stat_time);
        Button btnRetry       = findViewById(R.id.btn_retry);
        Button btnNewTopic    = findViewById(R.id.btn_new_topic);

        // Populate
        tvTopic.setText(topic);
        tvScoreNum.setText(String.valueOf(score));
        tvScoreDenom.setText("out of " + total);
        tvCorrect.setText(String.valueOf(score));
        tvWrong.setText(String.valueOf(total - score));
        tvTime.setText(avgTime + "s");

        // Result message based on score
        double pct = (double) score / total;
        if (pct == 1.0) {
            tvTitle.setText("Perfect score! 🏆");
            tvSub.setText("Absolutely flawless — well done!");
        } else if (pct >= 0.8) {
            tvTitle.setText("Great job! 🎉");
            tvSub.setText("You scored " + Math.round(pct * 100) + "% — almost perfect!");
        } else if (pct >= 0.6) {
            tvTitle.setText("Not bad! 😊");
            tvSub.setText("You scored " + Math.round(pct * 100) + "% — keep it up!");
        } else if (pct >= 0.4) {
            tvTitle.setText("Keep practicing! 😐");
            tvSub.setText("You scored " + Math.round(pct * 100) + "% — you'll get there!");
        } else {
            tvTitle.setText("Better luck next time 😢");
            tvSub.setText("You scored " + Math.round(pct * 100) + "% — don't give up!");
        }

        // Retry same topic
        btnRetry.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("TOPIC", topic);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        // New topic
        btnNewTopic.setOnClickListener(v -> {
            Intent intent = new Intent(this, TopicActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }
}