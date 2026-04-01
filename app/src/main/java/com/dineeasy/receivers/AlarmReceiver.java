package com.dineeasy.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.dineeasy.utils.NotificationHelper;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        String body = intent.getStringExtra("body");
        NotificationHelper.createChannel(context);
        NotificationHelper.show(context, (int) System.currentTimeMillis(), title == null ? "DineEasy" : title, body == null ? "Update" : body);
    }
}
