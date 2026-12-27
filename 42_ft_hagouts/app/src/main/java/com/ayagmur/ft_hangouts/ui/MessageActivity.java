package com.ayagmur.ft_hangouts.ui;

import android.Manifest;
import android.app.ActionBar;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;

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
    private ListView messagesList;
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

        ActionBar actionBar = getActionBar();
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

        messagesList = findViewById(R.id.messagesList);
        etMessage = findViewById(R.id.etMessage);
        ImageButton btnSend = findViewById(R.id.btnSend);

        adapter = new MessageAdapter(new ArrayList<>());
        messagesList.setAdapter(adapter);

        btnSend.setOnClickListener(v -> sendSms());
        loadMessages();
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
        registerInternalReceiver(smsReceiver, new IntentFilter(ACTION_SMS_RECEIVED));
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
            messagesList.setSelection(list.size() - 1);
        }
    }

    private void sendSms() {
        if (contact == null) return;
        String body = etMessage.getText().toString().trim();
        if (body.isEmpty()) return;

        if (checkSelfPermission(Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 101);
            return;
        }

        SmsManager.getDefault().sendTextMessage(contact.getPhone(), null, body, null, null);
        messageDao.insert(new Message(contactId, body, true, System.currentTimeMillis()));
        etMessage.setText("");
        loadMessages();
    }
}
