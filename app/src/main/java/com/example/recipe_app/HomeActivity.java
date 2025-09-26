package com.example.recipe_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private TextView txtGreeting;
    private RecyclerView recyclerViewCategories;
    private CategoryAdapter adapter;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "RecipeAppPrefs";
    private static final String KEY_EMAIL = "userEmail";

    private ArrayList<Category> categories;
    private String userEmail;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        txtGreeting = findViewById(R.id.txtGreeting);
        recyclerViewCategories = findViewById(R.id.recyclerViewCategories);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        userEmail = sharedPreferences.getString(KEY_EMAIL, null);
        userName = getIntent().getStringExtra("userName");
        if (userName == null && userEmail != null) {
            userName = dbHelper.getUserName(userEmail);
        }

        txtGreeting.setText(userName != null ? "Hello, " + userName + " 👋" : "Hello, User 👋");

        categories = new ArrayList<>();
        adapter = new CategoryAdapter(this, categories, category -> {
            // Click listener passes correct category ID
            Intent intent = new Intent(HomeActivity.this, RecipeListActivity.class);
            intent.putExtra("categoryId", category.getId());
            intent.putExtra("categoryName", category.getName());
            startActivity(intent);
        });

        recyclerViewCategories.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerViewCategories.setAdapter(adapter);

        loadCategories();

        findViewById(R.id.fabAdd).setOnClickListener(v -> showAddCategoryDialog());
    }

    private void loadCategories() {
        categories.clear();
        if (userEmail == null) return;

        Cursor c = dbHelper.getCategories(userEmail);
        if (c != null) {
            while (c.moveToNext()) {
                int catId = c.getInt(c.getColumnIndexOrThrow("id"));
                String catName = c.getString(c.getColumnIndexOrThrow("name"));
                int iconResId = 0;
                int idx = c.getColumnIndex("iconResId");
                if (idx != -1) iconResId = c.getInt(idx);

                categories.add(new Category(catId, catName, iconResId));
            }
            c.close();
        }

        adapter.notifyDataSetChanged();

        if (categories.isEmpty()) {
            Toast.makeText(this, "No categories yet. Add one using + button.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Category Name");

        final EditText input = new EditText(this);
        builder.setView(input);

        builder.setPositiveButton("Next", (dialog, which) -> {
            String newCat = input.getText().toString().trim();
            if (!newCat.isEmpty()) {
                new IconPickerDialog(this).show(iconResId -> {
                    boolean inserted = dbHelper.insertCategory(newCat, userEmail, iconResId);
                    if (inserted) {
                        Toast.makeText(this, "Category added!", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(this, "Failed to add category", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }
}
