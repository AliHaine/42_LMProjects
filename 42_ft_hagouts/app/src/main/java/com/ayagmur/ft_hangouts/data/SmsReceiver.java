package com.ayagmur.ft_hangouts.data;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.text.TextUtils;

import com.ayagmur.ft_hangouts.model.Contact;
import com.ayagmur.ft_hangouts.model.Message;
import com.ayagmur.ft_hangouts.ui.MessageActivity;

public class SmsReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) {
            return;
        }

        SmsMessage[] msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent);
        if (msgs == null || msgs.length == 0 || msgs[0] == null) return;

        String sender = msgs[0].getDisplayOriginatingAddress();
        if (TextUtils.isEmpty(sender)) return;

        StringBuilder body = new StringBuilder();
        long timestamp = msgs[0].getTimestampMillis();
        for (SmsMessage message : msgs) {
            if (message != null && message.getMessageBody() != null) {
                body.append(message.getMessageBody());
            }
        }
        if (body.length() == 0) return;

        ContactDao contactDao = new ContactDao(context);
        Contact contact = contactDao.findByPhone(sender);
        long contactId = contact != null
                ? contact.getId()
                : contactDao.insert(new Contact(0, sender, "", sender, null, null, null));
        if (contactId < 0) return;

        MessageDao messageDao = new MessageDao(context);
        if (messageDao.insert(new Message(contactId, body.toString(), false, timestamp)) < 0) {
            return;
        }

        Intent refresh = new Intent(MessageActivity.ACTION_SMS_RECEIVED);
        refresh.setPackage(context.getPackageName());
        context.sendBroadcast(refresh);
    }
}
