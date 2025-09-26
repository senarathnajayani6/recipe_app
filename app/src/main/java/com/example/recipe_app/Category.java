package com.example.recipe_app;

public class Category {
    private int id;
    private String name;
    private int iconResId;

    public Category(int id, String name, int iconResId) {
        this.id = id;
        this.name = name;
        this.iconResId = iconResId;
    }

    // Optional constructor when no ID yet
    public Category(String name, int iconResId) {
        this.name = name;
        this.iconResId = iconResId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getIconResId() {
        return iconResId;
    }
}
