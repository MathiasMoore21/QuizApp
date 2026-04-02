package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class TopicActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topic);

        EditText etCustom = findViewById(R.id.et_custom_topic);

        findViewById(R.id.card_general).setOnClickListener(v -> startQuiz("General Knowledge"));
        findViewById(R.id.card_science).setOnClickListener(v -> startQuiz("Science and Technology"));
        findViewById(R.id.card_history).setOnClickListener(v -> startQuiz("History and Geography"));
        findViewById(R.id.card_sports).setOnClickListener(v -> startQuiz("Sports"));
        findViewById(R.id.card_movies).setOnClickListener(v -> startQuiz("Movies and Pop Culture"));

        findViewById(R.id.btn_start_custom).setOnClickListener(v -> {
            String topic = etCustom.getText().toString().trim();
            if (topic.isEmpty()) {
                Toast.makeText(this, "Please enter a topic!", Toast.LENGTH_SHORT).show();
            } else {
                startQuiz(topic);
            }
        });
    }

    private void startQuiz(String topic) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("TOPIC", topic);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
}