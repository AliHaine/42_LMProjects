package com.ayagmur.ft_hangouts;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;

import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.ui.BaseActivity;
import com.ayagmur.ft_hangouts.ui.ContactActivity;
import com.ayagmur.ft_hangouts.ui.ContactAdapter;
import com.ayagmur.ft_hangouts.ui.MessageActivity;

public class MainActivity extends BaseActivity {

    private ContactAdapter contactAdapter;
    private ContactDao contactDao;
    private static final String SMS_PERMISSION_REQUESTED = "receive_sms_permission_requested";
    private static final int REQUEST_RECEIVE_SMS = 100;

    private final BroadcastReceiver smsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            refreshContacts();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.contactDao = new ContactDao(this);
        ListView contactsList = findViewById(R.id.contactsList);
        this.contactAdapter = new ContactAdapter(this.contactDao.getAll());
        contactsList.setAdapter(this.contactAdapter);
        requestReceiveSmsIfNeeded();
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerInternalReceiver(smsReceiver, new IntentFilter(MessageActivity.ACTION_SMS_RECEIVED));
        refreshContacts();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(smsReceiver);
        super.onStop();
    }

    private void requestReceiveSmsIfNeeded() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED
                && !preferences.getBoolean(SMS_PERMISSION_REQUESTED, false)) {
            preferences.edit().putBoolean(SMS_PERMISSION_REQUESTED, true).apply();
            requestPermissions(new String[]{Manifest.permission.RECEIVE_SMS}, REQUEST_RECEIVE_SMS);
        }
    }

    private void refreshContacts() {
        if (this.contactAdapter != null && contactDao != null) {
            this.contactAdapter.updateContacts(contactDao.getAll());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, R.string.color_blue);
        menu.add(0, 2, 0, R.string.color_pink);
        menu.add(0, 3, 0, R.string.color_green);
        menu.add(0, 4, 0, R.string.action_add);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                saveHeaderColor(Color.parseColor("#3F51B5"));
                return true;
            case 2:
                saveHeaderColor(Color.parseColor("#E91E63"));
                return true;
            case 3:
                saveHeaderColor(Color.parseColor("#2E7D32"));
                return true;
            case 4:
                Intent intent = new Intent(this, ContactActivity.class);
                startActivity(intent);
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}