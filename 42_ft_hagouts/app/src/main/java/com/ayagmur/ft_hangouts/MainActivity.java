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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.ui.BaseActivity;
import com.ayagmur.ft_hangouts.ui.ContactActivity;
import com.ayagmur.ft_hangouts.ui.ContactAdapter;
import com.ayagmur.ft_hangouts.ui.MessageActivity;

public class MainActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ContactAdapter contactAdapter;
    private ContactDao contactDao;
    private static final String SMS_PERMISSION_REQUESTED = "receive_sms_permission_requested";

    private final BroadcastReceiver smsReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            refreshContacts();
        }
    };

    private final ActivityResultLauncher<String> requestReceiveSms = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.contactDao = new ContactDao(this);
        this.recyclerView = findViewById(R.id.recyclerContacts);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));

        this.contactAdapter = new ContactAdapter(this.contactDao.getAll());
        this.recyclerView.setAdapter(this.contactAdapter);
        requestReceiveSmsIfNeeded();
    }

    @Override
    protected void onStart() {
        super.onStart();
        ContextCompat.registerReceiver(this, smsReceiver,
                new IntentFilter(MessageActivity.ACTION_SMS_RECEIVED),
                ContextCompat.RECEIVER_NOT_EXPORTED);
        refreshContacts();
    }

    @Override
    protected void onStop() {
        unregisterReceiver(smsReceiver);
        super.onStop();
    }

    private void requestReceiveSmsIfNeeded() {
        SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED
                && !preferences.getBoolean(SMS_PERMISSION_REQUESTED, false)) {
            preferences.edit().putBoolean(SMS_PERMISSION_REQUESTED, true).apply();
            requestReceiveSms.launch(Manifest.permission.RECEIVE_SMS);
        }
    }

    private void refreshContacts() {
        if (this.contactAdapter != null && contactDao != null) {
            this.contactAdapter.updateContacts(contactDao.getAll());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Bleu");
        menu.add(0, 2, 0, "Rose");
        menu.add(0, 3, 0, "Vert");
        menu.add(0, 4, 0, "Ajouter");
        return super.onCreateOptionsMenu(menu);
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