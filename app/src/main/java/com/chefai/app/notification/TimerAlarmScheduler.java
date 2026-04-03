package com.chefai.app.notification;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public final class TimerAlarmScheduler {

    private TimerAlarmScheduler() {
    }

    public static void schedule(Context context, String timerId, String timerLabel, int remainingSeconds) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null || remainingSeconds <= 0) {
            return;
        }

        long triggerAt = System.currentTimeMillis() + (remainingSeconds * 1000L);
        PendingIntent pi = buildPendingIntent(context, timerId, timerLabel, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        } catch (SecurityException ex) {
            // Fallback for devices restricting exact alarms.
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    public static void cancel(Context context, String timerId, String timerLabel) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        PendingIntent pi = buildPendingIntent(context, timerId, timerLabel, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pi);
    }

    private static PendingIntent buildPendingIntent(Context context, String timerId, String timerLabel, int flags) {
        Intent intent = new Intent(context, TimerFinishedReceiver.class);
        intent.putExtra("timer_id", timerId);
        intent.putExtra("timer_label", timerLabel);
        int requestCode = timerId != null
                ? timerId.hashCode()
                : (timerLabel != null ? timerLabel.hashCode() : 0);
        return PendingIntent.getBroadcast(context, requestCode, intent, flags);
    }
}
