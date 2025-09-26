package com.example.recipe_app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;

public class EditRecipeActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE = 200;

    private EditText edtTitle, edtDesc;
    private ImageView imgPreview;
    private Button btnChoose, btnUpdate;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String userEmail;

    private int recipeId;
    private byte[] imageBytes;

    private static final String PREF_NAME = "RecipeAppPrefs";
    private static final String KEY_EMAIL = "userEmail";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_recipe);

        edtTitle = findViewById(R.id.edtRecipeTitle);
        edtDesc = findViewById(R.id.edtRecipeDesc);
        imgPreview = findViewById(R.id.imgPreview);
        btnChoose = findViewById(R.id.btnChooseImage);
        btnUpdate = findViewById(R.id.btnUpdateRecipe);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        userEmail = sharedPreferences.getString(KEY_EMAIL, null);

        recipeId = getIntent().getIntExtra("id", -1);

        loadRecipeData();

        btnChoose.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pickIntent, REQUEST_IMAGE);
        });

        btnUpdate.setOnClickListener(v -> updateRecipe());
    }

    private void loadRecipeData() {
        Cursor c = dbHelper.getRecipeById(recipeId, userEmail);
        if (c != null && c.moveToFirst()) {
            String title = c.getString(c.getColumnIndexOrThrow("title"));
            String desc = c.getString(c.getColumnIndexOrThrow("description"));
            imageBytes = c.getBlob(c.getColumnIndexOrThrow("image"));

            edtTitle.setText(title);
            edtDesc.setText(desc);

            if (imageBytes != null && imageBytes.length > 0) {
                Bitmap bmp = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                imgPreview.setImageBitmap(bmp);
            }
            c.close();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE && resultCode == RESULT_OK && data != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), data.getData());
                imgPreview.setImageBitmap(bitmap);

                imageBytes = compressBitmap(bitmap); // compress image safely
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private byte[] compressBitmap(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, stream);
        return stream.toByteArray();
    }

    private void updateRecipe() {
        String title = edtTitle.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean updated = dbHelper.updateRecipe(recipeId, title, desc, imageBytes, userEmail);
        if (updated) {
            Toast.makeText(this, "Recipe updated successfully!", Toast.LENGTH_SHORT).show();

            // Send updated data back to RecipeDetailActivity
            Intent intent = new Intent();
            intent.putExtra("id", recipeId);
            intent.putExtra("title", title);
            intent.putExtra("desc", desc);
            intent.putExtra("image", imageBytes);
            setResult(RESULT_OK, intent);

            finish();
        } else {
            Toast.makeText(this, "Failed to update recipe", Toast.LENGTH_SHORT).show();
        }
    }
}
