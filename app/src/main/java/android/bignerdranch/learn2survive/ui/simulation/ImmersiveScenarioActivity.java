package android.bignerdranch.learn2survive.ui.simulation;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;

import android.bignerdranch.learn2survive.R;
import android.bignerdranch.learn2survive.data.repository.ScenarioRepository;
import android.bignerdranch.learn2survive.data.repository.ScenarioAttemptRepositoryImpl;
import android.bignerdranch.learn2survive.data.repository.UserRepositoryImpl;
import android.bignerdranch.learn2survive.domain.engine.ScenarioEngine;
import android.bignerdranch.learn2survive.domain.model.DisasterCondition;
import android.bignerdranch.learn2survive.domain.model.EmergencySupply;
import android.bignerdranch.learn2survive.domain.model.ImmersiveScenario;
import android.bignerdranch.learn2survive.domain.model.ScenarioAttempt;
import android.bignerdranch.learn2survive.domain.model.ScenarioPhase;
import android.bignerdranch.learn2survive.domain.model.ScenarioStep;
import android.bignerdranch.learn2survive.domain.model.ScenarioStepChoice;
import android.bignerdranch.learn2survive.domain.repository.ScenarioAttemptRepository;
import android.bignerdranch.learn2survive.ui.simulation.adapters.SupplySelectionAdapter;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ImmersiveScenarioActivity extends AppCompatActivity {
    public static final String EXTRA_SCENARIO_ID = "scenario_id";

    // Warning Screen Views
    private LinearLayout warningScreen;
    private TextView warningIconTextView;
    private TextView warningTitleTextView;
    private LottieAnimationView warningAnimationView;
    private TextView warningMessageTextView;
    private TextView countdownTextView;
    private Button startScenarioButton;

    // Situation Screen Views
    private LinearLayout situationScreen;
    private TextView situationTitleTextView;
    private ImageView situationImageView;
    private TextView situationDescriptionTextView;
    private TextView situationQuestionTextView;
    private Button situationChoice1Button;
    private Button situationChoice2Button;
    private Button situationChoice3Button;

    // Supplies Screen Views
    private LinearLayout suppliesScreen;
    private TextView suppliesTitleTextView;
    private TextView suppliesLimitTextView;
    private TextView suppliesCountTextView;
    private TextView backpackStatusTextView;
    private RecyclerView suppliesRecyclerView;
    private Button confirmSuppliesButton;

    // Evacuation Screen Views
    private LinearLayout evacuationScreen;
    private TextView evacuationTitleTextView;
    private TextView evacuationDescriptionTextView;
    private Button evacuationChoice1Button;
    private Button evacuationChoice2Button;
    private Button evacuationChoice3Button;

    // Conditions Screen Views
    private LinearLayout conditionsScreen;
    private TextView conditionsTitleTextView;
    private LottieAnimationView conditionsAnimationView;
    private TextView conditionsDescriptionTextView;
    private TextView conditionsQuestionTextView;
    private Button conditionsChoice1Button;
    private Button conditionsChoice2Button;

    // Consequences Screen Views
    private LinearLayout consequencesScreen;
    private TextView consequencesTitleTextView;
    private LottieAnimationView consequencesAnimationView;
    private TextView consequencesDescriptionTextView;
    private Button viewFeedbackButton;

    // Feedback Screen Views
    private LinearLayout feedbackScreen;
    private TextView feedbackTitleTextView;
    private TextView survivalStatusTextView;
    private TextView feedbackDescriptionTextView;
    private TextView rewardsTextView;
    private Button returnToDashboardButton;

    private ProgressBar progressBar;

    private ScenarioRepository scenarioRepository;
    private ScenarioAttemptRepository scenarioAttemptRepository;
    private UserRepositoryImpl userRepository;
    private ScenarioEngine scenarioEngine;
    private ImmersiveScenario scenario;
    private SupplySelectionAdapter supplyAdapter;
    private List<EmergencySupply> selectedSupplies;
    private String currentUserId;

    private MediaPlayer soundPlayer;
    private CountDownTimer countdownTimer;
    private CountDownTimer conditionsTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_immersive_scenario);

        String scenarioId = getIntent().getStringExtra(EXTRA_SCENARIO_ID);

        scenarioRepository = ScenarioRepository.getInstance();
        scenarioAttemptRepository = new ScenarioAttemptRepositoryImpl();
        userRepository = new UserRepositoryImpl();
        selectedSupplies = new ArrayList<>();

        currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        initViews();
        loadScenario(scenarioId);
    }

    private void initViews() {
        // Warning Screen
        warningScreen = findViewById(R.id.warningScreen);
        if (warningScreen != null) {
            warningIconTextView = findViewById(R.id.warningIconTextView);
            warningTitleTextView = findViewById(R.id.warningTitleTextView);
            warningAnimationView = findViewById(R.id.warningAnimationView);
            warningMessageTextView = findViewById(R.id.warningMessageTextView);
            countdownTextView = findViewById(R.id.countdownTextView);
            startScenarioButton = findViewById(R.id.startScenarioButton);
        }

        // Situation Screen
        situationScreen = findViewById(R.id.situationScreen);
        if (situationScreen != null) {
            situationTitleTextView = findViewById(R.id.situationTitleTextView);
            situationImageView = findViewById(R.id.situationImageView);
            situationDescriptionTextView = findViewById(R.id.situationDescriptionTextView);
            situationQuestionTextView = findViewById(R.id.situationQuestionTextView);
            situationChoice1Button = findViewById(R.id.situationChoice1Button);
            situationChoice2Button = findViewById(R.id.situationChoice2Button);
            situationChoice3Button = findViewById(R.id.situationChoice3Button);
        }

        // Supplies Screen
        suppliesScreen = findViewById(R.id.suppliesScreen);
        if (suppliesScreen != null) {
            suppliesTitleTextView = findViewById(R.id.suppliesTitleTextView);
            suppliesLimitTextView = findViewById(R.id.suppliesLimitTextView);
            suppliesCountTextView = findViewById(R.id.suppliesCountTextView);
            backpackStatusTextView = findViewById(R.id.backpackStatusTextView);
            suppliesRecyclerView = findViewById(R.id.suppliesRecyclerView);
            confirmSuppliesButton = findViewById(R.id.confirmSuppliesButton);
        }

        // Evacuation Screen
        evacuationScreen = findViewById(R.id.evacuationScreen);
        if (evacuationScreen != null) {
            evacuationTitleTextView = findViewById(R.id.evacuationTitleTextView);
            evacuationDescriptionTextView = findViewById(R.id.evacuationDescriptionTextView);
            evacuationChoice1Button = findViewById(R.id.evacuationChoice1Button);
            evacuationChoice2Button = findViewById(R.id.evacuationChoice2Button);
            evacuationChoice3Button = findViewById(R.id.evacuationChoice3Button);
        }

        // Conditions Screen
        conditionsScreen = findViewById(R.id.conditionsScreen);
        if (conditionsScreen != null) {
            conditionsTitleTextView = findViewById(R.id.conditionsTitleTextView);
            conditionsAnimationView = findViewById(R.id.conditionsAnimationView);
            conditionsDescriptionTextView = findViewById(R.id.conditionsDescriptionTextView);
            conditionsQuestionTextView = findViewById(R.id.conditionsQuestionTextView);
            conditionsChoice1Button = findViewById(R.id.conditionsChoice1Button);
            conditionsChoice2Button = findViewById(R.id.conditionsChoice2Button);
        }

        // Consequences Screen
        consequencesScreen = findViewById(R.id.consequencesScreen);
        if (consequencesScreen != null) {
            consequencesTitleTextView = findViewById(R.id.consequencesTitleTextView);
            consequencesAnimationView = findViewById(R.id.consequencesAnimationView);
            consequencesDescriptionTextView = findViewById(R.id.consequencesDescriptionTextView);
            viewFeedbackButton = findViewById(R.id.viewFeedbackButton);
        }

        // Feedback Screen
        feedbackScreen = findViewById(R.id.feedbackScreen);
        if (feedbackScreen != null) {
            feedbackTitleTextView = findViewById(R.id.feedbackTitleTextView);
            survivalStatusTextView = findViewById(R.id.survivalStatusTextView);
            feedbackDescriptionTextView = findViewById(R.id.feedbackDescriptionTextView);
            rewardsTextView = findViewById(R.id.rewardsTextView);
            returnToDashboardButton = findViewById(R.id.returnToDashboardButton);
        }

        progressBar = findViewById(R.id.progressBar);

        // Setup confirm supplies button
        if (confirmSuppliesButton != null) {
            confirmSuppliesButton.setOnClickListener(v -> confirmSupplies());
        }
    }

    private void loadScenario(String scenarioId) {
        progressBar.setVisibility(View.VISIBLE);

        try {
            scenario = scenarioRepository.getScenario(scenarioId);

            if (scenario == null) {
                Toast.makeText(this, "Scenario not found: " + scenarioId, Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
                finish();
                return;
            }

            scenarioEngine = new ScenarioEngine(scenario);
            scenarioEngine.setListener(new ScenarioEngineListener());

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(scenario.getTitle());
            }

            progressBar.setVisibility(View.GONE);
            showStep(scenarioEngine.getCurrentStep());
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getClass().getSimpleName() + " - " + e.getMessage(), Toast.LENGTH_LONG).show();
            progressBar.setVisibility(View.GONE);
            finish();
        }
    }

    /**
     * Listener for scenario engine events.
     */
    private class ScenarioEngineListener implements ScenarioEngine.ScenarioEngineListener {
        @Override
        public void onStepChanged(ScenarioStep newStep) {
            showStep(newStep);
        }

        @Override
        public void onConditionAdded(DisasterCondition condition) {
            // Show condition alert
            Toast.makeText(ImmersiveScenarioActivity.this, 
                    "Condition: " + condition.getDescription(), 
                    Toast.LENGTH_LONG).show();
        }

        @Override
        public void onHealthChanged(int newHealth) {
            // Update health display if available
            // For now, could show a visual indicator
        }

        @Override
        public void onTimeChanged(int newTimeRemaining) {
            // Update time display if available
        }

        @Override
        public void onScenarioCompleted(ScenarioEngine.ScenarioResult result) {
            saveScenarioAttempt(result);
            showFeedback(result);
        }

        @Override
        public void onError(String errorMessage) {
            Toast.makeText(ImmersiveScenarioActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Display a scenario step based on its phase.
     */
    private void showStep(ScenarioStep step) {
        if (step == null) {
            Toast.makeText(this, "No step to display", Toast.LENGTH_SHORT).show();
            return;
        }

        hideAllScreens();

        switch (step.getPhase()) {
            case WARNING:
                showWarningScreen(step);
                break;
            case SITUATION_EVALUATION:
                showSituationScreen(step);
                break;
            case SUPPLIES_SELECTION:
                showSuppliesScreen(step);
                break;
            case EVACUATION_ACTIONS:
                showEvacuationScreen(step);
                break;
            case CHANGING_CONDITIONS:
                showConditionsScreen(step);
                break;
            case CONSEQUENCES:
                showConsequencesScreen(step);
                break;
            case FEEDBACK:
                showFeedbackScreen();
                break;
        }
        
        // Add fade-in animation for the new screen
        animateScreenIn();
    }

    /**
     * Add fade-in animation for the current screen
     */
    private void animateScreenIn() {
        android.view.View currentScreen = getCurrentVisibleScreen();
        if (currentScreen != null) {
            currentScreen.setAlpha(0f);
            currentScreen.animate()
                    .alpha(1f)
                    .setDuration(300)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start();
        }
    }

    /**
     * Get the currently visible screen
     */
    private android.view.View getCurrentVisibleScreen() {
        if (warningScreen.getVisibility() == View.VISIBLE) return warningScreen;
        if (situationScreen.getVisibility() == View.VISIBLE) return situationScreen;
        if (suppliesScreen.getVisibility() == View.VISIBLE) return suppliesScreen;
        if (evacuationScreen.getVisibility() == View.VISIBLE) return evacuationScreen;
        if (conditionsScreen.getVisibility() == View.VISIBLE) return conditionsScreen;
        if (consequencesScreen.getVisibility() == View.VISIBLE) return consequencesScreen;
        if (feedbackScreen.getVisibility() == View.VISIBLE) return feedbackScreen;
        return null;
    }

    private void showWarningScreen(ScenarioStep step) {
        hideAllScreens();
        warningScreen.setVisibility(View.VISIBLE);

        warningTitleTextView.setText(step.getTitle());
        warningMessageTextView.setText(step.getDescription());

        // Play warning sound
        playSoundEffect(scenario.getWarningSoundUrl());

        // Load warning animation
        if (step.getAnimationUrl() != null && !step.getAnimationUrl().isEmpty()) {
            loadLottieAnimation(warningAnimationView, step.getAnimationUrl());
        }

        // Start countdown
        startCountdown(step.getTimeLimitSeconds());

        // Setup start button
        startScenarioButton.setOnClickListener(v -> {
            if (countdownTimer != null) {
                countdownTimer.cancel();
            }
            // Select the only choice to advance
            if (step.getChoices() != null && !step.getChoices().isEmpty()) {
                scenarioEngine.selectChoice(step.getChoices().get(0).getId());
            }
        });
    }

    private void showSituationScreen(ScenarioStep step) {
        hideAllScreens();
        situationScreen.setVisibility(View.VISIBLE);

        situationTitleTextView.setText(step.getTitle());
        situationDescriptionTextView.setText(step.getDescription());
        situationQuestionTextView.setText("What should you do?");

        // Load scenario image
        if (situationImageView != null) {
            if (scenario.getImageUrl() != null && !scenario.getImageUrl().isEmpty()) {
                situationImageView.setVisibility(View.VISIBLE);
                com.bumptech.glide.Glide.with(this)
                        .load(scenario.getImageUrl())
                        .into(situationImageView);
            } else {
                situationImageView.setVisibility(View.GONE);
            }
        }

        // Setup choices from step
        List<ScenarioStepChoice> choices = step.getChoices();
        if (choices != null && !choices.isEmpty()) {
            setupChoiceButtons(choices, situationChoice1Button, situationChoice2Button, situationChoice3Button);
        }

        // Add entrance animations
        animateScreenEntrance();
    }

    private void animateScreenEntrance() {
        // Animate title with fade in
        android.view.animation.Animation fadeInUp = android.view.animation.AnimationUtils.loadAnimation(
                this, R.anim.scenario_fade_in_up);
        situationTitleTextView.startAnimation(fadeInUp);

        // Animate description with delay
        situationDescriptionTextView.postDelayed(() -> {
            android.view.animation.Animation descAnim = android.view.animation.AnimationUtils.loadAnimation(
                    this, R.anim.scenario_fade_in_up);
            situationDescriptionTextView.startAnimation(descAnim);
        }, 100);

        // Animate question with delay
        situationQuestionTextView.postDelayed(() -> {
            android.view.animation.Animation questionAnim = android.view.animation.AnimationUtils.loadAnimation(
                    this, R.anim.scenario_fade_in_up);
            situationQuestionTextView.startAnimation(questionAnim);
        }, 200);

        // Animate buttons with staggered delay
        Button[] buttons = {situationChoice1Button, situationChoice2Button, situationChoice3Button};
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            final Button button = buttons[i];
            if (button.getVisibility() == View.VISIBLE) {
                button.postDelayed(() -> {
                    android.view.animation.Animation buttonAnim = android.view.animation.AnimationUtils.loadAnimation(
                            this, R.anim.scenario_button_slide);
                    button.startAnimation(buttonAnim);
                }, 300 + (index * 100));
            }
        }
    }

    private void showSuppliesScreen(ScenarioStep step) {
        hideAllScreens();
        suppliesScreen.setVisibility(View.VISIBLE);

        suppliesTitleTextView.setText(step.getTitle());
        suppliesLimitTextView.setText("Select up to " + step.getMaxSuppliesAllowed() + " items");

        // Setup supplies recycler view
        supplyAdapter = new SupplySelectionAdapter(scenario.getAvailableSupplies(), selectedSupplies, step.getMaxSuppliesAllowed());
        supplyAdapter.setOnSupplySelectionListener(this::updateConfirmButton);
        suppliesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        suppliesRecyclerView.setAdapter(supplyAdapter);

        updateConfirmButton();
    }

    private void showEvacuationScreen(ScenarioStep step) {
        hideAllScreens();
        evacuationScreen.setVisibility(View.VISIBLE);

        evacuationTitleTextView.setText(step.getTitle());
        evacuationDescriptionTextView.setText(step.getDescription());

        // Setup choices from step
        List<ScenarioStepChoice> choices = step.getChoices();
        if (choices != null && !choices.isEmpty()) {
            setupChoiceButtons(choices, evacuationChoice1Button, evacuationChoice2Button, evacuationChoice3Button);
        }
    }

    private void showConditionsScreen(ScenarioStep step) {
        hideAllScreens();
        conditionsScreen.setVisibility(View.VISIBLE);

        conditionsTitleTextView.setText(step.getTitle());
        conditionsDescriptionTextView.setText(step.getDescription());
        conditionsQuestionTextView.setText("How do you respond?");

        // Load animation
        if (step.getAnimationUrl() != null && !step.getAnimationUrl().isEmpty()) {
            loadLottieAnimation(conditionsAnimationView, step.getAnimationUrl());
        }

        // Setup choices from step
        List<ScenarioStepChoice> choices = step.getChoices();
        if (choices != null && !choices.isEmpty()) {
            setupChoiceButtons(choices, conditionsChoice1Button, conditionsChoice2Button);
        }
    }

    private void showConsequencesScreen(ScenarioStep step) {
        hideAllScreens();
        consequencesScreen.setVisibility(View.VISIBLE);

        consequencesTitleTextView.setText(step.getTitle());
        consequencesDescriptionTextView.setText(step.getDescription());

        // Load animation
        if (step.getAnimationUrl() != null && !step.getAnimationUrl().isEmpty()) {
            loadLottieAnimation(consequencesAnimationView, step.getAnimationUrl());
        }

        // Setup choice to view feedback
        if (step.getChoices() != null && !step.getChoices().isEmpty()) {
            ScenarioStepChoice choice = step.getChoices().get(0);
            viewFeedbackButton.setText(choice.getText());
            viewFeedbackButton.setOnClickListener(v -> {
                scenarioEngine.selectChoice(choice.getId());
            });
        }
    }

    private void showFeedbackScreen() {
        hideAllScreens();
        feedbackScreen.setVisibility(View.VISIBLE);

        feedbackTitleTextView.setText("Scenario Complete");
        
        // This will be updated when scenario completes
        survivalStatusTextView.setText("Processing results...");
        feedbackDescriptionTextView.setText("Calculating your performance based on decisions made.");
        rewardsTextView.setText("");
        
        returnToDashboardButton.setOnClickListener(v -> {
            returnToDashboard();
        });
    }

    private void showFeedback(ScenarioEngine.ScenarioResult result) {
        hideAllScreens();
        feedbackScreen.setVisibility(View.VISIBLE);

        String scenarioId = scenario.getId();
        boolean isTyphoon = "typhoon_safe_choice".equals(scenarioId);
        boolean isFlood = "flood_rising_decisions".equals(scenarioId);
        boolean isFire = "fire_safe_way".equals(scenarioId);

        if (isFire) {
            feedbackTitleTextView.setText("FIRE PREPAREDNESS FEEDBACK");
        } else if (isFlood) {
            feedbackTitleTextView.setText("FLOOD PREPAREDNESS FEEDBACK");
        } else if (isTyphoon) {
            feedbackTitleTextView.setText("TYPHOON PREPAREDNESS FEEDBACK");
        } else {
            feedbackTitleTextView.setText("EARTHQUAKE PREPAREDNESS FEEDBACK");
        }

        if (result.isSurvived()) {
            survivalStatusTextView.setText("✓ SURVIVED");
            survivalStatusTextView.setTextColor(getResources().getColor(R.color.secondary));
        } else {
            survivalStatusTextView.setText("✗ DID NOT SURVIVE");
            survivalStatusTextView.setTextColor(getResources().getColor(R.color.danger));
        }

        StringBuilder feedback = new StringBuilder();
        feedback.append("═══════════════════════════════════\n");
        feedback.append("SCORE BREAKDOWN (100 POINTS)\n");
        feedback.append("═══════════════════════════════════\n\n");

        if (result.getScoreBreakdown() != null) {
            int situationScore = getIntFromMap(result.getScoreBreakdown(), "situationScore");
            int suppliesScore = getIntFromMap(result.getScoreBreakdown(), "suppliesScore");
            int evacuationScore = getIntFromMap(result.getScoreBreakdown(), "evacuationScore");
            int adaptabilityScore = getIntFromMap(result.getScoreBreakdown(), "adaptabilityScore");
            int preparednessScore = getIntFromMap(result.getScoreBreakdown(), "preparednessScore");
            int totalScore = getIntFromMap(result.getScoreBreakdown(), "totalScore");

            feedback.append("📊 Situation Evaluation: ").append(situationScore).append("/20\n");
            feedback.append("🎒 Supply Selection: ").append(suppliesScore).append("/20\n");
            feedback.append("🚶 Evacuation Actions: ").append(evacuationScore).append("/25\n");
            feedback.append("🔄 Adaptability: ").append(adaptabilityScore).append("/25\n");
            feedback.append("📋 Preparedness: ").append(preparednessScore).append("/10\n");
            feedback.append("─────────────────────────────\n");
            feedback.append("TOTAL SCORE: ").append(totalScore).append("/100\n\n");
        }

        feedback.append("═══════════════════════════════════\n");
        feedback.append("DECISION ANALYSIS\n");
        feedback.append("═══════════════════════════════════\n\n");

        Map<String, String> decisions = result.getDecisions();
        if (decisions != null) {
            String situationExplanation = decisions.get(ScenarioPhase.SITUATION_EVALUATION.name() + "_explanation");
            if (situationExplanation != null) {
                feedback.append("🏠 SITUATION EVALUATION:\n");
                feedback.append(situationExplanation).append("\n\n");
            }

            String evacuationExplanation = decisions.get(ScenarioPhase.EVACUATION_ACTIONS.name() + "_explanation");
            if (evacuationExplanation != null) {
                feedback.append("🚶 EVACUATION ACTIONS:\n");
                feedback.append(evacuationExplanation).append("\n\n");
            }

            String conditionExplanation = decisions.get(ScenarioPhase.CHANGING_CONDITIONS.name() + "_explanation");
            if (conditionExplanation != null) {
                feedback.append("🔄 ADAPTABILITY TO CONDITIONS:\n");
                feedback.append(conditionExplanation).append("\n\n");
            }
        }

        feedback.append("═══════════════════════════════════\n");
        feedback.append("PRACTICAL PREPAREDNESS TIPS\n");
        feedback.append("═══════════════════════════════════\n\n");

        if (isFire) {
            feedback.append("✓ Know multiple escape routes from your building\n");
            feedback.append("✓ Never use elevators during a fire - always use stairs\n");
            feedback.append("✓ Evacuate immediately - don't gather belongings\n");
            feedback.append("✓ Stay low to avoid smoke inhalation\n");
            feedback.append("✓ Check doors for heat before opening\n");
            feedback.append("✓ Never re-enter a burning building\n");
            feedback.append("✓ Have a designated meeting place outside\n");
            feedback.append("✓ Practice fire drills regularly\n");
        } else if (isFlood) {
            feedback.append("✓ Monitor flood warnings and weather alerts\n");
            feedback.append("✓ Have a grab-and-go emergency kit ready at all times\n");
            feedback.append("✓ Know your evacuation routes to higher ground\n");
            feedback.append("✓ Never walk or drive through floodwater - Turn Around Don't Drown\n");
            feedback.append("✓ Stay away from downed power lines - at least 10 meters\n");
            feedback.append("✓ Avoid entering flooded areas to retrieve belongings\n");
            feedback.append("✓ Move to higher ground immediately when warned\n");
            feedback.append("✓ Never shelter in attics or upper floors - go to roof if trapped\n");
        } else if (isTyphoon) {
            feedback.append("✓ Monitor official weather broadcasts and evacuation orders\n");
            feedback.append("✓ Secure windows, doors, and outdoor items before typhoon strikes\n");
            feedback.append("✓ Prepare emergency supplies (water, food, flashlight, radio, first aid)\n");
            feedback.append("✓ Know your evacuation route and have a plan for where to go\n");
            feedback.append("✓ Only evacuate when officially ordered or home becomes unsafe\n");
            feedback.append("✓ Never travel during typhoon conditions unless evacuating\n");
            feedback.append("✓ Stay away from windows and exterior walls during the storm\n");
            feedback.append("✓ Move to an interior room on the lowest floor when winds peak\n");
        } else {
            feedback.append("✓ Practice DROP, COVER, and HOLD ON regularly\n");
            feedback.append("✓ Secure heavy furniture to walls\n");
            feedback.append("✓ Create and maintain an emergency supply kit\n");
            feedback.append("✓ Identify safe spots in each room of your home\n");
            feedback.append("✓ Know your evacuation routes and meeting points\n");
            feedback.append("✓ Stay away from windows, glass, and heavy objects\n");
            feedback.append("✓ Never use elevators during/after earthquakes\n");
            feedback.append("✓ Move to open areas away from buildings after shaking\n");
        }

        feedbackDescriptionTextView.setText(feedback.toString());

        StringBuilder rewards = new StringBuilder();
        rewards.append("Final Health: ").append(result.getFinalHealth()).append("/100\n");
        rewards.append("Time Remaining: ").append(result.getFinalTimeRemaining()).append(" seconds\n\n");
        rewards.append("REWARDS EARNED:\n");
        rewards.append("+").append(result.getXpEarned()).append(" XP\n");
        rewards.append("+").append(result.getCoinsEarned()).append(" Coins\n\n");

        if (currentUserId != null) {
            loadPreviousAttempts(rewards);
        }

        rewardsTextView.setText(rewards.toString());

        returnToDashboardButton.setOnClickListener(v -> {
            returnToDashboard();
        });
    }

    private void loadPreviousAttempts(StringBuilder rewards) {
        scenarioAttemptRepository.getScenarioAttempts(currentUserId, scenario.getId(),
                new ScenarioAttemptRepository.LoadCallback() {
                    @Override
                    public void onSuccess(List<ScenarioAttempt> attempts) {
                        if (attempts != null && !attempts.isEmpty()) {
                            rewards.append("═══════════════════════════════════\n");
                            rewards.append("PREVIOUS ATTEMPTS\n");
                            rewards.append("═══════════════════════════════════\n");
                            rewards.append("Total attempts: ").append(attempts.size()).append("\n\n");

                            ScenarioAttempt bestAttempt = attempts.get(0);
                            for (ScenarioAttempt attempt : attempts) {
                                if (attempt.getTotalScore() > bestAttempt.getTotalScore()) {
                                    bestAttempt = attempt;
                                }
                            }

                            rewards.append("Best Score: ").append(bestAttempt.getTotalScore()).append("/100\n");
                            rewards.append("Attempt #").append(bestAttempt.getAttemptNumber()).append("\n");
                        }
                        rewardsTextView.setText(rewards.toString());
                    }

                    @Override
                    public void onFailure(Exception e) {
                        rewardsTextView.setText(rewards.toString());
                    }
                });
    }

    /**
     * Helper method to setup choice buttons from ScenarioStepChoice list
     */
    private void setupChoiceButtons(List<ScenarioStepChoice> choices, Button... buttons) {
        for (int i = 0; i < buttons.length; i++) {
            if (i < choices.size()) {
                ScenarioStepChoice choice = choices.get(i);
                buttons[i].setText(choice.getText());
                buttons[i].setVisibility(View.VISIBLE);
                buttons[i].setOnClickListener(v -> {
                    // Show feedback before proceeding
                    showChoiceFeedback(choice);
                });
            } else {
                buttons[i].setVisibility(View.GONE);
            }
        }
    }

    /**
     * Show feedback for a choice selection
     */
    private void showChoiceFeedback(ScenarioStepChoice choice) {
        boolean isCorrect = choice.isCorrect();
        String explanation = choice.getExplanation();

        // Create custom dialog
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_feedback, null);

        // Find views
        FrameLayout iconBackground = dialogView.findViewById(R.id.iconBackground);
        View glowEffect = dialogView.findViewById(R.id.glowEffect);
        ImageView dialogIcon = dialogView.findViewById(R.id.dialogIcon);
        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        TextView dialogSubtitle = dialogView.findViewById(R.id.dialogSubtitle);
        TextView dialogMessage = dialogView.findViewById(R.id.dialogMessage);
        Button dialogContinueButton = dialogView.findViewById(R.id.dialogContinueButton);
        View divider = dialogView.findViewById(R.id.dialogDivider);

        // Set content based on correctness
        if (isCorrect) {
            dialogTitle.setText("✓ Good Decision!");
            dialogTitle.setTextColor(getResources().getColor(R.color.success));
            dialogSubtitle.setText("Great choice!");
            iconBackground.setBackgroundResource(R.drawable.dialog_icon_bg_success);
            glowEffect.setBackgroundResource(R.drawable.dialog_success_glow);
            dialogIcon.setImageResource(R.drawable.ic_check_circle);
            divider.setBackgroundResource(R.drawable.dialog_divider);
            dialogContinueButton.setBackgroundResource(R.drawable.dialog_button_background);
        } else {
            dialogTitle.setText("✗ Poor Decision");
            dialogTitle.setTextColor(getResources().getColor(R.color.error));
            dialogSubtitle.setText("Let's learn from this");
            iconBackground.setBackgroundResource(R.drawable.dialog_icon_bg_error);
            glowEffect.setBackgroundResource(R.drawable.dialog_error_glow);
            dialogIcon.setImageResource(R.drawable.ic_error_circle);
            divider.setBackgroundResource(R.drawable.dialog_divider_error);
            dialogContinueButton.setBackgroundResource(R.drawable.dialog_button_error);
        }

        dialogMessage.setText(explanation);

        // Set button click listener
        dialogContinueButton.setOnClickListener(v -> {
            scenarioEngine.selectChoice(choice.getId());
        });

        builder.setView(dialogView);
        builder.setCancelable(false);

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        // Add entrance animation for the whole dialog
        android.view.animation.Animation scaleIn = android.view.animation.AnimationUtils.loadAnimation(
                this, R.anim.dialog_entrance);
        dialogView.startAnimation(scaleIn);

        // Add icon entrance animation with delay
        iconBackground.postDelayed(() -> {
            android.view.animation.Animation iconAnim = android.view.animation.AnimationUtils.loadAnimation(
                    this, R.anim.dialog_icon_entrance);
            iconBackground.startAnimation(iconAnim);
        }, 100);

        // Add glow pulse animation
        glowEffect.postDelayed(() -> {
            android.view.animation.Animation glowAnim = android.view.animation.AnimationUtils.loadAnimation(
                    this, R.anim.dialog_glow_pulse);
            glowEffect.startAnimation(glowAnim);
        }, 200);
    }

    private void updateConfirmButton() {
        if (confirmSuppliesButton != null) {
            confirmSuppliesButton.setEnabled(selectedSupplies.size() > 0 && selectedSupplies.size() <= scenario.getMaxSuppliesAllowed());
        }

        // Update supplies count display
        if (suppliesCountTextView != null) {
            suppliesCountTextView.setText("Selected: " + selectedSupplies.size() + "/" + scenario.getMaxSuppliesAllowed());
        }

        // Update backpack status
        int totalWeight = selectedSupplies.stream().mapToInt(EmergencySupply::getWeight).sum();
        String backpackStatus;
        if (selectedSupplies.size() == 0) {
            backpackStatus = "Backpack Status: Empty";
        } else if (totalWeight <= 3) {
            backpackStatus = "Backpack Status: Light";
        } else if (totalWeight <= 6) {
            backpackStatus = "Backpack Status: Moderate";
        } else {
            backpackStatus = "Backpack Status: Heavy";
        }
        if (backpackStatusTextView != null) {
            backpackStatusTextView.setText(backpackStatus);
        }
    }

    private void confirmSupplies() {
        scenarioEngine.selectSupplies(selectedSupplies);
    }

    private void startCountdown(int seconds) {
        countdownTextView.setVisibility(View.VISIBLE);
        startScenarioButton.setVisibility(View.GONE);

        countdownTimer = new CountDownTimer(seconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                countdownTextView.setText("Scenario starting in: " + (millisUntilFinished / 1000 + 1));
            }

            @Override
            public void onFinish() {
                countdownTextView.setVisibility(View.GONE);
                startScenarioButton.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private void hideAllScreens() {
        warningScreen.setVisibility(View.GONE);
        situationScreen.setVisibility(View.GONE);
        suppliesScreen.setVisibility(View.GONE);
        evacuationScreen.setVisibility(View.GONE);
        conditionsScreen.setVisibility(View.GONE);
        consequencesScreen.setVisibility(View.GONE);
        feedbackScreen.setVisibility(View.GONE);
    }

    private void playSoundEffect(String soundUrl) {
        // Sound effects can be implemented here
        // For now, this is a placeholder
    }

    private void returnToDashboard() {
        finish();
    }

    private void loadLottieAnimation(LottieAnimationView animationView, String animationUrl) {
        if (animationView == null || animationUrl == null || animationUrl.isEmpty()) {
            return;
        }
        try {
            if (animationUrl.startsWith("http://") || animationUrl.startsWith("https://")) {
                animationView.setAnimationFromUrl(animationUrl);
            } else {
                // Lottie loads assets asynchronously and crashes the app on
                // missing files, so verify the asset exists first.
                try (java.io.InputStream ignored = getAssets().open(animationUrl)) {
                    // asset exists
                } catch (java.io.IOException e) {
                    return;
                }
                animationView.setAnimation(animationUrl);
            }
            animationView.playAnimation();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getIntFromMap(Map<String, Object> map, String key) {
        if (map == null || !map.containsKey(key) || map.get(key) == null) {
            return 0;
        }
        Object val = map.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        return 0;
    }

    private void saveScenarioAttempt(ScenarioEngine.ScenarioResult result) {
        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in. Attempt not saved.", Toast.LENGTH_SHORT).show();
            return;
        }

        scenarioAttemptRepository.getAttemptCount(currentUserId, scenario.getId(),
                new ScenarioAttemptRepository.CountCallback() {
                    @Override
                    public void onSuccess(int count) {
                        int attemptNumber = count + 1;

                        List<String> supplyIds = new ArrayList<>();
                        if (result.getSupplies() != null) {
                            for (EmergencySupply supply : result.getSupplies()) {
                                supplyIds.add(supply.getId());
                            }
                        }

                        ScenarioAttempt attempt = new ScenarioAttempt(
                                null,
                                currentUserId,
                                scenario.getId(),
                                scenario.getTitle(),
                                scenario.getType(),
                                new Date(),
                                result.isSurvived(),
                                result.getFinalHealth(),
                                result.getFinalTimeRemaining(),
                                result.getXpEarned(),
                                result.getCoinsEarned(),
                                result.getTotalScore(),
                                getIntFromMap(result.getScoreBreakdown(), "situationScore"),
                                getIntFromMap(result.getScoreBreakdown(), "suppliesScore"),
                                getIntFromMap(result.getScoreBreakdown(), "evacuationScore"),
                                getIntFromMap(result.getScoreBreakdown(), "adaptabilityScore"),
                                getIntFromMap(result.getScoreBreakdown(), "preparednessScore"),
                                result.getDecisions(),
                                supplyIds,
                                attemptNumber,
                                false
                        );

                        scenarioAttemptRepository.saveScenarioAttempt(attempt,
                                new ScenarioAttemptRepository.SaveCallback() {
                                    @Override
                                    public void onSuccess(String documentId) {
                                        updateRewards(result, documentId);
                                    }

                                    @Override
                                    public void onFailure(Exception e) {
                                        String errorMessage = "Failed to save attempt";
                                        if (e.getMessage() != null) {
                                            if (e.getMessage().contains("Permission denied")) {
                                                errorMessage = "Permission denied. Please check your account permissions.";
                                            } else if (e.getMessage().contains("network")) {
                                                errorMessage = "Network error. Please check your connection.";
                                            } else {
                                                errorMessage = "Failed to save attempt: " + e.getMessage();
                                            }
                                        }
                                        Toast.makeText(ImmersiveScenarioActivity.this,
                                                errorMessage,
                                                Toast.LENGTH_LONG).show();
                                    }
                                });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        String errorMessage = "Failed to get attempt count";
                        if (e.getMessage() != null) {
                            if (e.getMessage().contains("Permission denied")) {
                                errorMessage = "Permission denied. Please check your account permissions.";
                            } else if (e.getMessage().contains("network")) {
                                errorMessage = "Network error. Please check your connection.";
                            } else {
                                errorMessage = "Failed to get attempt count: " + e.getMessage();
                            }
                        }
                        Toast.makeText(ImmersiveScenarioActivity.this,
                                errorMessage,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateRewards(ScenarioEngine.ScenarioResult result, String attemptId) {
        if (currentUserId == null) {
            return;
        }

        userRepository.updateXP(currentUserId, result.getXpEarned(),
                    new UserRepositoryImpl.UserDataCallback() {
                        @Override
                        public void onSuccess(android.bignerdranch.learn2survive.domain.model.User user) {
                            checkAndAwardAchievements(result, user);
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            Toast.makeText(ImmersiveScenarioActivity.this,
                                    "Failed to update XP: " + errorMessage,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

            userRepository.updateCoins(currentUserId, result.getCoinsEarned(),
                    new UserRepositoryImpl.UserDataCallback() {
                        @Override
                        public void onSuccess(android.bignerdranch.learn2survive.domain.model.User user) {
                            userRepository.incrementScenarios(currentUserId,
                                    new UserRepositoryImpl.UserDataCallback() {
                                        @Override
                                        public void onSuccess(android.bignerdranch.learn2survive.domain.model.User user) {
                                            scenarioAttemptRepository.markRewardClaimed(attemptId,
                                                    new ScenarioAttemptRepository.SaveCallback() {
                                                        @Override
                                                        public void onSuccess(String documentId) {
                                                        }

                                                        @Override
                                                        public void onFailure(Exception e) {
                                                        }
                                                    });
                                        }

                                        @Override
                                        public void onFailure(String errorMessage) {
                                            Toast.makeText(ImmersiveScenarioActivity.this,
                                                    "Failed to update scenario count: " + errorMessage,
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            Toast.makeText(ImmersiveScenarioActivity.this,
                                    "Failed to update coins: " + errorMessage,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
    }

    private void checkAndAwardAchievements(ScenarioEngine.ScenarioResult result, android.bignerdranch.learn2survive.domain.model.User user) {
        List<String> achievementsToAward = new ArrayList<>();

        if (user.getAchievements() == null) {
            user.setAchievements(new ArrayList<>());
        }

        if (result.getTotalScore() >= 90 && !user.getAchievements().contains("first_perfect_scenario")) {
            achievementsToAward.add("first_perfect_scenario");
        }

        if (result.isSurvived() && !user.getAchievements().contains("first_survival")) {
            achievementsToAward.add("first_survival");
        }

        if (result.getTotalScore() >= 80 && !user.getAchievements().contains("scenario_master")) {
            achievementsToAward.add("scenario_master");
        }

        for (String achievementId : achievementsToAward) {
            userRepository.addAchievement(currentUserId, achievementId,
                    new UserRepositoryImpl.UserDataCallback() {
                        @Override
                        public void onSuccess(android.bignerdranch.learn2survive.domain.model.User user) {
                            Toast.makeText(ImmersiveScenarioActivity.this,
                                    "Achievement unlocked: " + achievementId,
                                    Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(String errorMessage) {
                            Toast.makeText(ImmersiveScenarioActivity.this,
                                    "Failed to award achievement: " + errorMessage,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up timers
        if (countdownTimer != null) {
            countdownTimer.cancel();
        }
        if (conditionsTimer != null) {
            conditionsTimer.cancel();
        }
    }
}
