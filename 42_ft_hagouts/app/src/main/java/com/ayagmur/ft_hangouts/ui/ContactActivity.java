package com.ayagmur.ft_hangouts.ui;

import android.app.ActionBar;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.ayagmur.ft_hangouts.R;
import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.model.Contact;

public class ContactActivity extends BaseActivity {

    public static final String EXTRA_CONTACT_ID = "contact_id";

    private EditText etFirstName;
    private EditText etLastName;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etNotes;

    private ContactDao contactDao;
    private long contactId = -1;
    private String photoPath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        contactDao = new ContactDao(this);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etNotes = findViewById(R.id.etNotes);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        contactId = getIntent().getLongExtra(EXTRA_CONTACT_ID, -1);
        if (contactId != -1) {
            btnSubmit.setText(R.string.action_edit);
            Contact existing = contactDao.getById(contactId);
            if (existing != null) {
                etFirstName.setText(existing.getFirstName());
                etLastName.setText(existing.getLastName());
                etPhone.setText(existing.getPhone());
                etEmail.setText(existing.getEmail());
                etNotes.setText(existing.getNotes());
                photoPath = existing.getPhotoPath() != null ? existing.getPhotoPath() : "";
            }
        } else
            btnSubmit.setText(R.string.action_add);

        btnSubmit.setOnClickListener(v -> {
            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String notes = etNotes.getText().toString().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, R.string.error_required_contact_fields, Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Contact.isValidPhone(phone)) {
                etPhone.setError(getString(R.string.error_invalid_phone));
                return;
            }

            if (contactDao.findByPhone(phone, contactId) != null) {
                etPhone.setError(getString(R.string.error_duplicate_phone));
                return;
            }

            if (contactId == -1) {
                long id = contactDao.insert(new Contact(0, firstName, lastName, phone, email, notes, photoPath));
                if (id == -1) {
                    Toast.makeText(this, R.string.error_insert_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                contactDao.update(new Contact(contactId, firstName, lastName, phone, email, notes, photoPath));
            }

            finish();
        });
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }
}
