package com.example.recetteapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.recetteapp.R;
import com.example.recetteapp.RecipeDetailActivity;
import com.example.recetteapp.model.Recipe;
import java.util.LinkedList;

public class RecipeListAdapter extends
        RecyclerView.Adapter<RecipeListAdapter.RecipeViewHolder> {

    private final LinkedList<Recipe> mRecipeList;
    private final Context mContext;

    public RecipeListAdapter(Context context, LinkedList<Recipe> recipeList) {
        this.mContext = context;
        this.mRecipeList = recipeList;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recipe_item, parent, false);
        return new RecipeViewHolder(view, this);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe current = mRecipeList.get(position);
        holder.nameView.setText(current.getName());
        holder.descView.setText(current.getDescription());
    }

    @Override
    public int getItemCount() {
        return mRecipeList.size();
    }

    public class RecipeViewHolder extends RecyclerView.ViewHolder
            implements View.OnClickListener {

        public final TextView nameView;
        public final TextView descView;
        final RecipeListAdapter mAdapter;

        public RecipeViewHolder(View itemView, RecipeListAdapter adapter) {
            super(itemView);
            nameView = itemView.findViewById(R.id.recipe_name);
            descView = itemView.findViewById(R.id.recipe_description);
            this.mAdapter = adapter;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            int position = getLayoutPosition();
            Recipe recipe = mRecipeList.get(position);
            Intent intent = new Intent(mContext, RecipeDetailActivity.class);
            intent.putExtra("RECIPE_NAME", recipe.getName());
            intent.putExtra("RECIPE_FULL_TEXT", recipe.getFullText());
            mContext.startActivity(intent);
        }
    }
}
