package com.chefai.app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.chefai.app.util.AppSettings;

public class BootCompletedReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (AppSettings.isMealSuggestionEnabled(context)) {
                MealSuggestionScheduler.scheduleDaily(context);
            }
        }
    }
}
