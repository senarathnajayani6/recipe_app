package com.example.recipe_app;

import android.content.Intent;
import android.content.SharedPreferences;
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

public class AddRecipeActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE = 100;

    private EditText edtTitle, edtDesc;
    private ImageView imgPreview;
    private Button btnChoose, btnSave;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private String userEmail;

    private int categoryId;
    private String categoryName;

    private byte[] imageBytes;

    private static final String PREF_NAME = "RecipeAppPrefs";
    private static final String KEY_EMAIL = "userEmail";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        edtTitle = findViewById(R.id.edtRecipeTitle);
        edtDesc = findViewById(R.id.edtRecipeDesc);
        imgPreview = findViewById(R.id.imgPreview);
        btnChoose = findViewById(R.id.btnChooseImage);
        btnSave = findViewById(R.id.btnSaveRecipe);

        // Make description scrollable
        edtDesc.setVerticalScrollBarEnabled(true);
        edtDesc.setOverScrollMode(EditText.OVER_SCROLL_ALWAYS);
        edtDesc.setScroller(new android.widget.Scroller(this));
        edtDesc.setMaxLines(50);
        edtDesc.setMovementMethod(new android.text.method.ScrollingMovementMethod());

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        userEmail = sharedPreferences.getString(KEY_EMAIL, null);

        categoryId = getIntent().getIntExtra("categoryId", -1);
        categoryName = getIntent().getStringExtra("categoryName");

        btnChoose.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pickIntent, REQUEST_IMAGE);
        });

        btnSave.setOnClickListener(v -> saveRecipe());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE && resultCode == RESULT_OK && data != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), data.getData());
                imgPreview.setImageBitmap(bitmap);

                // Compress image to avoid memory issues
                imageBytes = getBytesFromBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private byte[] getBytesFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, stream); // compress to reduce size
        return stream.toByteArray();
    }

    private void saveRecipe() {
        String title = edtTitle.getText().toString().trim();
        String desc = edtDesc.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean inserted = dbHelper.insertRecipe(title, desc, imageBytes, categoryId, userEmail);
        if (inserted) {
            Toast.makeText(this, "Recipe added successfully!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to add recipe", Toast.LENGTH_SHORT).show();
        }
    }
}
