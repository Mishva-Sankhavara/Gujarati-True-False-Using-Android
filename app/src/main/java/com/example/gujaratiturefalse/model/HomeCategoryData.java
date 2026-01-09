package com.example.gujaratiturefalse.model;

import java.util.List;

public class HomeCategoryData {
    private List<CategoryItem> categories;

    public List<CategoryItem> getCategories() {
        return categories;
    }

    public static class CategoryItem {
        private int id;
        private String categoryKey;
        private String name;
        private List<Question> questions;

        public String getName() {
            return name;
        }

        public List<Question> getQuestions() {
            return questions;
        }
    }
}
