package com.chefai.app.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.chefai.app.R;
import com.chefai.app.notification.MealSuggestionScheduler;
import com.chefai.app.util.AppSettings;

public class SettingsFragment extends Fragment {

    private static final String[] LANGUAGE_CODES = {"vi", "en"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SwitchCompat swTimerAlert = view.findViewById(R.id.switch_timer_alert);
        SwitchCompat swMealSuggestion = view.findViewById(R.id.switch_meal_suggestion);
        Spinner spLanguage = view.findViewById(R.id.sp_language);

        swTimerAlert.setChecked(AppSettings.isTimerAlertEnabled(requireContext()));
        swMealSuggestion.setChecked(AppSettings.isMealSuggestionEnabled(requireContext()));

        swTimerAlert.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppSettings.setTimerAlertEnabled(requireContext(), isChecked);
        });

        swMealSuggestion.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppSettings.setMealSuggestionEnabled(requireContext(), isChecked);
            if (isChecked) {
                MealSuggestionScheduler.scheduleDaily(requireContext());
            } else {
                MealSuggestionScheduler.cancelDaily(requireContext());
            }
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{getString(R.string.lang_vi), getString(R.string.lang_en)}
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLanguage.setAdapter(adapter);

        String current = AppSettings.getLanguage(requireContext());
        spLanguage.setSelection("en".equals(current) ? 1 : 0);

        spLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            boolean first = true;

            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (first) {
                    first = false;
                    return;
                }
                String selectedCode = LANGUAGE_CODES[position];
                if (!selectedCode.equals(AppSettings.getLanguage(requireContext()))) {
                    AppSettings.setLanguage(requireContext(), selectedCode);
                    requireActivity().recreate();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }
}
