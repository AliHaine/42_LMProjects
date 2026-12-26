package com.ayagmur.ft_hangouts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.ayagmur.ft_hangouts.model.Contact;

public class ContactDao {
    private final DatabaseHelper databaseHelper;

    public ContactDao(Context context) {
        this.databaseHelper = DatabaseHelper.getInstance(context);
    }

    public long insert(Contact contact) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();

        long id;
        id = writableDb.insert(DatabaseHelper.TABLE_CONTACTS, null, createContentValues(contact));
        if (id < 0) {
            android.util.Log.e("ContactDao", "Failed to insert contact");
            return id;
        }

        contact.setId(id);
        return id;
    }

    @NonNull
    private static ContentValues createContentValues(Contact contact) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseHelper.COL_FIRST_NAME, contact.getFirstName());
        contentValues.put(DatabaseHelper.COL_LAST_NAME, contact.getLastName());
        contentValues.put(DatabaseHelper.COL_PHONE, contact.getPhone());
        contentValues.put(DatabaseHelper.COL_EMAIL, contact.getEmail());
        contentValues.put(DatabaseHelper.COL_NOTES, contact.getNotes());
        contentValues.put(DatabaseHelper.COL_PHOTO_PATH, contact.getPhotoPath());
        return contentValues;
    }
}
