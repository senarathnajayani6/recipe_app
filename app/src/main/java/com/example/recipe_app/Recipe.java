package com.example.recipe_app;

public class Recipe {
    private int id;
    private String title;
    private String description;
    private byte[] image;

    public Recipe(int id, String title, String description, byte[] image) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.image = image;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public byte[] getImage() { return image; }
}
