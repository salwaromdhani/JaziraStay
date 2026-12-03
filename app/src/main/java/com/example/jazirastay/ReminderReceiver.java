package com.example.jazirastay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra("reminder_message");
        if (message == null) {
            message = "Rappel : votre séjour à Plage Privée commence demain 🌴";
        }
        NotificationHelper.showReminderNotification(context, message);
    }
}
