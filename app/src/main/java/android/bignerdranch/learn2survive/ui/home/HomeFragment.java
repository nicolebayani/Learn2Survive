package android.bignerdranch.learn2survive.ui.home;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;

import android.bignerdranch.learn2survive.R;
import android.bignerdranch.learn2survive.data.repository.UserRepositoryImpl;
import android.bignerdranch.learn2survive.data.repository.ScenarioAttemptRepositoryImpl;
import android.bignerdranch.learn2survive.domain.model.User;
import android.bignerdranch.learn2survive.domain.model.ScenarioAttempt;
import android.bignerdranch.learn2survive.domain.repository.UserRepository;
import android.bignerdranch.learn2survive.domain.repository.ScenarioAttemptRepository;
import android.bignerdranch.learn2survive.ui.custom.StatCard;
import android.bignerdranch.learn2survive.ui.simulation.ImmersiveScenarioActivity;

public class HomeFragment extends Fragment {
    private TextView usernameText;
    private TextView levelBadge;
    private TextView coinsText;
    private TextView streakText;
    private ImageView userAvatar;
    private StatCard lessonsCompletedCard;
    private StatCard quizzesCompletedCard;
    private StatCard achievementsCard;
    private Button startScenarioButton;
    private TextView scenarioProgressText;
    private ProgressBar scenarioProgressBar;
    private TextView scenarioStatusText;

    // Disaster category cards
    private androidx.cardview.widget.CardView earthquakeCard;
    private androidx.cardview.widget.CardView typhoonCard;
    private androidx.cardview.widget.CardView floodCard;
    private androidx.cardview.widget.CardView fireCard;

    // Disaster icons
    private ImageView earthquakeIcon;
    private ImageView typhoonIcon;
    private ImageView floodIcon;
    private ImageView fireIcon;

    // Disaster progress bars
    private ProgressBar earthquakeProgressBar;
    private ProgressBar typhoonProgressBar;
    private ProgressBar floodProgressBar;
    private ProgressBar fireProgressBar;

    // Disaster progress text
    private TextView earthquakeProgressText;
    private TextView typhoonProgressText;
    private TextView floodProgressText;
    private TextView fireProgressText;

    // Quick access cards
    private androidx.cardview.widget.CardView learningCard;
    private androidx.cardview.widget.CardView gamesCard;
    
    private UserRepository userRepository;
    private ScenarioAttemptRepository scenarioAttemptRepository;
    private String currentUserId;

    // Scenario IDs
    private static final String[] SCENARIO_IDS = {
            "earthquake_first_60_seconds",
            "typhoon_safe_choice",
            "flood_rising_decisions",
            "fire_safe_way"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        setupViews(view);
        return view;
    }

    private void setupViews(View view) {
        userRepository = new UserRepositoryImpl();
        scenarioAttemptRepository = new ScenarioAttemptRepositoryImpl();
        currentUserId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;

        // Initialize user stats views
        usernameText = view.findViewById(R.id.username);
        levelBadge = view.findViewById(R.id.levelBadge);
        coinsText = view.findViewById(R.id.coinsText);
        streakText = view.findViewById(R.id.streakText);
        userAvatar = view.findViewById(R.id.userAvatar);

        // Initialize scenario views
        startScenarioButton = view.findViewById(R.id.startScenarioButton);
        scenarioProgressText = view.findViewById(R.id.scenarioProgressText);
        scenarioProgressBar = view.findViewById(R.id.scenarioProgressBar);
        scenarioStatusText = view.findViewById(R.id.scenarioStatusText);

        // Initialize disaster category cards
        earthquakeCard = view.findViewById(R.id.earthquakeCard);
        typhoonCard = view.findViewById(R.id.typhoonCard);
        floodCard = view.findViewById(R.id.floodCard);
        fireCard = view.findViewById(R.id.fireCard);

        // Initialize disaster icons
        earthquakeIcon = view.findViewById(R.id.earthquakeIcon);
        typhoonIcon = view.findViewById(R.id.typhoonIcon);
        floodIcon = view.findViewById(R.id.floodIcon);
        fireIcon = view.findViewById(R.id.fireIcon);

        // Initialize disaster progress bars
        earthquakeProgressBar = view.findViewById(R.id.earthquakeProgressBar);
        typhoonProgressBar = view.findViewById(R.id.typhoonProgressBar);
        floodProgressBar = view.findViewById(R.id.floodProgressBar);
        fireProgressBar = view.findViewById(R.id.fireProgressBar);

        // Initialize disaster progress text
        earthquakeProgressText = view.findViewById(R.id.earthquakeProgressText);
        typhoonProgressText = view.findViewById(R.id.typhoonProgressText);
        floodProgressText = view.findViewById(R.id.floodProgressText);
        fireProgressText = view.findViewById(R.id.fireProgressText);

        // Initialize stat cards
        lessonsCompletedCard = view.findViewById(R.id.lessonsCompletedCard);
        quizzesCompletedCard = view.findViewById(R.id.quizzesCompletedCard);
        achievementsCard = view.findViewById(R.id.achievementsCard);

        // Enable game mode for badges card with animations
        achievementsCard.enableGameMode(true);
        achievementsCard.playEntranceAnimation();

        // Initialize quick access cards
        learningCard = view.findViewById(R.id.learningCard);
        gamesCard = view.findViewById(R.id.gamesCard);

        // Setup click listeners
        setupScenarioNavigation();
        setupDisasterCategoryNavigation();
        setupQuickAccessNavigation();
        setupInteractiveAnimations();

        // Load user data
        if (currentUserId != null) {
            loadUserData();
            updateDailyStreak();
        }

        // Update scenario progress
        updateScenarioProgress();

        // Animate cards on load
        animateCardsOnLoad(view);
    }

    private void setupScenarioNavigation() {
        startScenarioButton.setOnClickListener(v -> {
            launchScenario("earthquake_first_60_seconds");
        });
    }

    private void setupDisasterCategoryNavigation() {
        earthquakeCard.setOnClickListener(v -> {
            launchScenario("earthquake_first_60_seconds");
        });

        typhoonCard.setOnClickListener(v -> {
            launchScenario("typhoon_safe_choice");
        });

        floodCard.setOnClickListener(v -> {
            launchScenario("flood_rising_decisions");
        });

        fireCard.setOnClickListener(v -> {
            launchScenario("fire_safe_way");
        });
    }

    private void setupQuickAccessNavigation() {
        learningCard.setOnClickListener(v -> {
            // Navigate to LearningActivity
            Intent intent = new Intent(getContext(), android.bignerdranch.learn2survive.ui.learning.LearningActivity.class);
            startActivity(intent);
        });

        gamesCard.setOnClickListener(v -> {
            // Navigate to GamesListActivity
            Intent intent = new Intent(getContext(), android.bignerdranch.learn2survive.ui.games.GamesListActivity.class);
            startActivity(intent);
        });
    }

    private void setupInteractiveAnimations() {
        addPressAnimation(startScenarioButton);
        addPressAnimation(learningCard);
        addPressAnimation(gamesCard);
        addDisasterCardAnimation(earthquakeCard, earthquakeIcon);
        addDisasterCardAnimation(typhoonCard, typhoonIcon);
        addDisasterCardAnimation(floodCard, floodIcon);
        addDisasterCardAnimation(fireCard, fireIcon);
    }

    private void addDisasterCardAnimation(CardView card, ImageView icon) {
        card.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    card.animate()
                            .scaleX(0.95f)
                            .scaleY(0.95f)
                            .setDuration(100)
                            .start();
                    icon.animate()
                            .scaleX(1.2f)
                            .scaleY(1.2f)
                            .rotation(10f)
                            .setDuration(150)
                            .start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    card.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(200)
                            .setInterpolator(new OvershootInterpolator(1.5f))
                            .start();
                    icon.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .rotation(0f)
                            .setDuration(250)
                            .setInterpolator(new OvershootInterpolator(1.5f))
                            .start();
                    break;
            }
            return false;
        });
    }

    private void addPressAnimation(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case android.view.MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.97f)
                            .scaleY(0.97f)
                            .setDuration(120)
                            .start();
                    break;
                case android.view.MotionEvent.ACTION_UP:
                case android.view.MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(180)
                            .setInterpolator(new OvershootInterpolator(2f))
                            .start();
                    break;
            }
            return false;
        });
    }

    private void launchScenario(String scenarioId) {
        Intent intent = new Intent(getContext(), android.bignerdranch.learn2survive.ui.simulation.ImmersiveScenarioActivity.class);
        intent.putExtra(ImmersiveScenarioActivity.EXTRA_SCENARIO_ID, scenarioId);
        startActivity(intent);
    }

    private void updateScenarioProgress() {
        if (currentUserId == null) {
            setDefaultProgress();
            return;
        }

        final int[] completedCount = {0};
        final int[] loadedCount = {0};

        for (String scenarioId : SCENARIO_IDS) {
            scenarioAttemptRepository.getLatestAttempt(currentUserId, scenarioId,
                    new ScenarioAttemptRepository.LoadSingleCallback() {
                        @Override
                        public void onSuccess(ScenarioAttempt attempt) {
                            updateDisasterProgress(scenarioId, attempt);
                            if (attempt != null && attempt.isSurvived()) {
                                completedCount[0]++;
                            }
                            loadedCount[0]++;
                            if (loadedCount[0] == SCENARIO_IDS.length) {
                                updateOverallProgress(completedCount[0]);
                            }
                        }

                        @Override
                        public void onFailure(Exception e) {
                            updateDisasterProgress(scenarioId, null);
                            loadedCount[0]++;
                            if (loadedCount[0] == SCENARIO_IDS.length) {
                                updateOverallProgress(completedCount[0]);
                            }
                        }
                    });
        }
    }

    private void updateOverallProgress(int completedCount) {
        animateTextValue(scenarioProgressText, completedCount + "/4");
        scenarioProgressBar.setMax(100);
        animateProgress(scenarioProgressBar, (completedCount * 100) / 4);
    }

    private void setDefaultProgress() {
        scenarioProgressText.setText("0/4");
        scenarioProgressBar.setMax(100);
        scenarioProgressBar.setProgress(0);
        earthquakeProgressBar.setMax(100);
        earthquakeProgressBar.setProgress(0);
        typhoonProgressBar.setMax(100);
        typhoonProgressBar.setProgress(0);
        floodProgressBar.setMax(100);
        floodProgressBar.setProgress(0);
        fireProgressBar.setMax(100);
        fireProgressBar.setProgress(0);
        earthquakeProgressText.setText("Not Started");
        earthquakeProgressText.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        typhoonProgressText.setText("Not Started");
        typhoonProgressText.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        floodProgressText.setText("Not Started");
        floodProgressText.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        fireProgressText.setText("Not Started");
        fireProgressText.setTextColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
    }

    private void updateDisasterProgress(String scenarioId, ScenarioAttempt attempt) {
        int progress = 0;
        String status = "Not Started";
        int statusColor = R.color.text_secondary;

        if (attempt != null && attempt.isSurvived()) {
            progress = 100;
            status = "Completed";
            statusColor = R.color.success;
        } else if (attempt != null) {
            progress = 50;
            status = "Attempted";
            statusColor = R.color.warning;
        }

        ProgressBar progressBar = null;
        TextView progressText = null;
        ImageView icon = null;

        switch (scenarioId) {
            case "earthquake_first_60_seconds":
                progressBar = earthquakeProgressBar;
                progressText = earthquakeProgressText;
                icon = earthquakeIcon;
                break;
            case "typhoon_safe_choice":
                progressBar = typhoonProgressBar;
                progressText = typhoonProgressText;
                icon = typhoonIcon;
                break;
            case "flood_rising_decisions":
                progressBar = floodProgressBar;
                progressText = floodProgressText;
                icon = floodIcon;
                break;
            case "fire_safe_way":
                progressBar = fireProgressBar;
                progressText = fireProgressText;
                icon = fireIcon;
                break;
        }

        if (progressBar != null) {
            progressBar.setMax(100);
            animateProgress(progressBar, progress);
        }
        if (progressText != null) {
            animateTextValue(progressText, status);
            progressText.setTextColor(ContextCompat.getColor(getContext(), statusColor));
        }
        if (icon != null && progress > 0) {
            animateIconBounce(icon);
        }
    }

    private void animateIconBounce(ImageView icon) {
        android.view.animation.Animation bounceAnim =
                android.view.animation.AnimationUtils.loadAnimation(
                        getContext(),
                        R.anim.disaster_icon_bounce);
        icon.startAnimation(bounceAnim);
    }

    private void animateProgress(ProgressBar progressBar, int targetProgress) {
        ObjectAnimator animator = ObjectAnimator.ofInt(progressBar, "progress", targetProgress);
        animator.setDuration(650);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.start();
    }

    private void animateTextValue(TextView textView, String value) {
        textView.animate().alpha(0f).setDuration(120).withEndAction(() -> {
            textView.setText(value);
            textView.setAlpha(0f);
            textView.animate().alpha(1f).setDuration(220).start();
        }).start();
    }

    private void loadUserData() {
        userRepository.getUserData(currentUserId, new UserRepository.UserDataCallback() {
            @Override
            public void onSuccess(User user) {
                updateUIWithUserData(user);
            }
            
            @Override
            public void onFailure(String errorMessage) {
                // Handle error
            }
        });
    }
    
    private void updateUIWithUserData(User user) {
        if (getContext() == null) return;

        // Update coins and streak
        coinsText.setText(String.valueOf(user.getCoins()));
        streakText.setText(String.valueOf(user.getDailyStreak()));

        // Update avatar
        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
            Glide.with(this)
                    .load(user.getProfileImageUrl())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .into(userAvatar);
        }

        // Update stat cards with animation
        lessonsCompletedCard.animateValue(0, user.getCompletedLessons());
        quizzesCompletedCard.animateValue(0, user.getCompletedQuizzes());
        achievementsCard.animateValue(0, user.getAchievements() != null ? user.getAchievements().size() : 0);
    }
    
    private void updateDailyStreak() {
        userRepository.updateStreak(currentUserId, new UserRepository.UserDataCallback() {
            @Override
            public void onSuccess(User user) {
                animateTextValue(streakText, user.getDailyStreak() + " Day Streak");
            }
            
            @Override
            public void onFailure(String errorMessage) {
                // Handle error
            }
        });
    }

    private void animateCardsOnLoad(View view) {
        View[] cards = {
                view.findViewById(R.id.userStatsCard),
                view.findViewById(R.id.scenarioCard),
                view.findViewById(R.id.earthquakeCard),
                view.findViewById(R.id.typhoonCard),
                view.findViewById(R.id.floodCard),
                view.findViewById(R.id.fireCard),
                view.findViewById(R.id.quickAccessRow),
                view.findViewById(R.id.statsRow)
        };

        for (int i = 0; i < cards.length; i++) {
            if (cards[i] != null) {
                cards[i].setAlpha(0f);
                cards[i].setTranslationY(50f);

                final View card = cards[i];
                final int index = i;
                card.postDelayed(() -> {
                    // Use entrance animation for disaster cards
                    if (index >= 2 && index <= 5) {
                        card.setAlpha(1f);
                        card.setTranslationY(0f);
                        android.view.animation.Animation entranceAnim =
                                android.view.animation.AnimationUtils.loadAnimation(
                                        getContext(),
                                        R.anim.disaster_card_entrance);
                        card.startAnimation(entranceAnim);
                    } else {
                        ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(card, "alpha", 0f, 1f);
                        ObjectAnimator translationAnimator = ObjectAnimator.ofFloat(card, "translationY", 50f, 0f);

                        alphaAnimator.setDuration(500);
                        translationAnimator.setDuration(500);

                        alphaAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
                        translationAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

                        alphaAnimator.start();
                        translationAnimator.start();
                    }
                }, i * 100);
            }
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        if (currentUserId != null) {
            loadUserData();
            updateScenarioProgress();
        }
    }
}
