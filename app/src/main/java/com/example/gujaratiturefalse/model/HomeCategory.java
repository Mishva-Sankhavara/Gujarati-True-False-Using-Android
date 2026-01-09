package com.example.gujaratiturefalse.model;

public class HomeCategory {

    private final String name;
    private final int iconResId;

    public HomeCategory(String name, int iconResId) {
        this.name = name;
        this.iconResId = iconResId;
    }

    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }
}
