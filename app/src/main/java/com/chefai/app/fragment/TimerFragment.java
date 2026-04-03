package com.chefai.app.fragment;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.adapter.TimerAdapter;
import com.chefai.app.model.CookingTimer;
import com.chefai.app.notification.TimerAlarmScheduler;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TimerFragment extends Fragment {

    private static final String PREFS_NAME = "timer_prefs";
    private static final String KEY_TIMERS = "timers_json";
    private static final String KEY_SAVED_AT = "saved_at_ms";

    private static final String[][] QUICK = {
        {"Luộc", "10"},
        {"Hầm", "20"},
        {"Nướng", "30"},
        {"Nghỉ bột", "5"},
        {"Ướp", "60"}
    };

    private RecyclerView rvTimers;
    private EditText etTimerName, etTimerMinutes;
    private LinearLayout emptyState, llQuickTimers;
    private TextView tvActiveLabel;
    private TimerAdapter timerAdapter;
    private List<CookingTimer> timerList = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable tickRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvTimers = view.findViewById(R.id.rv_timers);
        etTimerName = view.findViewById(R.id.et_timer_name);
        etTimerMinutes = view.findViewById(R.id.et_timer_minutes);
        emptyState = view.findViewById(R.id.empty_state);
        tvActiveLabel = view.findViewById(R.id.tv_active_label);
        llQuickTimers = view.findViewById(R.id.ll_quick_timers);
        Button btnAdd = view.findViewById(R.id.btn_add_timer);

        // Setup RecyclerView
        rvTimers.setLayoutManager(new LinearLayoutManager(getContext()));
        timerAdapter = new TimerAdapter(getContext(), timerList, this::onTimerAction);
        rvTimers.setAdapter(timerAdapter);

        restoreTimers();

        // Quick timer buttons
        setupQuickTimers();

        // Add custom timer
        btnAdd.setOnClickListener(v -> addCustomTimer());

        updateEmptyState();
        startTicking();
    }

    private void setupQuickTimers() {
        llQuickTimers.removeAllViews();
        for (String[] qt : QUICK) {
            Button btn = new Button(getContext());
            btn.setText(getString(R.string.timer_quick_format, qt[0], Integer.parseInt(qt[1])));
            btn.setTextSize(12f);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(8);
            btn.setLayoutParams(params);
            btn.setBackgroundResource(R.drawable.bg_chip);
            btn.setTextColor(getResources().getColor(R.color.primary, null));

            final String label = qt[0];
            final int minutes = Integer.parseInt(qt[1]);
            btn.setOnClickListener(v -> addTimer(label, minutes * 60));

            llQuickTimers.addView(btn);
        }
    }

    private void addCustomTimer() {
        String label = etTimerName.getText().toString().trim();
        String minStr = etTimerMinutes.getText().toString().trim();

        if (TextUtils.isEmpty(minStr)) {
            Toast.makeText(getContext(), R.string.enter_minutes, Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(minStr);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), R.string.invalid_minutes, Toast.LENGTH_SHORT).show();
            return;
        }

        if (minutes <= 0) {
            Toast.makeText(getContext(), R.string.valid_minutes, Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(label)) label = getString(R.string.custom_timer);

        addTimer(label, minutes * 60);
        etTimerName.setText("");
        etTimerMinutes.setText("");
    }

    public void addTimer(String label, int seconds) {
        String id = System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
        CookingTimer timer = new CookingTimer(id, label, seconds);
        timerList.add(0, timer);
        timerAdapter.notifyItemInserted(0);
        rvTimers.scrollToPosition(0);
        updateEmptyState();
        persistTimers();
    }

    private void onTimerAction(String action, int position) {
        if (position < 0 || position >= timerList.size()) return;
        CookingTimer timer = timerList.get(position);

        switch (action) {
            case "play_pause":
                timer.setRunning(!timer.isRunning());
                if (timer.isRunning()) {
                    TimerAlarmScheduler.schedule(requireContext(), timer.getId(), timer.getLabel(), timer.getRemainingSeconds());
                } else {
                    TimerAlarmScheduler.cancel(requireContext(), timer.getId(), timer.getLabel());
                }
                timerAdapter.notifyItemChanged(position);
                persistTimers();
                break;
            case "reset":
                timer.reset();
                TimerAlarmScheduler.cancel(requireContext(), timer.getId(), timer.getLabel());
                timerAdapter.notifyItemChanged(position);
                persistTimers();
                break;
            case "remove":
                TimerAlarmScheduler.cancel(requireContext(), timer.getId(), timer.getLabel());
                timerList.remove(position);
                timerAdapter.notifyItemRemoved(position);
                updateEmptyState();
                persistTimers();
                break;
        }
    }

    private void startTicking() {
        tickRunnable = () -> {
            boolean changed = false;
            for (int i = 0; i < timerList.size(); i++) {
                CookingTimer t = timerList.get(i);
                boolean wasRunning = t.isRunning();
                t.tick();
                if (wasRunning) {
                    timerAdapter.notifyItemChanged(i);
                    changed = true;
                    if (t.isFinished()) {
                        TimerAlarmScheduler.cancel(requireContext(), t.getId(), t.getLabel());
                        Toast.makeText(
                                getContext(),
                                getString(R.string.timer_finished_format, t.getLabel()),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
            }
            if (changed) {
                persistTimers();
            }
            handler.postDelayed(tickRunnable, 1000);
        };
        handler.postDelayed(tickRunnable, 1000);
    }

    private void restoreTimers() {
        if (getContext() == null) {
            return;
        }
        timerList.clear();
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, 0);
        String json = prefs.getString(KEY_TIMERS, "[]");
        long savedAt = prefs.getLong(KEY_SAVED_AT, System.currentTimeMillis());
        long now = System.currentTimeMillis();
        int elapsedSeconds = (int) Math.max(0, (now - savedAt) / 1000L);
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                CookingTimer timer = new CookingTimer(
                        obj.optString("id"),
                        obj.optString("label"),
                        obj.optInt("totalSeconds", 0),
                        obj.optInt("remainingSeconds", 0),
                        obj.optBoolean("isRunning", false),
                        obj.optBoolean("isFinished", false)
                );

                if (timer.isRunning() && elapsedSeconds > 0) {
                    int newRemaining = timer.getRemainingSeconds() - elapsedSeconds;
                    if (newRemaining <= 0) {
                        timer.setRemainingSeconds(0);
                        timer.setRunning(false);
                        timer.setFinished(true);
                    } else {
                        timer.setRemainingSeconds(newRemaining);
                    }
                }
                timerList.add(timer);
            }
            timerAdapter.notifyDataSetChanged();
            updateEmptyState();
        } catch (Exception ignored) {
            timerList.clear();
            timerAdapter.notifyDataSetChanged();
            updateEmptyState();
        }
    }

    private void persistTimers() {
        if (getContext() == null) {
            return;
        }
        try {
            JSONArray arr = new JSONArray();
            for (CookingTimer t : timerList) {
                JSONObject obj = new JSONObject();
                obj.put("id", t.getId());
                obj.put("label", t.getLabel());
                obj.put("totalSeconds", t.getTotalSeconds());
                obj.put("remainingSeconds", t.getRemainingSeconds());
                obj.put("isRunning", t.isRunning());
                obj.put("isFinished", t.isFinished());
                arr.put(obj);
            }
            SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, 0);
            prefs.edit()
                    .putString(KEY_TIMERS, arr.toString())
                    .putLong(KEY_SAVED_AT, System.currentTimeMillis())
                    .apply();
        } catch (Exception ignored) {
        }
    }

    private void updateEmptyState() {
        boolean isEmpty = timerList.isEmpty();
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        tvActiveLabel.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        persistTimers();
        handler.removeCallbacks(tickRunnable);
    }
}
