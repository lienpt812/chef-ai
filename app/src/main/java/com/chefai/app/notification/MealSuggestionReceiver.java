package com.chefai.app.notification;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.chefai.app.R;
import com.chefai.app.activity.RecipeDetailActivity;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;
import com.chefai.app.util.AppSettings;

import java.util.List;
import java.util.Random;

public class MealSuggestionReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "meal_suggestion_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!AppSettings.isMealSuggestionEnabled(context)) {
            return;
        }

        List<Recipe> recipes = new RecipeRepository(context).getAllRecipes();
        if (recipes.isEmpty()) {
            return;
        }

        Recipe suggestion = recipes.get(new Random().nextInt(recipes.size()));
        String mealType = intent.getStringExtra("meal_type");
        if (mealType == null) {
            mealType = "meal";
        }

        createChannelIfNeeded(context);
        notifySuggestion(context, suggestion, mealType);
    }

    private void notifySuggestion(Context context, Recipe recipe, String mealType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent openDetail = new Intent(context, RecipeDetailActivity.class);
        openDetail.putExtra("recipe_id", recipe.getId());
        PendingIntent contentPi = PendingIntent.getActivity(
                context,
                ("meal_" + recipe.getId()).hashCode(),
                openDetail,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title = "lunch".equals(mealType)
                ? context.getString(R.string.meal_suggestion_lunch_title)
                : context.getString(R.string.meal_suggestion_dinner_title);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_today)
                .setContentTitle(title)
                .setContentText(context.getString(R.string.meal_suggestion_text, recipe.getTitle()))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentPi);

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(("meal_suggestion_" + recipe.getId() + mealType).hashCode(), builder.build());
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
                context.getString(R.string.meal_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription(context.getString(R.string.meal_channel_desc));
        nm.createNotificationChannel(channel);
    }
}
