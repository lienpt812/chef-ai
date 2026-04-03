package com.chefai.app.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.chefai.app.R;
import com.chefai.app.activity.MainActivity;
import com.chefai.app.util.AppSettings;

public class TimerFinishedReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "timer_alert_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!AppSettings.isTimerAlertEnabled(context)) {
            return;
        }

        String label = intent.getStringExtra("timer_label");
        if (label == null || label.isEmpty()) {
            label = context.getString(R.string.tab_timers);
        }

        createChannelIfNeeded(context);
        notifyTimerDone(context, label);
        vibrate(context);
        playAlertSound(context);
    }

    private void notifyTimerDone(Context context, String label) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.TAB_TIMER);
        PendingIntent contentPi = PendingIntent.getActivity(
                context,
                901,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(context.getString(R.string.timer_done_title))
                .setContentText(context.getString(R.string.timer_done_text, label))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPi);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(("timer_done_" + label).hashCode(), builder.build());
        }
    }

    private void vibrate(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 250, 150, 250, 150, 350}, -1));
        } else {
            vibrator.vibrate(new long[]{0, 250, 150, 250, 150, 350}, -1);
        }
    }

    private void playAlertSound(Context context) {
        int rawResId = context.getResources().getIdentifier("timer_song", "raw", context.getPackageName());
        if (rawResId != 0) {
            MediaPlayer player = MediaPlayer.create(context, rawResId);
            if (player != null) {
                player.setOnCompletionListener(MediaPlayer::release);
                player.start();
                return;
            }
        }

        Uri alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alertUri == null) {
            alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }
        final Ringtone ringtone = RingtoneManager.getRingtone(context, alertUri);
        if (ringtone != null) {
            ringtone.play();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (ringtone.isPlaying()) {
                    ringtone.stop();
                }
            }, 8000);
        }
    }

    private void createChannelIfNeeded(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.timer_channel_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(context.getString(R.string.timer_channel_desc));
        nm.createNotificationChannel(channel);
    }
}
