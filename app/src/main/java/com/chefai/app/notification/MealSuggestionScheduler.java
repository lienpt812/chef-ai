package com.chefai.app.notification;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public final class MealSuggestionScheduler {

    private static final int RC_LUNCH = 2001;
    private static final int RC_DINNER = 2002;

    private MealSuggestionScheduler() {
    }

    public static void scheduleDaily(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent lunchPi = PendingIntent.getBroadcast(
                context,
                RC_LUNCH,
                new Intent(context, MealSuggestionReceiver.class).putExtra("meal_type", "lunch"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        PendingIntent dinnerPi = PendingIntent.getBroadcast(
                context,
                RC_DINNER,
                new Intent(context, MealSuggestionReceiver.class).putExtra("meal_type", "dinner"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                nextTriggerAt(10, 30),
                AlarmManager.INTERVAL_DAY,
                lunchPi
        );
        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                nextTriggerAt(16, 30),
                AlarmManager.INTERVAL_DAY,
                dinnerPi
        );
    }

    public static void cancelDaily(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }

        PendingIntent lunchPi = PendingIntent.getBroadcast(
                context,
                RC_LUNCH,
                new Intent(context, MealSuggestionReceiver.class).putExtra("meal_type", "lunch"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        PendingIntent dinnerPi = PendingIntent.getBroadcast(
                context,
                RC_DINNER,
                new Intent(context, MealSuggestionReceiver.class).putExtra("meal_type", "dinner"),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(lunchPi);
        alarmManager.cancel(dinnerPi);
    }

    private static long nextTriggerAt(int hour, int minute) {
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        target.set(Calendar.HOUR_OF_DAY, hour);
        target.set(Calendar.MINUTE, minute);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1);
        }
        return target.getTimeInMillis();
    }
}
