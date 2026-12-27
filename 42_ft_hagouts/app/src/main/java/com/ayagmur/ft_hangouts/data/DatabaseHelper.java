package com.ayagmur.ft_hangouts.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "ft_hangouts.db";
    public static final int DB_VERSION = 1;

    public static final String TABLE_CONTACTS = "contacts";
    public static final String COL_CONTACT_ID = "id";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_PHONE = "phone";
    public static final String COL_EMAIL = "email";
    public static final String COL_NOTES = "notes";
    public static final String COL_PHOTO_PATH = "photo_path";

    public static final String TABLE_MESSAGES = "messages";
    public static final String COL_MSG_ID = "id";
    public static final String COL_MSG_CONTACT_ID = "contact_id";
    public static final String COL_MSG_BODY = "body";
    public static final String COL_MSG_IS_SENT = "is_sent";
    public static final String COL_MSG_TIMESTAMP = "timestamp";

    private static final String CREATE_TABLE_CONTACTS =
            "CREATE TABLE " + TABLE_CONTACTS + " (" +
                    COL_CONTACT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_FIRST_NAME + " TEXT NOT NULL, " +
                    COL_LAST_NAME + " TEXT NOT NULL, " +
                    COL_PHONE + " TEXT NOT NULL, " +
                    COL_EMAIL + " TEXT, " +
                    COL_NOTES + " TEXT, " +
                    COL_PHOTO_PATH + " TEXT" +
                    ");";

    private static final String CREATE_TABLE_MESSAGES =
            "CREATE TABLE " + TABLE_MESSAGES + " (" +
                    COL_MSG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MSG_CONTACT_ID + " INTEGER NOT NULL, " +
                    COL_MSG_BODY + " TEXT NOT NULL, " +
                    COL_MSG_IS_SENT + " INTEGER NOT NULL, " +
                    COL_MSG_TIMESTAMP + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_MSG_CONTACT_ID + ") REFERENCES " +
                    TABLE_CONTACTS + "(" + COL_CONTACT_ID + ") ON DELETE CASCADE" +
                    ");";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null)
            instance = new DatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CONTACTS);
        db.execSQL(CREATE_TABLE_MESSAGES);
        db.execSQL("CREATE INDEX idx_messages_contact_id ON " + TABLE_MESSAGES + "(" + COL_MSG_CONTACT_ID + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        onCreate(db);
    }
}
