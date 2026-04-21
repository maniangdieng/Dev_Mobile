package com.example.recetteapp.model;


public class Recipe {
    private String mName;
    private String mDescription;
    private String mFullText;

    public Recipe(String name, String description, String fullText) {
        this.mName = name;
        this.mDescription = description;
        this.mFullText = fullText;
    }

    public String getName() { return mName; }
    public String getDescription() { return mDescription; }
    public String getFullText() { return mFullText; }
}
