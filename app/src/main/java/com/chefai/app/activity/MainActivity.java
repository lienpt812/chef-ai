package com.chefai.app.activity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.chefai.app.R;
import com.chefai.app.fragment.CookingSessionsFragment;
import com.chefai.app.fragment.FavoritesFragment;
import com.chefai.app.fragment.HomeFragment;
import com.chefai.app.fragment.SettingsFragment;
import com.chefai.app.fragment.TimerFragment;
import com.chefai.app.notification.MealSuggestionScheduler;
import com.chefai.app.util.AppSettings;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TAB = "extra_open_tab";
    public static final String TAB_TIMER = "tab_timer";
    private static final int REQ_POST_NOTIFICATIONS = 1001;

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppSettings.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_nav);
        ensureNotificationPermission();
        if (AppSettings.isMealSuggestionEnabled(this)) {
            MealSuggestionScheduler.scheduleDaily(this);
        }

        // Load home fragment by default
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_favorites) {
                fragment = new FavoritesFragment();
            } else if (id == R.id.nav_timer) {
                fragment = new TimerFragment();
            } else if (id == R.id.nav_cooking) {
                fragment = new CookingSessionsFragment();
            } else if (id == R.id.nav_settings) {
                fragment = new SettingsFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });

        handleOpenTabIntent();
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpenTabIntent();
    }

    private void handleOpenTabIntent() {
        String openTab = getIntent().getStringExtra(EXTRA_OPEN_TAB);
        if (TAB_TIMER.equals(openTab)) {
            bottomNav.setSelectedItemId(R.id.nav_timer);
            getIntent().removeExtra(EXTRA_OPEN_TAB);
        }
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIFICATIONS);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
