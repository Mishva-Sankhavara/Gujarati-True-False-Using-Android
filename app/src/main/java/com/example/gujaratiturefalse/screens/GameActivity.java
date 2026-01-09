package com.example.gujaratiturefalse.screens;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gujaratiturefalse.R;
import com.example.gujaratiturefalse.databinding.ActivityGameBinding;
import com.example.gujaratiturefalse.model.HomeCategoryData;
import com.example.gujaratiturefalse.model.Question;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameActivity extends AppCompatActivity {

    private ActivityGameBinding binding;
    private CountDownTimer timer;
    private List<Question> questionList;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int hearts = 5;

    private String categoryName;
    private boolean isInteractionLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().getExtras() != null) {
            for (String key : getIntent().getExtras().keySet()) {
                Object value = getIntent().getExtras().get(key);
                System.out.println("DEBUG: Intent Extra Key: " + key + " Value: " + value);
            }
        }

        categoryName = getIntent().getStringExtra("category_name");
        System.out.println("DEBUG: GameActivity onCreate categoryName: " + categoryName);

        if (categoryName == null) {
            Toast.makeText(this, "Error: No Category", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadQuestions();
    }

    private void loadQuestions() {
        new Thread(() -> {
            try {
                InputStream is = getAssets().open("questions.json");
                int size = is.available();
                byte[] buffer = new byte[size];
                is.read(buffer);
                is.close();
                String json = new String(buffer, StandardCharsets.UTF_8);

                Gson gson = new Gson();
                HomeCategoryData data = gson.fromJson(json, HomeCategoryData.class);

                System.out.println("DEBUG: Received Category: " + categoryName); // LOGGING
                List<Question> tempQuestions = new ArrayList<>();
                for (HomeCategoryData.CategoryItem item : data.getCategories()) {
                    // Use trim() to avoid whitespace issues
                    if (item.getName().trim().equals(categoryName.trim())) {
                        tempQuestions.addAll(item.getQuestions());
                        break;
                    }
                }
                Collections.shuffle(tempQuestions);

                runOnUiThread(() -> {
                    questionList = tempQuestions;
                    if (questionList == null || questionList.isEmpty()) {
                        System.out.println("DEBUG: No questions found. JSON Categories: ");
                        for (HomeCategoryData.CategoryItem item : data.getCategories()) {
                            System.out.println(" - " + item.getName());
                        }

                        Toast.makeText(this, "No questions found for: " + categoryName, Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        initViews();
                        loadNextQuestion();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void initViews() {
        binding.btnTrue.setOnClickListener(v -> handleAnswer(v, true));
        binding.btnFalse.setOnClickListener(v -> handleAnswer(v, false));
        binding.btnBack.setOnClickListener(v -> showExitDialog());
        updateHeartsUI();
    }

    private long startTime;

    private void loadNextQuestion() {
        if (currentQuestionIndex == 0) {
            startTime = System.currentTimeMillis();
        }

        if (currentQuestionIndex >= questionList.size()) {
            endGame();
            return;
        }

        isInteractionLocked = false;
        Question q = questionList.get(currentQuestionIndex);
        binding.tvQuestion.setText(q.getQuestion());
        binding.tvQuestionCount.setText("Question\n" + (currentQuestionIndex + 1) + "/" + questionList.size());

        // Reset Buttons
        resetButton(binding.btnTrue);
        resetButton(binding.btnFalse);

        startTimer();
    }

    private void resetButton(View view) {
        view.setTranslationX(0);
        view.setScaleX(1f);
        view.setScaleY(1f);
        view.setAlpha(1f);
    }

    private void startTimer() {
        if (timer != null)
            timer.cancel();

        timer = new CountDownTimer(20000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvTimerText.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                binding.tvTimerText.setText("0");
                handleTimeOut();
            }
        }.start();
    }

    private void handleTimeOut() {
        if (isInteractionLocked)
            return;
        isInteractionLocked = true;

        loseHeart();
        // Delay then next question
        new android.os.Handler().postDelayed(() -> {
            currentQuestionIndex++;
            loadNextQuestion();
        }, 3000);
    }

    private void handleAnswer(View clickedView, boolean userChoice) {
        if (isInteractionLocked)
            return;
        isInteractionLocked = true;
        if (timer != null)
            timer.cancel();

        Question currentQ = questionList.get(currentQuestionIndex);
        boolean isCorrect = (userChoice == currentQ.isAnswer());

        if (isCorrect) {
            score += 1;
        } else {
            loseHeart();
        }

        // Animation
        View otherView = userChoice ? binding.btnFalse : binding.btnTrue;
        otherView.animate().alpha(0f).setDuration(300).start();

        float parentCenter = binding.layoutButtons.getWidth() / 2f;
        float viewCenter = clickedView.getX() + clickedView.getWidth() / 2f;
        float translationX = parentCenter - viewCenter;

        clickedView.animate()
                .translationX(translationX)
                .scaleX(1.0f) // Grow more visible
                .scaleY(1.0f)
                .setDuration(500)
                .withEndAction(() -> {
                    clickedView.postDelayed(() -> {
                        currentQuestionIndex++;
                        loadNextQuestion();
                    }, 500);
                })
                .start();
        saveQuestionResult(currentQ, userChoice, isCorrect);
    }

    private void loseHeart() {
        hearts--;
        updateHeartsUI();
        if (hearts <= 0) {
            Toast.makeText(this, "Game Over!", Toast.LENGTH_SHORT).show();
            endGame();
        }
    }

    private void updateHeartsUI() {
        // Assuming 5 hearts in layout based on last user edit
        int childCount = binding.layoutHearts.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView heart = (ImageView) binding.layoutHearts.getChildAt(i);
            if (i < hearts) {
                heart.setVisibility(View.VISIBLE);
            } else {
                heart.setVisibility(View.INVISIBLE);
            }
        }
    }

    // List to store detailed results for each question
    private ArrayList<Map<String, Object>> userAnswersList = new ArrayList<>();

    private void saveQuestionResult(Question q, boolean userAnswer, boolean isCorrect) {
        Map<String, Object> answerMap = new HashMap<>();
        answerMap.put("question", q.getQuestion());
        answerMap.put("correctAnswer", q.isAnswer());
        answerMap.put("userAnswer", userAnswer);
        answerMap.put("isCorrect", isCorrect);
        userAnswersList.add(answerMap);
    }

    private void endGame() {
        if (timer != null)
            timer.cancel();

        // Disable interactions
        binding.btnTrue.setEnabled(false);
        binding.btnFalse.setEnabled(false);

        saveGameResults();
    }

    private void saveGameResults() {

        // Save local high score (offline backup)
        android.content.SharedPreferences prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE);
        int localHigh = prefs.getInt("local_high_score", 0);
        if (score > localHigh) {
            prefs.edit().putInt("local_high_score", score).apply();
        }

        // Calculate Time Taken
        long durationMillis = System.currentTimeMillis() - startTime;
        long seconds = (durationMillis / 1000) % 60;
        long minutes = (durationMillis / (1000 * 60)) % 60;
        String timeTaken = String.format("%02d:%02d", minutes, seconds);

        com.google.firebase.auth.FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            startLeaderboard();
            return;
        }

        String uid = user.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> leaderboardData = new HashMap<>();
        leaderboardData.put("name",
                user.getDisplayName() == null ? "Player" : user.getDisplayName());
        leaderboardData.put("score", score);
        leaderboardData.put("uid", uid);

        // Unique ID for Category-Specific Leaderboard
        String docId = uid + "_" + categoryName;

        // New Fields
        leaderboardData.put("hearts", hearts > 0 ? hearts : 0);
        leaderboardData.put("timeTaken", timeTaken);
        leaderboardData.put("category", categoryName);
        leaderboardData.put("totalQuestions", questionList != null ? questionList.size() : 10);
        leaderboardData.put("history", userAnswersList);

        // Update if higher score OR if it's a new entry
        db.collection("leaderboard").document(docId).get()
                .addOnSuccessListener(snapshot -> {
                    long oldScore = -1;
                    if (snapshot.exists() && snapshot.contains("score")) {
                        oldScore = snapshot.getLong("score");
                    }

                    if (score >= oldScore) {
                        db.collection("leaderboard")
                                .document(docId)
                                .set(leaderboardData);
                    }
                    // Navigate to Result Screen regardless of high score
                    startLeaderboard();
                })
                .addOnFailureListener(e -> startLeaderboard());
    }

    private void startLeaderboard() {
        Intent intent = new Intent(this, LeaderboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showExitDialog() {
        if (timer != null)
            timer.cancel();

        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_exit_game);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);

        dialog.findViewById(R.id.btnYes).setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.findViewById(R.id.btnNo).setOnClickListener(v -> {
            dialog.dismiss();
            startTimer(); // Resume timer
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null)
            timer.cancel();
    }
}
