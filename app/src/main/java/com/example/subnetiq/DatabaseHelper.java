package com.example.subnetiq;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "SubnetIQ.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PROGRESS = "learner_progress";
    private static final String COL_ID = "id";
    private static final String COL_STREAK = "correct_streak";
    private static final String COL_ATTEMPTS = "total_attempts";
    private static final String COL_CORRECT = "total_correct";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PROGRESS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_STREAK + " INTEGER DEFAULT 0, " +
                COL_ATTEMPTS + " INTEGER DEFAULT 0, " +
                COL_CORRECT + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);

        // Initialize single record for local user session
        ContentValues values = new ContentValues();
        values.put(COL_STREAK, 0);
        values.put(COL_ATTEMPTS, 0);
        values.put(COL_CORRECT, 0);
        db.insert(TABLE_PROGRESS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        onCreate(db);
    }

    public void updateProgress(boolean isCorrect) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PROGRESS + " WHERE " + COL_ID + " = 1", null);

        if (cursor.moveToFirst()) {
            int streak = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STREAK));
            int attempts = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ATTEMPTS));
            int correct = cursor.getInt(cursor.getColumnIndexOrThrow(COL_CORRECT));

            ContentValues values = new ContentValues();
            values.put(COL_ATTEMPTS, attempts + 1);

            if (isCorrect) {
                values.put(COL_STREAK, streak + 1);
                values.put(COL_CORRECT, correct + 1);
            } else {
                values.put(COL_STREAK, 0); // Reset streak on error
            }

            db.update(TABLE_PROGRESS, values, COL_ID + "=?", new String[]{"1"});
        }
        cursor.close();
        db.close();
    }

    public int getCorrectStreak() {
        int streak = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_STREAK + " FROM " + TABLE_PROGRESS + " WHERE " + COL_ID + " = 1", null);
        if (cursor.moveToFirst()) {
            streak = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STREAK));
        }
        cursor.close();
        return streak;
    }
}