package com.example.feedbackapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "FeedbackDB";
    private static final int DATABASE_VERSION = 1;

    // Table Name
    private static final String TABLE_FEEDBACK = "feedback";

    // Column Names
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_FEEDBACK = "feedback_text";
    private static final String COLUMN_EMAIL_RESPONSE = "wants_email_response";
    private static final String COLUMN_TIMESTAMP = "timestamp";

    // Create Table SQL
    private static final String CREATE_TABLE_FEEDBACK =
            "CREATE TABLE " + TABLE_FEEDBACK + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_EMAIL + " TEXT NOT NULL, " +
                    COLUMN_CATEGORY + " TEXT NOT NULL, " +
                    COLUMN_FEEDBACK + " TEXT NOT NULL, " +
                    COLUMN_EMAIL_RESPONSE + " INTEGER DEFAULT 0, " +
                    COLUMN_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_FEEDBACK);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FEEDBACK);
        onCreate(db);
    }

    /**
     * Insert feedback into database
     */
    public boolean insertFeedback(String name, String email, String category, 
                                   String feedback, boolean wantsEmailResponse) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_FEEDBACK, feedback);
        values.put(COLUMN_EMAIL_RESPONSE, wantsEmailResponse ? 1 : 0);

        long result = db.insert(TABLE_FEEDBACK, null, values);
        db.close();
        
        return result != -1;
    }

    /**
     * Get total record count in database
     */
    public int getRecordCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_FEEDBACK, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        
        cursor.close();
        db.close();
        
        return count;
    }

    /**
     * Get all feedback records
     */
    public Cursor getAllFeedback() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_FEEDBACK + " ORDER BY " + COLUMN_TIMESTAMP + " DESC", null);
    }
}
