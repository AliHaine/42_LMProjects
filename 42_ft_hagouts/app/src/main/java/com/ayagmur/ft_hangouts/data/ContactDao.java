package com.ayagmur.ft_hangouts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.ayagmur.ft_hangouts.model.Contact;

import java.util.ArrayList;
import java.util.List;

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
            return -1L;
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

    public List<Contact> getAll() {
        final String GET_ALL = "SELECT * FROM " + DatabaseHelper.TABLE_CONTACTS
                + " ORDER BY "
                + DatabaseHelper.COL_LAST_NAME + " ASC, "
                + DatabaseHelper.COL_CONTACT_ID + " ASC";

        final SQLiteDatabase readableDb = this.databaseHelper.getReadableDatabase();
        final List<Contact> contacts = new ArrayList<>();
        try (Cursor cursor = readableDb.rawQuery(GET_ALL,null)) {
            if (cursor.moveToFirst()) {
                do {
                    contacts.add(fromCursor(cursor));
                } while (cursor.moveToNext());
            }
        }
        return contacts;
    }

    public Contact getById(long id) {
        final SQLiteDatabase readableDb = this.databaseHelper.getReadableDatabase();

        try (Cursor cursor = readableDb.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_CONTACTS +
                        " WHERE " + DatabaseHelper.COL_CONTACT_ID + " = ?",
                new String[]{String.valueOf(id)}
        )) {
            if (cursor.moveToFirst())
                return fromCursor(cursor);
        }
        return null;
    }

    public Contact findByPhone(String phone) {
        final SQLiteDatabase readableDb = this.databaseHelper.getReadableDatabase();

        if (phone == null || phone.isEmpty()) return null;

        try (Cursor cursor = readableDb.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_CONTACTS +
                        " WHERE " + DatabaseHelper.COL_PHONE + " = ?",
                new String[]{phone}
        )) {
            if (cursor.moveToFirst())
                return fromCursor(cursor);
        }

        String formattedPhone = phone.replace(" ", "");
        if (formattedPhone.isEmpty()) return null;

        for (Contact contact : getAll()) {
            String formattedContactPhone = contact.getPhone().replace(" ", "");
            if (formattedPhone.equals(formattedContactPhone)) {
                return contact;
            }
        }
        return null;
    }

    public int delete(long id) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();
        return writableDb.delete(DatabaseHelper.TABLE_CONTACTS, DatabaseHelper.COL_CONTACT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int update(Contact contact) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();
        return writableDb.update(
                DatabaseHelper.TABLE_CONTACTS,
                createContentValues(contact),
                DatabaseHelper.COL_CONTACT_ID + " = ?",
                new String[]{String.valueOf(contact.getId())}
        );
    }

    private static Contact fromCursor(Cursor cursor) {
        int idIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONTACT_ID);
        int firstNameIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FIRST_NAME);
        int lastNameIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LAST_NAME);
        int phoneIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE);
        int emailIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL);
        int notesIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTES);
        int photoPathIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHOTO_PATH);

        return new Contact(
                cursor.getLong(idIdx),
                cursor.getString(firstNameIdx),
                cursor.getString(lastNameIdx),
                cursor.getString(phoneIdx),
                cursor.getString(emailIdx),
                cursor.getString(notesIdx),
                cursor.getString(photoPathIdx)
        );
    }
}
