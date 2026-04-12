package com.chefai.app.activity;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.chefai.app.R;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;
import com.chefai.app.util.CookingSessionStore;

import java.util.List;

public class CookingModeActivity extends AppCompatActivity implements SensorEventListener {

    private static final long PROXIMITY_DEBOUNCE_MS = 2000;

    private boolean isProximityFar = true;

    private TextView tvRecipeTitle;
    private TextView tvStepCounter;
    private TextView tvStepInstruction;
    private TextView tvStepDuration;
    private TextView tvProximityHint;
    private ProgressBar progressSteps;
    private Button btnPrev;
    private Button btnNext;
    private Button btnFinish;
    private Button btnOpenTimer;

    private Recipe recipe;
    private List<Recipe.CookingStep> steps;
    private int currentStepIndex = 0;

    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private long lastProximityTriggerAt = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cooking_mode);

        ImageButton btnBack = findViewById(R.id.btn_back);
        tvRecipeTitle = findViewById(R.id.tv_recipe_title);
        tvStepCounter = findViewById(R.id.tv_step_counter);
        tvStepInstruction = findViewById(R.id.tv_step_instruction);
        tvStepDuration = findViewById(R.id.tv_step_duration);
        tvProximityHint = findViewById(R.id.tv_proximity_hint);
        progressSteps = findViewById(R.id.progress_steps);
        btnPrev = findViewById(R.id.btn_prev_step);
        btnNext = findViewById(R.id.btn_next_step);
        btnFinish = findViewById(R.id.btn_finish);
        btnOpenTimer = findViewById(R.id.btn_open_timer);

        btnBack.setOnClickListener(v -> onBackPressed());

        long recipeId = getIntent().getLongExtra("recipe_id", -1);
        if (recipeId == -1) {
            finish();
            return;
        }

        RecipeRepository db = new RecipeRepository(this);
        recipe = db.getRecipe(recipeId);
        if (recipe == null || recipe.getSteps() == null || recipe.getSteps().isEmpty()) {
            Toast.makeText(this, R.string.no_steps_recipe, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        steps = recipe.getSteps();

        CookingSessionStore.Session session = CookingSessionStore.getSession(this, recipe.getId());
        if (session != null && session.totalSteps == steps.size()) {
            currentStepIndex = Math.max(0, Math.min(session.currentStep - 1, steps.size() - 1));
        }

        setupButtons();
        setupProximitySensor();
        bindStep();
    }

    private void setupButtons() {
        btnPrev.setOnClickListener(v -> {
            if (currentStepIndex > 0) {
                currentStepIndex--;
                bindStep();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentStepIndex < steps.size() - 1) {
                currentStepIndex++;
                bindStep();
            }
        });

        btnFinish.setOnClickListener(v -> {
            CookingSessionStore.removeSession(this, recipe.getId());
            Toast.makeText(this, R.string.cooking_completed, Toast.LENGTH_SHORT).show();
            finish();
        });

        btnOpenTimer.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.TAB_TIMER);
            startActivity(intent);
        });
    }

    private void setupProximitySensor() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        }

        if (proximitySensor == null) {
            tvProximityHint.setText(R.string.proximity_not_supported);
        } else {
            tvProximityHint.setText(R.string.proximity_hint);
        }
    }

    private void bindStep() {
        Recipe.CookingStep step = steps.get(currentStepIndex);

        CookingSessionStore.upsertSession(
                this,
                recipe.getId(),
                recipe.getTitle(),
                currentStepIndex + 1,
                steps.size()
        );

        tvRecipeTitle.setText(recipe.getTitle());
        tvStepCounter.setText(getString(R.string.cooking_step_of, currentStepIndex + 1, steps.size()));
        tvStepInstruction.setText(step.instruction);

        if (step.durationMinutes > 0) {
            tvStepDuration.setText(getString(R.string.step_duration, step.durationMinutes));
        } else {
            tvStepDuration.setText(R.string.step_duration_flexible);
        }

        progressSteps.setMax(steps.size());
        progressSteps.setProgress(currentStepIndex + 1);

        btnPrev.setEnabled(currentStepIndex > 0);
        btnNext.setEnabled(currentStepIndex < steps.size() - 1);
        btnFinish.setEnabled(currentStepIndex == steps.size() - 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) {
            return;
        }

        float value = event.values[0];
        boolean isNear = value < proximitySensor.getMaximumRange();
        long now = System.currentTimeMillis();

        if (!isNear) {
            // Tay roi khoi sensor -> reset trang thai, san sang cho lan che tiep theo
            isProximityFar = true;
            return;
        }

        // Chi trigger khi truoc do sensor dang o trang thai "far" (da thay tay roi ra) hoac
        // du thoi gian debounce ke tu lan trigger truoc
        if (isProximityFar && now - lastProximityTriggerAt >= PROXIMITY_DEBOUNCE_MS) {
            isProximityFar = false;
            lastProximityTriggerAt = now;
            if (currentStepIndex < steps.size() - 1) {
                currentStepIndex++;
                bindStep();
            } else {
                // Buoc cuoi - bao nguoi dung biet da het buoc
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // No-op
    }
}