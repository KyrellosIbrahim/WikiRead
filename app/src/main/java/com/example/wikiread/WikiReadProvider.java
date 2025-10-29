package com.example.wikiread;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

public class WikiReadProvider extends ContentProvider {
    public final static String DB_NAME = "WikiRead.db";
    public final static String TABLE_NAME = "wikis";
    public final static String COL_NAME = "name";
    public final static String COL_URL = "url";
    public final static String COL_DATE_ADDED = "date_added";
    public final static String COL_HAS_READ = "has_read";
    public final static String CONTENT_URI = "content://com.example.wikiread.provider";
    public final static String SQL_CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
            "_id INTEGER PRIMARY KEY," +
            COL_NAME + " TEXT," +
            COL_URL + " TEXT," +
            COL_DATE_ADDED + " TEXT," +
            COL_HAS_READ + " INTEGER);";
    WikiReadDBHelper mHelper;
    protected final class WikiReadDBHelper extends SQLiteOpenHelper {
        public WikiReadDBHelper(Context context) {
            super(context, DB_NAME, null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase sqLiteDatabase) {
            sqLiteDatabase.execSQL(SQL_CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
            // if you want to add a column or something
        }
    }



    public WikiReadProvider() {
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        // Implement this to handle requests to delete one or more rows.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public String getType(Uri uri) {
        // TODO: Implement this to handle requests for the MIME type of the data
        // at the given URI.
        throw new UnsupportedOperationException("Not yet implemented");
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        String name = values.getAsString(COL_NAME);
        SQLiteDatabase db = mHelper.getWritableDatabase();

        // Check for duplicates (including already-read items)
        Cursor cursor = db.query(TABLE_NAME,
                new String[]{COL_NAME},
                COL_NAME + "=?",
                new String[]{name},
                null, null, null);

        if (cursor != null && cursor.getCount() > 0) {
            cursor.close();
            return null; // Return null to indicate duplicate
        }
        if (cursor != null) {
            cursor.close();
        }

        long id = db.insert(TABLE_NAME, null, values);
        return Uri.parse(CONTENT_URI + "/" + id);
    }

    @Override
    public boolean onCreate() {
        mHelper = new WikiReadDBHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        return mHelper.getReadableDatabase().query(TABLE_NAME, projection, selection, selectionArgs, null, null, sortOrder);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        return mHelper.getWritableDatabase().update(TABLE_NAME, values, selection, selectionArgs);
    }
}