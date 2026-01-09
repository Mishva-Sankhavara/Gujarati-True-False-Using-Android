package com.example.gujaratiturefalse.utils;

import com.example.gujaratiturefalse.model.LeaderboardEntry;

import java.util.ArrayList;
import java.util.List;

public class StaticLeaderboardData {
    public static List<LeaderboardEntry> getEntries() {
        List<LeaderboardEntry> entries = new ArrayList<>();
        entries.add(new LeaderboardEntry("Rajesh Kumar", 10, "static_1", 3, "01:20", "Science", 10));
        entries.add(new LeaderboardEntry("Priya Patel", 9, "static_2", 2, "01:45", "History", 10));
        entries.add(new LeaderboardEntry("Amit Shah", 9, "static_3", 3, "01:30", "Sports", 10));
        entries.add(new LeaderboardEntry("Sneha Desai", 8, "static_4", 1, "02:00", "General", 10));
        entries.add(new LeaderboardEntry("Vikram Singh", 8, "static_5", 2, "01:50", "Science", 10));
        entries.add(new LeaderboardEntry("Neha Gupta", 7, "static_6", 3, "01:10", "History", 10));
        entries.add(new LeaderboardEntry("Rohan Mehta", 7, "static_7", 1, "02:15", "Sports", 10));
        entries.add(new LeaderboardEntry("Anjali Joshi", 6, "static_8", 2, "02:30", "General", 10));
        entries.add(new LeaderboardEntry("Sanjay Trivedi", 5, "static_9", 0, "02:45", "Science", 10));
        entries.add(new LeaderboardEntry("Pooja Bhatt", 4, "static_10", 0, "03:00", "History", 10));
        return entries;
    }
}
