package android.bignerdranch.learn2survive.ui.custom;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import android.bignerdranch.learn2survive.R;

public class StatCard extends CardView {
    private ImageView iconView;
    private TextView titleView;
    private TextView valueView;
    private FrameLayout container;
    private FrameLayout iconContainer;
    private View glowEffect;
    private View shineEffect;
    private View iconBackground;
    private View topLeftAccent;
    private View topRightAccent;
    private boolean isAnimated = false;
    private boolean isGameMode = false;

    public StatCard(Context context) {
        super(context);
        init(context, null);
    }

    public StatCard(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public StatCard(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        LayoutInflater.from(context).inflate(R.layout.custom_stat_card, this, true);

        iconView = findViewById(R.id.statIcon);
        titleView = findViewById(R.id.statTitle);
        valueView = findViewById(R.id.statValue);
        container = findViewById(R.id.statContainer);
        iconContainer = findViewById(R.id.iconContainer);
        glowEffect = findViewById(R.id.glowEffect);
        shineEffect = findViewById(R.id.shineEffect);
        iconBackground = findViewById(R.id.iconBackground);
        topLeftAccent = findViewById(R.id.topLeftAccent);
        topRightAccent = findViewById(R.id.topRightAccent);

        setCardElevation(8f);
        setRadius(16f);

        if (attrs != null) {
            TypedArray a = context.getTheme().obtainStyledAttributes(
                    attrs,
                    R.styleable.StatCard,
                    0, 0
            );

            try {
                String title = a.getString(R.styleable.StatCard_cardTitle);
                String value = a.getString(R.styleable.StatCard_value);
                int iconRes = a.getResourceId(R.styleable.StatCard_cardIcon, 0);
                int cardColor = a.getColor(R.styleable.StatCard_cardBackgroundColor,
                        ContextCompat.getColor(context, R.color.surface));

                if (title != null) setTitle(title);
                if (value != null) setValue(value);
                if (iconRes != 0) setIcon(iconRes);
                setCardColor(cardColor);
            } finally {
                a.recycle();
            }
        }

        // Enable click animation
        setClickable(true);
        setFocusable(true);
    }

    @Override
    public boolean performClick() {
        if (isGameMode) {
            animatePressEnhanced();
        } else {
            animatePress();
        }
        return super.performClick();
    }

    private void animatePress() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(this, "scaleX", 1f, 0.95f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(this, "scaleY", 1f, 0.95f);
        scaleX.setDuration(100);
        scaleY.setDuration(100);
        scaleX.start();
        scaleY.start();
        
        postDelayed(() -> {
            ObjectAnimator scaleBackX = ObjectAnimator.ofFloat(this, "scaleX", 0.95f, 1f);
            ObjectAnimator scaleBackY = ObjectAnimator.ofFloat(this, "scaleY", 0.95f, 1f);
            scaleBackX.setDuration(100);
            scaleBackY.setDuration(100);
            scaleBackX.start();
            scaleBackY.start();
        }, 100);
    }

    public void setTitle(String title) {
        titleView.setText(title);
    }

    public void setValue(String value) {
        valueView.setText(value);
        if (isGameMode) {
            playValuePopAnimation();
        }
    }

    public void setIcon(int iconRes) {
        iconView.setImageResource(iconRes);
    }

    public void setCardColor(int color) {
        if (!isGameMode) {
            GradientDrawable drawable = new GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadius(16f);
            container.setBackground(drawable);
        }
    }

    public void animateValue(int startValue, int endValue) {
        ValueAnimator animator = ValueAnimator.ofInt(startValue, endValue);
        animator.setDuration(1000);
        animator.addUpdateListener(animation -> {
            valueView.setText(String.valueOf(animation.getAnimatedValue()));
        });
        animator.start();
    }

    // Enable game-like animations for badges
    public void enableGameMode(boolean enable) {
        isGameMode = enable;
        if (enable) {
            glowEffect.setVisibility(View.VISIBLE);
            shineEffect.setVisibility(View.VISIBLE);
            topLeftAccent.setVisibility(View.VISIBLE);
            topRightAccent.setVisibility(View.VISIBLE);
            iconBackground.setBackgroundResource(R.drawable.badge_border_gradient);
            container.setBackgroundResource(R.drawable.badge_card_special_background);
            startContinuousAnimations();
        } else {
            glowEffect.setVisibility(View.GONE);
            shineEffect.setVisibility(View.GONE);
            topLeftAccent.setVisibility(View.GONE);
            topRightAccent.setVisibility(View.GONE);
            iconBackground.setBackgroundResource(R.drawable.icon_circle_background);
            container.setBackgroundResource(android.R.color.transparent);
            stopContinuousAnimations();
        }
    }

    // Start entrance animation
    public void playEntranceAnimation() {
        Animation entranceAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_entrance);
        startAnimation(entranceAnim);
    }

    // Play scale pop animation on value change
    public void playValuePopAnimation() {
        Animation popAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_scale_pop);
        valueView.startAnimation(popAnim);
    }

    // Start continuous animations (pulse, float, shine)
    private void startContinuousAnimations() {
        if (isAnimated) return;
        isAnimated = true;

        // Pulse animation on icon container
        Animation pulseAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_pulse);
        iconContainer.startAnimation(pulseAnim);

        // Float animation on the whole card
        Animation floatAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_float);
        startAnimation(floatAnim);

        // Shine animation on shine effect
        Animation shineAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_shine);
        shineEffect.startAnimation(shineAnim);

        // Rotate animation on corner accents
        Animation rotateAnim = AnimationUtils.loadAnimation(getContext(), R.anim.badge_rotate);
        topLeftAccent.startAnimation(rotateAnim);
        topRightAccent.startAnimation(rotateAnim);
    }

    // Stop continuous animations
    private void stopContinuousAnimations() {
        isAnimated = false;
        iconContainer.clearAnimation();
        clearAnimation();
        shineEffect.clearAnimation();
        topLeftAccent.clearAnimation();
        topRightAccent.clearAnimation();
    }

    // Enhanced press animation with bounce effect

    private void animatePressEnhanced() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(this, "scaleX", 1f, 0.92f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(this, "scaleY", 1f, 0.92f);
        scaleX.setDuration(120);
        scaleY.setDuration(120);
        scaleX.start();
        scaleY.start();

        postDelayed(() -> {
            ObjectAnimator scaleBackX = ObjectAnimator.ofFloat(this, "scaleX", 0.92f, 1.05f);
            ObjectAnimator scaleBackY = ObjectAnimator.ofFloat(this, "scaleY", 0.92f, 1.05f);
            scaleBackX.setDuration(100);
            scaleBackY.setDuration(100);
            scaleBackX.start();
            scaleBackY.start();

            postDelayed(() -> {
                ObjectAnimator finalScaleX = ObjectAnimator.ofFloat(this, "scaleX", 1.05f, 1f);
                ObjectAnimator finalScaleY = ObjectAnimator.ofFloat(this, "scaleY", 1.05f, 1f);
                finalScaleX.setDuration(80);
                finalScaleY.setDuration(80);
                finalScaleX.start();
                finalScaleY.start();
            }, 100);
        }, 120);
    }

    // Set badge rarity colors
    public void setBadgeRarity(String rarity) {
        int color;
        switch (rarity.toLowerCase()) {
            case "common":
                color = ContextCompat.getColor(getContext(), R.color.text_secondary);
                break;
            case "rare":
                color = ContextCompat.getColor(getContext(), R.color.info);
                break;
            case "epic":
                color = ContextCompat.getColor(getContext(), R.color.accent);
                break;
            case "legendary":
                color = ContextCompat.getColor(getContext(), R.color.warning);
                break;
            default:
                color = ContextCompat.getColor(getContext(), R.color.text_secondary);
        }
        iconBackground.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
    }
}
