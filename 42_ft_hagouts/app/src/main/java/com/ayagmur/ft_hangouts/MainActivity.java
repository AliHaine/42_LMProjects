package com.ayagmur.ft_hangouts;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.model.Contact;
import com.ayagmur.ft_hangouts.ui.BaseActivity;
import com.ayagmur.ft_hangouts.ui.ContactAdapter;

public class MainActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ContactAdapter contactAdapter;
    private ContactDao contactDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.contactDao = new ContactDao(this);
        this.recyclerView = findViewById(R.id.recyclerContacts);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));

        this.contactAdapter = new ContactAdapter(this.contactDao.getAll());
        this.recyclerView.setAdapter(this.contactAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshContacts();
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
                long id = contactDao.insert(new Contact(0, "A", "b", "C", "D", "E", "F"));
                refreshContacts();
                Toast.makeText(this, id != -1 ? "Ajouté (#" + id + ")" : "Échec insertion", Toast.LENGTH_SHORT).show();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
}