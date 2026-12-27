package com.ayagmur.ft_hangouts.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.ayagmur.ft_hangouts.R;
import com.ayagmur.ft_hangouts.data.ContactDao;
import com.ayagmur.ft_hangouts.model.Contact;

import java.util.List;
import java.util.Locale;

public class ContactAdapter extends BaseAdapter {

    private List<Contact> contacts;

    public ContactAdapter(List<Contact> contacts) {
        this.contacts = contacts;
    }

    public void updateContacts(List<Contact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        ContactViewHolder holder;
        if (row == null) {
            row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
            holder = new ContactViewHolder(row);
            row.setTag(holder);
        } else {
            holder = (ContactViewHolder) row.getTag();
        }
        Contact contact = getItem(position);

        String displayName = (contact.getLastName().toUpperCase(Locale.getDefault())
                + " " + contact.getFirstName()).trim();
        holder.tvName.setText(displayName);
        holder.tvPhone.setText(contact.getPhone());

        String notes = contact.getNotes();
        if (notes != null && !notes.isEmpty()) {
            holder.tvNote.setVisibility(View.VISIBLE);
            holder.tvNote.setText(notes);
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        bindAvatar(holder.ivAvatar, contact.getPhotoPath());

        row.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, MessageActivity.class);
            intent.putExtra(ContactActivity.EXTRA_CONTACT_ID, contact.getId());
            context.startActivity(intent);
        });

        holder.btnEdit.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, ContactActivity.class);
            intent.putExtra(ContactActivity.EXTRA_CONTACT_ID, contact.getId());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            Context context = v.getContext();
            new AlertDialog.Builder(context)
                    .setTitle(R.string.delete_contact_title)
                    .setMessage(R.string.delete_contact_message)
                    .setPositiveButton(R.string.action_delete, (d, w) -> {
                        ContactDao dao = new ContactDao(context);
                        if (dao.delete(contact.getId()) > 0) {
                            updateContacts(dao.getAll());
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        });

        return row;
    }

    @Override
    public int getCount() {
        return contacts.size();
    }

    @Override
    public Contact getItem(int position) {
        return contacts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    private void bindAvatar(ImageView ivAvatar, String photoPath) {
        ivAvatar.setImageResource(android.R.drawable.ic_menu_myplaces);
        if (photoPath == null || photoPath.isEmpty())
            return;
        Bitmap bitmap = decodeSampledBitmap(photoPath, 168, 168);
        if (bitmap != null)
            ivAvatar.setImageBitmap(bitmap);
    }

    private Bitmap decodeSampledBitmap(String path, int reqWidth, int reqHeight) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);
        if (options.outWidth <= 0 || options.outHeight <= 0)
            return null;

        int inSampleSize = 1;
        while (options.outHeight / inSampleSize > reqHeight || options.outWidth / inSampleSize > reqWidth) {
            inSampleSize *= 2;
        }

        options.inJustDecodeBounds = false;
        options.inSampleSize = inSampleSize;
        return BitmapFactory.decodeFile(path, options);
    }

    private static class ContactViewHolder {
        ImageView ivAvatar;
        TextView tvName;
        TextView tvPhone;
        TextView tvNote;
        ImageButton btnDelete;
        ImageButton btnEdit;

        ContactViewHolder(View itemView) {
            ivAvatar = itemView.findViewById(R.id.ivAvatar);
            tvName = itemView.findViewById(R.id.tvContactName);
            tvPhone = itemView.findViewById(R.id.tvContactPhone);
            tvNote = itemView.findViewById(R.id.tvLastMessage);
            btnDelete = itemView.findViewById(R.id.btnDeleteContact);
            btnEdit = itemView.findViewById(R.id.btnEditContact);

            ivAvatar.setClipToOutline(true);
            ivAvatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
        }
    }
}
