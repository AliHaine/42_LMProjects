package com.ayagmur.ft_hangouts.data;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;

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
        if (msgs == null || msgs.length == 0) return;

        String sender = msgs[0].getDisplayOriginatingAddress();
        StringBuilder body = new StringBuilder();
        long timestamp = msgs[0].getTimestampMillis();
        for (SmsMessage m : msgs) {
            body.append(m.getMessageBody());
        }

        ContactDao contactDao = new ContactDao(context);
        MessageDao messageDao = new MessageDao(context);

        Contact contact = contactDao.findByPhone(sender);
        if (contact != null) {
            messageDao.insert(new Message(contact.getId(), body.toString(), false, timestamp));
        }

        Intent refresh = new Intent(MessageActivity.ACTION_SMS_RECEIVED);
        refresh.setPackage(context.getPackageName());
        context.sendBroadcast(refresh);
    }
}
