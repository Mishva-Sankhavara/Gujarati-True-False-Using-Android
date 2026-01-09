package com.example.gujaratiturefalse.screens;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.gujaratiturefalse.adapter.LeaderboardAdapter;
import com.example.gujaratiturefalse.databinding.ActivityLeaderboardBinding;
import com.example.gujaratiturefalse.model.LeaderboardEntry;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private ActivityLeaderboardBinding binding;
    private final List<LeaderboardEntry> list = new ArrayList<>();
    private final List<LeaderboardEntry> allEntries = new ArrayList<>();
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLeaderboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.topBar.tvTitle.setText("Leaderboard");
        binding.topBar.btnBack.setOnClickListener(v -> finish());

        binding.rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
        binding.rvLeaderboard.setAdapter(new LeaderboardAdapter(list, this::openResultScreen));

        com.google.firebase.auth.FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = (user != null) ? user.getUid() : "";

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterLeaderboard(tab.getText().toString());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        loadLeaderboard();
    }

    private void loadLeaderboard() {
        binding.progressBar.setVisibility(View.VISIBLE);
        FirebaseFirestore.getInstance()
                .collection("leaderboard")
                .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    allEntries.clear();
                    if (!snapshot.isEmpty()) {
                        allEntries.addAll(snapshot.toObjects(LeaderboardEntry.class));
                    }
                    setupTabs();
                    binding.progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Offline", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateLeaderboardUI(List<LeaderboardEntry> fullList) {
        com.google.firebase.auth.FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = (user != null) ? user.getUid() : "";

        // Assign ranks (1-based)
        for (int i = 0; i < fullList.size(); i++) {
            fullList.get(i).setRank(i + 1);
            fullList.get(i).setCurrentUser(fullList.get(i).getUid() != null && fullList.get(i).getUid().equals(uid));
        }

        // Handle visibility of the entire top section
        binding.layoutTopThree.setVisibility(fullList.isEmpty() ? View.GONE : View.VISIBLE);

        // Rank 1 (Index 0)
        if (fullList.size() > 0) {
            binding.layoutRank1.setVisibility(View.VISIBLE);
            LeaderboardEntry rank1 = fullList.get(0);
            binding.tvRank1Name.setText(rank1.getName());
            binding.tvRank1Score.setText(rank1.getScore() + " pts");
            binding.layoutRank1.setOnClickListener(v -> openResultScreen(rank1));
        } else {
            binding.layoutRank1.setVisibility(View.INVISIBLE);
            binding.layoutRank1.setOnClickListener(null);
        }

        // Rank 2 (Index 1)
        if (fullList.size() > 1) {
            binding.layoutRank2.setVisibility(View.VISIBLE);
            LeaderboardEntry rank2 = fullList.get(1);
            binding.tvRank2Name.setText(rank2.getName());
            binding.tvRank2Score.setText(rank2.getScore() + " pts");
            binding.layoutRank2.setOnClickListener(v -> openResultScreen(rank2));
        } else {
            binding.layoutRank2.setVisibility(View.INVISIBLE);
            binding.layoutRank2.setOnClickListener(null);
        }

        // Rank 3 (Index 2)
        if (fullList.size() > 2) {
            binding.layoutRank3.setVisibility(View.VISIBLE);
            LeaderboardEntry rank3 = fullList.get(2);
            binding.tvRank3Name.setText(rank3.getName());
            binding.tvRank3Score.setText(rank3.getScore() + " pts");
            binding.layoutRank3.setOnClickListener(v -> openResultScreen(rank3));
        } else {
            binding.layoutRank3.setVisibility(View.INVISIBLE);
            binding.layoutRank3.setOnClickListener(null);
        }

        // Update Adapter with Rank 4+
        list.clear();
        if (fullList.size() > 3) {
            list.addAll(fullList.subList(3, fullList.size()));
        }

        if (binding.rvLeaderboard.getAdapter() != null) {
            binding.rvLeaderboard.getAdapter().notifyDataSetChanged();
        }
    }

    private void openResultScreen(LeaderboardEntry entry) {
        android.content.Intent intent = new android.content.Intent(this, ResultActivity.class);
        intent.putExtra("SCORE", entry.getScore());
        intent.putExtra("TOTAL_QUESTIONS", entry.getTotalQuestions() == 0 ? 10L : entry.getTotalQuestions());
        intent.putExtra("HEARTS", entry.getHearts());
        intent.putExtra("TIME_TAKEN", entry.getTimeTaken() != null ? entry.getTimeTaken() : "--:--");
        intent.putExtra("CATEGORY", entry.getCategory() != null ? entry.getCategory() : "General");

        if (entry.getHistory() != null) {
            com.google.gson.Gson gson = new com.google.gson.Gson();
            String historyJson = gson.toJson(entry.getHistory());
            intent.putExtra("HISTORY_DATA", historyJson);
        }

        startActivity(intent);
    }

    private void setupTabs() {
        binding.tabLayout.removeAllTabs();
        java.util.Set<String> userCategories = new java.util.HashSet<>();

        // Find categories played by the current user
        for (LeaderboardEntry entry : allEntries) {
            String cat = entry.getCategory();
            if (cat == null)
                cat = "General";

            if (entry.getUid() != null && entry.getUid().equals(currentUserId)) {
                userCategories.add(cat);
            }
        }

        // Add tabs
        for (String category : userCategories) {
            binding.tabLayout.addTab(binding.tabLayout.newTab().setText(category));
        }

        // If no categories found for user, maybe show "General" or empty
        if (userCategories.isEmpty()) {
            // Optional: Handle empty state or show all categories?
            // For now, let's leave it empty or add a specific message if needed.
            // But if the user has played nothing, the list will define behavior.
            updateLeaderboardUI(new ArrayList<>()); // Show empty
        } else {
            // Select first tab automatically which triggers filterLeaderboard
            TabLayout.Tab firstTab = binding.tabLayout.getTabAt(0);
            if (firstTab != null) {
                firstTab.select();
                filterLeaderboard(firstTab.getText().toString());
            }
        }
    }

    private void filterLeaderboard(String category) {
        List<LeaderboardEntry> filteredList = new ArrayList<>();
        for (LeaderboardEntry entry : allEntries) {
            String cat = entry.getCategory();
            if (cat == null)
                cat = "General";

            if (cat.equals(category)) {
                filteredList.add(entry);
            }
        }

        // Sort by score descending (it should already be sort of sorted from query, but
        // re-sort to be safe)
        java.util.Collections.sort(filteredList, (e1, e2) -> Long.compare(e2.getScore(), e1.getScore()));

        updateLeaderboardUI(filteredList);
    }
}
