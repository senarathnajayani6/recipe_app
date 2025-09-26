package com.example.recipe_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class RecipeListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private ArrayList<Recipe> recipes;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    private int categoryId;
    private String categoryName;
    private String userEmail;

    private TextView txtEmpty;

    private static final String PREF_NAME = "RecipeAppPrefs";
    private static final String KEY_EMAIL = "userEmail";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Get category details from intent
        categoryId = getIntent().getIntExtra("categoryId", -1);
        categoryName = getIntent().getStringExtra("categoryName");
        setTitle(categoryName);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        userEmail = sharedPreferences.getString(KEY_EMAIL, null);

        recyclerView = findViewById(R.id.recyclerViewRecipes);
        txtEmpty = findViewById(R.id.txtEmpty);

        recipes = new ArrayList<>();
        adapter = new RecipeAdapter(this, recipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadRecipes();

        FloatingActionButton fabAdd = findViewById(R.id.fabAddRecipe);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(RecipeListActivity.this, AddRecipeActivity.class);
            intent.putExtra("categoryId", categoryId);
            intent.putExtra("categoryName", categoryName);
            startActivity(intent);
        });

        // Swipe to delete
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Recipe recipeToDelete = recipes.get(position);

                boolean deleted = dbHelper.deleteRecipe(recipeToDelete.getId(), userEmail);

                if (deleted) {
                    recipes.remove(position);
                    adapter.notifyItemRemoved(position);

                    Snackbar.make(recyclerView, "Recipe deleted", Snackbar.LENGTH_LONG)
                            .setAction("Undo", v -> {
                                dbHelper.insertRecipe(
                                        recipeToDelete.getTitle(),
                                        recipeToDelete.getDescription(),
                                        recipeToDelete.getImage(),
                                        categoryId,
                                        userEmail
                                );
                                loadRecipes();
                            })
                            .show();
                } else {
                    Toast.makeText(RecipeListActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(position);
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);

        adapter.setOnItemClickListener(recipe -> {
            Intent intent = new Intent(RecipeListActivity.this, RecipeDetailActivity.class);
            intent.putExtra("id", recipe.getId());
            intent.putExtra("title", recipe.getTitle());
            intent.putExtra("desc", recipe.getDescription());
            intent.putExtra("image", recipe.getImage());
            intent.putExtra("userEmail", userEmail);
            startActivity(intent);
        });
    }

    private void loadRecipes() {
        recipes.clear();
        if (userEmail == null) return;

        Cursor c = dbHelper.getRecipes(categoryId, userEmail);
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String title = c.getString(c.getColumnIndexOrThrow("title"));
                String desc = c.getString(c.getColumnIndexOrThrow("description"));
                byte[] image = c.getBlob(c.getColumnIndexOrThrow("image"));
                recipes.add(new Recipe(id, title, desc, image));
            }
            c.close();
        }

        if (recipes.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_recipe_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_delete_category) {
            confirmDeleteCategory();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteCategory() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Category")
                .setMessage("Delete this category and all its recipes?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteCategory(categoryId, userEmail);
                    if (deleted) {
                        Toast.makeText(this, "Category deleted", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete category", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            loadRecipes();
        }
    }
}
