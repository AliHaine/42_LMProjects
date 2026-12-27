package com.ayagmur.ft_hangouts.ui;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.ActionBar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayagmur.ft_hangouts.R;
import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.data.MessageDao;
import com.ayagmur.ft_hangouts.model.Contact;
import com.ayagmur.ft_hangouts.model.Message;

import java.util.ArrayList;
import java.util.List;

public class MessageActivity extends BaseActivity {

    public static final String ACTION_SMS_RECEIVED = "ayagmur.sms.receiver";

    private long contactId;
    private Contact contact;
    private ContactDao contactDao;
    private MessageDao messageDao;
    private MessageAdapter adapter;
    private RecyclerView rvMessages;
    private EditText etMessage;

    private final BroadcastReceiver smsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            loadMessages();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversation);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        contactId = getIntent().getLongExtra(ContactActivity.EXTRA_CONTACT_ID, -1);
        contactDao = new ContactDao(this);
        messageDao = new MessageDao(this);
        contact = contactDao.getById(contactId);

        if (contact != null) {
            setTitle(contact.getDisplayName());
        }

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        ImageButton btnSend = findViewById(R.id.btnSend);

        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        rvMessages.setLayoutManager(lm);

        adapter = new MessageAdapter(new ArrayList<>());
        rvMessages.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendSms());
        loadMessages();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
        ContextCompat.registerReceiver(
                this,
                smsReceiver,
                new IntentFilter(ACTION_SMS_RECEIVED),
                ContextCompat.RECEIVER_NOT_EXPORTED
        );
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(smsReceiver);
    }

    private void loadMessages() {
        if (contact == null) return;
        List<Message> list = messageDao.getAllFromContact(contact);
        adapter.setMessages(list);
        if (!list.isEmpty()) {
            rvMessages.scrollToPosition(list.size() - 1);
        }
    }

    private void sendSms() {
        if (contact == null) return;
        String body = etMessage.getText().toString().trim();
        if (body.isEmpty()) return;

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, 101);
            return;
        }

        SmsManager.getDefault().sendTextMessage(contact.getPhone(), null, body, null, null);
        messageDao.insert(new Message(contactId, body, true, System.currentTimeMillis()));
        etMessage.setText("");
        loadMessages();
    }
}
