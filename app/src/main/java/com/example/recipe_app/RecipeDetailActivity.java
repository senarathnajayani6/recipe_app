package com.example.recipe_app;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailActivity extends AppCompatActivity {

    private TextView txtTitle, txtDesc;
    private ImageView imgRecipe;
    private Button btnEdit, btnDelete;

    private int recipeId;
    private byte[] imageBytes;
    private String userEmail;

    private static final int REQUEST_EDIT = 300;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        txtTitle = findViewById(R.id.txtRecipeTitle);
        txtDesc = findViewById(R.id.txtRecipeDesc);
        imgRecipe = findViewById(R.id.imgRecipe);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        // ✅ Get data from intent
        recipeId = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String desc = getIntent().getStringExtra("desc");
        imageBytes = getIntent().getByteArrayExtra("image");
        userEmail = getIntent().getStringExtra("userEmail"); // ✅ store email

        setRecipeData(title, desc, imageBytes);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(RecipeDetailActivity.this, EditRecipeActivity.class);
            intent.putExtra("id", recipeId);
            intent.putExtra("userEmail", userEmail); // pass email to edit screen
            startActivityForResult(intent, REQUEST_EDIT);
        });

        btnDelete.setOnClickListener(v -> confirmDeleteRecipe());
    }

    private void setRecipeData(String title, String desc, byte[] image) {
        txtTitle.setText(title);
        txtDesc.setText(desc);

        if (image != null && image.length > 0) {
            Bitmap bmp = BitmapFactory.decodeByteArray(image, 0, image.length);
            if (bmp != null) {
                imgRecipe.setImageBitmap(bmp);
            } else {
                imgRecipe.setImageResource(R.drawable.ic_placeholder);
            }
        } else {
            imgRecipe.setImageResource(R.drawable.ic_placeholder);
        }
    }


    private void confirmDeleteRecipe() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Recipe")
                .setMessage("Are you sure you want to delete this recipe?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    DatabaseHelper dbHelper = new DatabaseHelper(RecipeDetailActivity.this);
                    boolean deleted = dbHelper.deleteRecipe(recipeId, userEmail); // ✅ use stored email

                    if (deleted) {
                        Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK); // notify previous activity
                        finish(); // close detail screen
                    } else {
                        Toast.makeText(this, "Failed to delete recipe", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK && data != null) {
            String updatedTitle = data.getStringExtra("title");
            String updatedDesc = data.getStringExtra("desc");
            byte[] updatedImage = data.getByteArrayExtra("image");

            setRecipeData(updatedTitle, updatedDesc, updatedImage);
        }
    }
}
