package com.example.recipe_app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "RecipeApp.db";
    private static final int DATABASE_VERSION = 2;

    // Users table
    private static final String TABLE_USERS = "Users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_NAME = "name";

    // Categories table
    private static final String TABLE_CATEGORIES = "Categories";
    private static final String COL_CAT_ID = "id";
    private static final String COL_CAT_NAME = "name";
    private static final String COL_CAT_USER_EMAIL = "user_email";
    private static final String COL_CAT_ICON = "iconResId";

    // Recipes table
    private static final String TABLE_RECIPES = "Recipes";
    private static final String COL_RECIPE_ID = "id";
    private static final String COL_RECIPE_TITLE = "title";
    private static final String COL_RECIPE_DESC = "description";
    private static final String COL_RECIPE_IMAGE = "image"; // stored as BLOB
    private static final String COL_RECIPE_CAT_ID = "categoryId";
    private static final String COL_RECIPE_USER_EMAIL = "userEmail";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_EMAIL + " TEXT, " +
                COL_USER_PASSWORD + " TEXT, " +
                COL_USER_NAME + " TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CATEGORIES + " (" +
                COL_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CAT_NAME + " TEXT, " +
                COL_CAT_USER_EMAIL + " TEXT, " +
                COL_CAT_ICON + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_RECIPES + " (" +
                COL_RECIPE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_RECIPE_TITLE + " TEXT, " +
                COL_RECIPE_DESC + " TEXT, " +
                COL_RECIPE_IMAGE + " BLOB, " +
                COL_RECIPE_CAT_ID + " INTEGER, " +
                COL_RECIPE_USER_EMAIL + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);
        onCreate(db);
    }

    // ---------- Users ----------
    public boolean insertUser(String email, String password, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, password);
        cv.put(COL_USER_NAME, name);
        long res = db.insert(TABLE_USERS, null, cv);
        return res != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_USERS + " WHERE " +
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?", new String[]{email, password});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_USER_NAME + " FROM " + TABLE_USERS + " WHERE " +
                COL_USER_EMAIL + "=?", new String[]{email});
        String name = null;
        if (c.moveToFirst()) {
            name = c.getString(0);
        }
        c.close();
        return name;
    }

    // ---------- Categories ----------
    public boolean insertCategory(String name, String userEmail, int iconResId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CAT_NAME, name);
        cv.put(COL_CAT_USER_EMAIL, userEmail);
        cv.put(COL_CAT_ICON, iconResId);
        long res = db.insert(TABLE_CATEGORIES, null, cv);
        return res != -1;
    }

    public Cursor getCategories(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES + " WHERE " +
                COL_CAT_USER_EMAIL + "=?", new String[]{userEmail});
    }

    // ---------- Recipes ----------
    public boolean insertRecipe(String title, String description, byte[] image, int categoryId, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_RECIPE_TITLE, title);
        cv.put(COL_RECIPE_DESC, description);
        cv.put(COL_RECIPE_IMAGE, image);
        cv.put(COL_RECIPE_CAT_ID, categoryId);
        cv.put(COL_RECIPE_USER_EMAIL, userEmail);
        long res = db.insert(TABLE_RECIPES, null, cv);
        return res != -1;
    }

    public Cursor getRecipes(int categoryId, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_RECIPES +
                        " WHERE " + COL_RECIPE_CAT_ID + "=? AND " + COL_RECIPE_USER_EMAIL + "=?",
                new String[]{String.valueOf(categoryId), userEmail});
    }

    public Cursor getRecipeById(int id, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_RECIPES +
                        " WHERE " + COL_RECIPE_ID + "=? AND " + COL_RECIPE_USER_EMAIL + "=?",
                new String[]{String.valueOf(id), userEmail});
    }

    public boolean updateRecipe(int id, String title, String desc, byte[] image, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_RECIPE_TITLE, title);
        values.put(COL_RECIPE_DESC, desc);
        values.put(COL_RECIPE_IMAGE, image);
        int rows = db.update(TABLE_RECIPES, values,
                COL_RECIPE_ID + "=? AND " + COL_RECIPE_USER_EMAIL + "=?",
                new String[]{String.valueOf(id), userEmail});
        return rows > 0;
    }

    // ---------- Delete Category ----------
    public boolean deleteCategory(int categoryId, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_RECIPES,
                    COL_RECIPE_CAT_ID + "=? AND " + COL_RECIPE_USER_EMAIL + "=?",
                    new String[]{String.valueOf(categoryId), userEmail});

            int rows = db.delete(TABLE_CATEGORIES,
                    COL_CAT_ID + "=? AND " + COL_CAT_USER_EMAIL + "=?",
                    new String[]{String.valueOf(categoryId), userEmail});

            db.setTransactionSuccessful();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // ---------- Delete Single Recipe ----------
    public boolean deleteRecipe(int recipeId, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_RECIPES,
                COL_RECIPE_ID + "=? AND " + COL_RECIPE_USER_EMAIL + "=?",
                new String[]{String.valueOf(recipeId), userEmail});
        return rows > 0;
    }
}
