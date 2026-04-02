package com.example.quizapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Header views
    private TextView tvTopic, tvScoreLive, tvTimer, tvProgress;
    private ProgressBar progressQuiz;
    private SoundManager soundManager;


    // Loading / quiz layouts
    private View layoutLoading, layoutQuiz;

    // Question + feedback
    private TextView tvQuestion;
    private TextView tvOptionA, tvOptionB, tvOptionC, tvOptionD;
    private TextView lblA, lblB, lblC, lblD;
    private LinearLayout btnOptionA, btnOptionB, btnOptionC, btnOptionD;
    private LinearLayout layoutFeedback;
    private TextView tvFeedbackIcon, tvFeedback;
    private Button btnNext;

    // State
    private List<Question> questions;
    private int currentIndex = 0;
    private int score = 0;
    private boolean answered = false;
    private String topic;
    private CountDownTimer countDownTimer;
    private int totalTimeSpent = 0;
    private int timeLeft = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SoundManager
        soundManager = new SoundManager(this);

        // Start background music
        soundManager.startBackgroundMusic();



        // Bind header views
        tvTopic      = findViewById(R.id.tv_topic);
        tvScoreLive  = findViewById(R.id.tv_score_live);
        tvTimer      = findViewById(R.id.tv_timer);
        tvProgress   = findViewById(R.id.tv_progress);
        progressQuiz = findViewById(R.id.progress_quiz);

        findViewById(R.id.progress_quiz).setVisibility(View.INVISIBLE);
        tvProgress.setVisibility(View.INVISIBLE);
        tvTimer.setVisibility(View.INVISIBLE);

        // Bind layouts
        layoutLoading = findViewById(R.id.layout_loading);
        layoutQuiz    = findViewById(R.id.layout_quiz);

        layoutLoading.setVisibility(View.VISIBLE);
        layoutQuiz.setVisibility(View.GONE);

        // Bind question views
        tvQuestion  = findViewById(R.id.tv_question);
        tvOptionA   = findViewById(R.id.tv_option_a);
        tvOptionB   = findViewById(R.id.tv_option_b);
        tvOptionC   = findViewById(R.id.tv_option_c);
        tvOptionD   = findViewById(R.id.tv_option_d);
        lblA        = findViewById(R.id.lbl_a);
        lblB        = findViewById(R.id.lbl_b);
        lblC        = findViewById(R.id.lbl_c);
        lblD        = findViewById(R.id.lbl_d);
        btnOptionA  = findViewById(R.id.btn_option_a);
        btnOptionB  = findViewById(R.id.btn_option_b);
        btnOptionC  = findViewById(R.id.btn_option_c);
        btnOptionD  = findViewById(R.id.btn_option_d);

        // Bind feedback views
        layoutFeedback  = findViewById(R.id.layout_feedback);
        tvFeedbackIcon  = findViewById(R.id.tv_feedback_icon);
        tvFeedback      = findViewById(R.id.tv_feedback);
        btnNext         = findViewById(R.id.btn_next);

        // Get topic from intent
        topic = getIntent().getStringExtra("TOPIC");
        tvTopic.setText(topic.toUpperCase());

        // Fetch questions
        AnthropicClient.generateQuestions(topic, new AnthropicClient.QuizCallback() {
            @Override
            public void onSuccess(List<Question> result) {
                runOnUiThread(() -> {
                    questions = result;
                    progressQuiz.setMax(questions.size());
                    layoutLoading.setVisibility(View.GONE);
                    layoutQuiz.setVisibility(View.VISIBLE);
                    showQuestion();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    layoutLoading.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this,
                            "Error: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });

        // Option click listeners
        btnOptionA.setOnClickListener(v -> handleAnswer(0));
        btnOptionB.setOnClickListener(v -> handleAnswer(1));
        btnOptionC.setOnClickListener(v -> handleAnswer(2));
        btnOptionD.setOnClickListener(v -> handleAnswer(3));

        // Next button
        btnNext.setOnClickListener(v -> {
            if (countDownTimer != null) countDownTimer.cancel();
            currentIndex++;
            if (currentIndex < questions.size()) {
                showQuestion();
            } else {
                goToScore();
            }
        });
    }

    private void showQuestion() {
        answered = false;
        layoutFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);

        // Reset option backgrounds
        resetOptionBackground(btnOptionA, lblA);
        resetOptionBackground(btnOptionB, lblB);
        resetOptionBackground(btnOptionC, lblC);
        resetOptionBackground(btnOptionD, lblD);

        // Enable all options
        btnOptionA.setEnabled(true);
        btnOptionB.setEnabled(true);
        btnOptionC.setEnabled(true);
        btnOptionD.setEnabled(true);

        // Update progress
        Question q = questions.get(currentIndex);
        tvProgress.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        progressQuiz.setProgress(currentIndex + 1);
        tvScoreLive.setText("Score: " + score);

        // Set question text
        tvQuestion.setText(q.getQuestionText());

        // Set option texts
        List<String> opts = q.getOptions();
        tvOptionA.setText(opts.get(0));
        tvOptionB.setText(opts.get(1));
        tvOptionC.setText(opts.get(2));
        tvOptionD.setText(opts.get(3));

        // Start timer
        startTimer();
    }

    private void startTimer() {
        timeLeft = 30;
        tvTimer.setText(String.valueOf(timeLeft));

        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeft = (int) (millisUntilFinished / 1000);
                tvTimer.setText(String.valueOf(timeLeft));

                // Turn timer red when under 10 seconds
                if (timeLeft <= 10) {
                    tvTimer.setBackgroundResource(R.drawable.bg_option_wrong);
                } else {
                    tvTimer.setBackgroundResource(R.drawable.bg_timer_ring);
                }
            }

            @Override
            public void onFinish() {
                // Time's up — treat as wrong answer
                tvTimer.setText("0");
                if (!answered) {
                    handleAnswer(-1);
                }
            }
        }.start();
    }

    private void handleAnswer(int selectedIndex) {
        if (answered) return;
        answered = true;

        if (countDownTimer != null) countDownTimer.cancel();
        totalTimeSpent += (10 - timeLeft);

        Question q = questions.get(currentIndex);
        boolean isCorrect = (selectedIndex == q.getCorrectIndex());

        if (isCorrect) {
            score++;
            soundManager.playCorrectSound();
            tvFeedbackIcon.setText("✅");
            tvFeedback.setText("Correct! Nice one!");
            tvFeedback.setTextColor(Color.parseColor("#16A34A"));
        } else {
            soundManager.playWrongSound();
            tvFeedbackIcon.setText("❌");
            String[] labels = {"A", "B", "C", "D"};
            String correctLabel = q.getCorrectIndex() >= 0 ? labels[q.getCorrectIndex()] : "?";
            tvFeedback.setText("Wrong! Correct answer: " + correctLabel);
            tvFeedback.setTextColor(Color.parseColor("#E11D48"));
        }

        // Highlight buttons
        List<LinearLayout> buttons = Arrays.asList(btnOptionA, btnOptionB, btnOptionC, btnOptionD);
        List<TextView> labels = Arrays.asList(lblA, lblB, lblC, lblD);

        for (int i = 0; i < buttons.size(); i++) {
            buttons.get(i).setEnabled(false);
            if (i == q.getCorrectIndex()) {
                buttons.get(i).setBackgroundResource(R.drawable.bg_option_correct);
                labels.get(i).setBackgroundColor(Color.parseColor("#16A34A"));
                labels.get(i).setTextColor(Color.WHITE);
            } else if (i == selectedIndex) {
                buttons.get(i).setBackgroundResource(R.drawable.bg_option_wrong);
                labels.get(i).setBackgroundColor(Color.parseColor("#E11D48"));
                labels.get(i).setTextColor(Color.WHITE);
            }
        }

        tvScoreLive.setText("Score: " + score);
        layoutFeedback.setVisibility(View.VISIBLE);
        btnNext.setVisibility(View.VISIBLE);
    }

    private void resetOptionBackground(LinearLayout btn, TextView lbl) {
        btn.setBackgroundResource(R.drawable.bg_option_default);
        lbl.setBackgroundResource(R.drawable.bg_stat_box);
        lbl.setTextColor(Color.parseColor("#6B7280"));
    }

    private void goToScore() {
        int avgTime = questions.size() > 0 ? totalTimeSpent / questions.size() : 0;
        Intent intent = new Intent(MainActivity.this, ScoreActivity.class);
        intent.putExtra("SCORE", score);
        intent.putExtra("TOTAL", questions.size());
        intent.putExtra("TOPIC", topic);
        intent.putExtra("AVG_TIME", avgTime);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (soundManager != null) soundManager.release();
    }
}