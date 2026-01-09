package com.example.gujaratiturefalse.screens;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gujaratiturefalse.adapter.QuestionResultAdapter;
import com.example.gujaratiturefalse.databinding.ActivityResultBinding;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {

    private ActivityResultBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup TopBar
        binding.topBar.tvTitle.setText("Review Answers");
        binding.topBar.btnBack.setOnClickListener(v -> finish());

        // Get Data from Intent (Category is needed for Play Again)
        String category = getIntent().getStringExtra("CATEGORY");
        String historyJson = getIntent().getStringExtra("HISTORY_DATA");

        // Load History List
        if (historyJson != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<Map<String, Object>>>() {
            }.getType();
            List<Map<String, Object>> historyList = gson.fromJson(historyJson, type);

            if (historyList != null && !historyList.isEmpty()) {
                binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
                binding.rvHistory.setAdapter(new QuestionResultAdapter(historyList));
            }
        }

        // Action Buttons
        binding.btnPlayAgain.setOnClickListener(v -> {
            if (category != null) {
                Intent intent = new Intent(this, GameActivity.class);
                intent.putExtra("category_name", category);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

        binding.btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
