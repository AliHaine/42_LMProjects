package com.ayagmur.ft_hangouts.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;

import com.ayagmur.ft_hangouts.model.Contact;
import com.ayagmur.ft_hangouts.model.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageDao {
    private final DatabaseHelper databaseHelper;

    public MessageDao(Context context) {
        this.databaseHelper = DatabaseHelper.getInstance(context);
    }

    public long insert(Message message) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();

        long id;
        id = writableDb.insert(DatabaseHelper.TABLE_MESSAGES, null, createContentValues(message));
        if (id < 0) {
            android.util.Log.e("MessageDao", "Failed to insert message");
            return -1L;
        }

        message.setId(id);
        return id;
    }

    @NonNull
    private static ContentValues createContentValues(Message message) {
        ContentValues contentValues = new ContentValues();
        contentValues.put(DatabaseHelper.COL_MSG_CONTACT_ID, message.getContactId());
        contentValues.put(DatabaseHelper.COL_MSG_BODY, message.getBody());
        contentValues.put(DatabaseHelper.COL_MSG_IS_SENT, message.isSent() ? 1 : 0);
        contentValues.put(DatabaseHelper.COL_MSG_TIMESTAMP, message.getTimestamp());
        return contentValues;
    }

    public List<Message> getAllFromContact(Contact contactTarget) {
        if (contactTarget == null) return Collections.emptyList();

        final String GET_ALL = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES
                + " WHERE " + DatabaseHelper.COL_MSG_CONTACT_ID + " = ?"
                + " ORDER BY "
                + DatabaseHelper.COL_MSG_TIMESTAMP + " ASC";
        final SQLiteDatabase readableDb = this.databaseHelper.getReadableDatabase();
        final List<Message> messages = new ArrayList<>();
        try (Cursor cursor = readableDb.rawQuery(GET_ALL, new String[]{String.valueOf(contactTarget.getId())})) {
            if (cursor.moveToFirst()) {
                do {
                    messages.add(fromCursor(cursor));
                } while (cursor.moveToNext());
            }
        }

        return messages;
    }

    public int deleteByMessage(long messageId) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();
        return writableDb.delete(DatabaseHelper.TABLE_MESSAGES, DatabaseHelper.COL_MSG_ID + " = ?", new String[]{String.valueOf(messageId)});
    }

    public int deleteByContact(long contactId) {
        final SQLiteDatabase writableDb = this.databaseHelper.getWritableDatabase();
        return writableDb.delete(DatabaseHelper.TABLE_MESSAGES, DatabaseHelper.COL_MSG_CONTACT_ID + " = ?", new String[]{String.valueOf(contactId)});
    }

    public Message getLastMessageFromContact(long contactId) {
        final String GET_LAST = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES
                + " WHERE " + DatabaseHelper.COL_MSG_CONTACT_ID + " = ?"
                + " ORDER BY "
                + DatabaseHelper.COL_MSG_TIMESTAMP + " DESC, "
                + DatabaseHelper.COL_MSG_ID + " DESC LIMIT 1";

        final SQLiteDatabase readableDb = this.databaseHelper.getReadableDatabase();
        try (Cursor cursor = readableDb.rawQuery(GET_LAST, new String[]{String.valueOf(contactId)})) {
            if (cursor.moveToFirst())
                return fromCursor(cursor);
        }
        return null;
    }

    private static Message fromCursor(Cursor cursor) {
        int idIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MSG_ID);
        int contactIdIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MSG_CONTACT_ID);
        int bodyIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MSG_BODY);
        int isSentIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MSG_IS_SENT);
        int timestampIdx = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MSG_TIMESTAMP);

        return new Message(
                cursor.getLong(idIdx),
                cursor.getLong(contactIdIdx),
                cursor.getString(bodyIdx),
                cursor.getInt(isSentIdx) != 0,
                cursor.getLong(timestampIdx)
        );
    }
}
