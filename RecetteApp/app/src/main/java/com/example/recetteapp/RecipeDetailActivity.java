package com.example.recetteapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Activer le bouton Haut (←)
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String name = getIntent().getStringExtra("RECIPE_NAME");
        String fullText = getIntent().getStringExtra("RECIPE_FULL_TEXT");

        TextView nameView = findViewById(R.id.detail_name);
        TextView fullTextView = findViewById(R.id.detail_full_text);

        nameView.setText(name);
        fullTextView.setText(fullText);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
