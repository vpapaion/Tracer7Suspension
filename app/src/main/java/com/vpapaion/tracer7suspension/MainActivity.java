package com.vpapaion.tracer7suspension;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BLUE = Color.rgb(21, 85, 216);
    private static final int BLUE_DARK = Color.rgb(11, 45, 120);
    private static final int INK = Color.rgb(21, 23, 26);
    private static final int MUTED = Color.rgb(92, 100, 112);
    private static final int SURFACE = Color.rgb(244, 246, 250);
    private static final int BORDER = Color.rgb(217, 222, 231);
    private static final int WARNING_BG = Color.rgb(255, 247, 226);
    private static final int WARNING_INK = Color.rgb(101, 68, 0);

    private SharedPreferences preferences;
    private List<SettingPage> pages;
    private int currentPage = 0;
    private FrameLayout pageHost;
    private LinearLayout dots;
    private TextView pageCounter;
    private Button previousButton;
    private Button nextButton;
    private SeekBar currentSeekBar;
    private float touchDownX;
    private float touchDownY;
    private boolean touchStartedOnSeekBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BLUE_DARK);
        getWindow().setNavigationBarColor(INK);
        preferences = getSharedPreferences("suspension_settings", MODE_PRIVATE);
        pages = Arrays.asList(
                new SettingPage(
                        "FRONT FORK",
                        "Rebound damping",
                        "Clicks out from the fully increased position",
                        R.drawable.manual_front,
                        new Rect(26, 534, 439, 800),
                        "Front-fork rebound damping adjuster",
                        "front_rebound",
                        0,
                        18,
                        6,
                        1,
                        SettingKind.REBOUND,
                        "HARD  0",
                        "18  SOFT",
                        "Turn the adjuster in direction (a) until it stops gently. Then turn it in direction (b), counting the clicks to the saved value.\n\nDirection (a) increases rebound damping. Direction (b) decreases rebound damping.",
                        "The 0-click and 1-click positions may feel the same. Clicks beyond the stated range are ineffective and may damage the suspension."
                ),
                new SettingPage(
                        "REAR SHOCK",
                        "Spring preload",
                        "Numbered preload position",
                        R.drawable.manual_rear,
                        new Rect(486, 35, 893, 299),
                        "Rear shock spring-preload adjuster",
                        "rear_preload",
                        1,
                        24,
                        11,
                        1,
                        SettingKind.PRELOAD,
                        "SOFT  1",
                        "24  HARD",
                        "Turn the adjuster in direction (b) until it stops gently. Then turn it in direction (a), counting the clicks to the saved position.\n\nDirection (a) increases spring preload. Direction (b) decreases spring preload.",
                        "The adjuster may click beyond the stated positions, but those adjustments are ineffective and may damage the suspension."
                ),
                new SettingPage(
                        "REAR SHOCK",
                        "Rebound damping",
                        "Clicks out from the fully increased position",
                        R.drawable.manual_rear,
                        new Rect(921, 214, 1327, 476),
                        "Rear shock rebound-damping adjuster",
                        "rear_rebound",
                        0,
                        21,
                        6,
                        1,
                        SettingKind.REBOUND,
                        "HARD  0",
                        "21  SOFT",
                        "Turn the adjuster in direction (a) until it stops gently. Then turn it in direction (b), counting the clicks to the saved value.\n\nDirection (a) increases rebound damping. Direction (b) decreases rebound damping.",
                        "The adjuster may turn beyond the stated range, but those adjustments are ineffective and may damage the suspension."
                ),
                new SettingPage(
                        "TIRES",
                        "Front tire pressure",
                        "Cold pressure · same for 1 or 2 persons",
                        R.drawable.manual_tires,
                        new Rect(438, 115, 830, 247),
                        "Owner-manual front cold-tire pressure",
                        "front_tire_pressure_kpa",
                        150,
                        350,
                        225,
                        5,
                        SettingKind.TIRE_PRESSURE,
                        "1.50 bar",
                        "3.50 bar",
                        "Check the pressure before each ride and adjust it before riding. Measure with the tire cold, meaning the tire temperature equals the ambient temperature.\n\nFor both 1 and 2 persons, the supplied manual specifies 225 kPa (2.25 bar / 33 psi) for the front tire.",
                        "Improper tire pressure can cause loss of control, serious injury, or death. The slider is only for recording a measurement; its endpoints are not approved riding pressures."
                ),
                new SettingPage(
                        "TIRES",
                        "Rear tire pressure",
                        "Cold pressure · same for 1 or 2 persons",
                        R.drawable.manual_tires,
                        new Rect(438, 115, 830, 310),
                        "Owner-manual rear cold-tire pressure",
                        "rear_tire_pressure_kpa",
                        150,
                        350,
                        250,
                        5,
                        SettingKind.TIRE_PRESSURE,
                        "1.50 bar",
                        "3.50 bar",
                        "Check the pressure before each ride and adjust it before riding. Measure with the tire cold, meaning the tire temperature equals the ambient temperature.\n\nFor both 1 and 2 persons, the supplied manual specifies 250 kPa (2.50 bar / 36 psi) for the rear tire.",
                        "Improper tire pressure can cause loss of control, serious injury, or death. The slider is only for recording a measurement; its endpoints are not approved riding pressures."
                )
        );

        LinearLayout root = buildShell();
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((view, windowInsets) -> {
                Insets bars = windowInsets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return windowInsets;
            });
        }
        setContentView(root);

        int savedPage = clamp(preferences.getInt("last_page", 0), 0, pages.size() - 1);
        showPage(savedPage, false, 0);
    }

    private LinearLayout buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(SURFACE);
        root.setFitsSystemWindows(true);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(18), dp(13), dp(18), dp(11));
        header.setBackgroundColor(INK);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView brand = makeText("TRACER 7", 23, Color.WHITE, Typeface.BOLD);
        brand.setLetterSpacing(0.08f);
        header.addView(brand);

        TextView subtitle = makeText("SUSPENSION & TIRE SETTINGS", 11, Color.rgb(180, 199, 240), Typeface.BOLD);
        subtitle.setLetterSpacing(0.18f);
        header.addView(subtitle);

        LinearLayout progressRow = new LinearLayout(this);
        progressRow.setOrientation(LinearLayout.HORIZONTAL);
        progressRow.setGravity(Gravity.CENTER_VERTICAL);
        progressRow.setPadding(dp(18), dp(9), dp(18), dp(7));
        root.addView(progressRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER_VERTICAL);
        progressRow.addView(dots, new LinearLayout.LayoutParams(0, dp(18), 1f));

        pageCounter = makeText("1 / 5", 12, MUTED, Typeface.BOLD);
        progressRow.addView(pageCounter);

        pageHost = new FrameLayout(this);
        root.addView(pageHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));

        LinearLayout navigation = new LinearLayout(this);
        navigation.setOrientation(LinearLayout.HORIZONTAL);
        navigation.setGravity(Gravity.CENTER_VERTICAL);
        navigation.setPadding(dp(10), dp(7), dp(10), dp(9));
        navigation.setBackgroundColor(Color.WHITE);
        root.addView(navigation, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        previousButton = makeNavButton("‹  PREVIOUS");
        previousButton.setOnClickListener(view -> showPage(currentPage - 1, true, -1));
        navigation.addView(previousButton, new LinearLayout.LayoutParams(dp(112), dp(44)));

        TextView swipeHint = makeText("SWIPE  ↔", 11, MUTED, Typeface.BOLD);
        swipeHint.setGravity(Gravity.CENTER);
        navigation.addView(swipeHint, new LinearLayout.LayoutParams(0, dp(44), 1f));

        nextButton = makeNavButton("NEXT  ›");
        nextButton.setOnClickListener(view -> showPage(currentPage + 1, true, 1));
        navigation.addView(nextButton, new LinearLayout.LayoutParams(dp(112), dp(44)));

        return root;
    }

    private void showPage(int requestedPage, boolean animate, int direction) {
        if (requestedPage < 0 || requestedPage >= pages.size()) {
            return;
        }
        currentPage = requestedPage;
        preferences.edit().putInt("last_page", currentPage).apply();

        View page = buildPage(pages.get(currentPage));
        pageHost.removeAllViews();
        pageHost.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        if (animate) {
            page.setAlpha(0.35f);
            page.setTranslationX(direction * dp(28));
            page.animate().alpha(1f).translationX(0f).setDuration(180).start();
        }

        pageCounter.setText((currentPage + 1) + " / " + pages.size());
        previousButton.setEnabled(currentPage > 0);
        previousButton.setAlpha(currentPage > 0 ? 1f : 0.35f);
        nextButton.setEnabled(currentPage < pages.size() - 1);
        nextButton.setAlpha(currentPage < pages.size() - 1 ? 1f : 0.35f);
        updateDots();
    }

    private View buildPage(SettingPage spec) {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        scrollView.setClipToPadding(false);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(4), dp(16), dp(24));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView section = makeText(spec.section, 12, BLUE, Typeface.BOLD);
        section.setLetterSpacing(0.12f);
        content.addView(section);

        TextView title = makeText(spec.title, 28, INK, Typeface.BOLD);
        title.setPadding(0, dp(1), 0, 0);
        content.addView(title);

        TextView subtitle = makeText(spec.subtitle, 14, MUTED, Typeface.NORMAL);
        subtitle.setPadding(0, 0, 0, dp(12));
        content.addView(subtitle);

        CroppedImageView image = new CroppedImageView(this);
        image.setImageAndCrop(spec.imageResource, spec.crop);
        image.setContentDescription(spec.imageDescription);
        image.setBackground(rounded(Color.WHITE, 12, BORDER, 1));
        image.setPadding(dp(5), dp(5), dp(5), dp(5));
        content.addView(image, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout settingCard = card(Color.WHITE, BORDER);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, dp(13), 0, 0);
        content.addView(settingCard, cardParams);

        TextView savedLabel = makeText("SAVED CURRENT SETTING", 11, MUTED, Typeface.BOLD);
        savedLabel.setLetterSpacing(0.1f);
        settingCard.addView(savedLabel);

        TextView currentValue = makeText("", 35, BLUE_DARK, Typeface.BOLD);
        currentValue.setPadding(0, dp(2), 0, 0);
        settingCard.addView(currentValue);

        TextView state = makeText("", 12, BLUE, Typeface.BOLD);
        state.setPadding(0, 0, 0, dp(4));
        settingCard.addView(state);

        TextView range = makeText(spec.rangeText(), 13, MUTED, Typeface.NORMAL);
        range.setPadding(0, 0, 0, dp(6));
        settingCard.addView(range);

        SeekBar seekBar = new SeekBar(this);
        currentSeekBar = seekBar;
        seekBar.setMax((spec.maximum - spec.minimum) / spec.step);
        seekBar.setProgressTintList(ColorStateList.valueOf(BLUE));
        seekBar.setThumbTintList(ColorStateList.valueOf(BLUE_DARK));
        seekBar.setContentDescription("Saved " + spec.title + " setting");
        settingCard.addView(seekBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(44)
        ));

        LinearLayout ends = new LinearLayout(this);
        ends.setOrientation(LinearLayout.HORIZONTAL);
        settingCard.addView(ends, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        TextView lowEnd = makeText(spec.lowEnd, 11, MUTED, Typeface.BOLD);
        ends.addView(lowEnd, new LinearLayout.LayoutParams(0, dp(24), 1f));
        TextView highEnd = makeText(spec.highEnd, 11, MUTED, Typeface.BOLD);
        highEnd.setGravity(Gravity.END);
        ends.addView(highEnd, new LinearLayout.LayoutParams(0, dp(24), 1f));

        LinearLayout adjustButtons = new LinearLayout(this);
        adjustButtons.setOrientation(LinearLayout.HORIZONTAL);
        adjustButtons.setGravity(Gravity.CENTER_VERTICAL);
        settingCard.addView(adjustButtons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        Button minus = makeStepButton("−");
        adjustButtons.addView(minus, new LinearLayout.LayoutParams(dp(62), dp(46)));
        TextView autoSave = makeText("SAVED AUTOMATICALLY", 10, MUTED, Typeface.BOLD);
        autoSave.setGravity(Gravity.CENTER);
        adjustButtons.addView(autoSave, new LinearLayout.LayoutParams(0, dp(46), 1f));
        Button plus = makeStepButton("+");
        adjustButtons.addView(plus, new LinearLayout.LayoutParams(dp(62), dp(46)));

        int savedValue = spec.normalizeValue(clamp(
                preferences.getInt(spec.preferenceKey, spec.standard),
                spec.minimum,
                spec.maximum
        ));
        seekBar.setProgress((savedValue - spec.minimum) / spec.step);
        updateSettingText(spec, savedValue, currentValue, state);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int value = spec.minimum + progress * spec.step;
                preferences.edit().putInt(spec.preferenceKey, value).apply();
                updateSettingText(spec, value, currentValue, state);
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        minus.setOnClickListener(view -> seekBar.setProgress(Math.max(0, seekBar.getProgress() - 1)));
        plus.setOnClickListener(view -> seekBar.setProgress(Math.min(seekBar.getMax(), seekBar.getProgress() + 1)));

        LinearLayout instructionsCard = card(Color.WHITE, BORDER);
        LinearLayout.LayoutParams instructionsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        instructionsParams.setMargins(0, dp(12), 0, 0);
        content.addView(instructionsCard, instructionsParams);
        TextView instructionsTitle = makeText("HOW TO ADJUST", 12, INK, Typeface.BOLD);
        instructionsTitle.setLetterSpacing(0.09f);
        instructionsCard.addView(instructionsTitle);
        TextView instructions = makeText(spec.instructions, 15, INK, Typeface.NORMAL);
        instructions.setLineSpacing(dp(2), 1f);
        instructions.setPadding(0, dp(8), 0, 0);
        instructionsCard.addView(instructions);

        LinearLayout warningCard = card(WARNING_BG, Color.rgb(242, 205, 112));
        LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        warningParams.setMargins(0, dp(12), 0, 0);
        content.addView(warningCard, warningParams);
        TextView warningTitle = makeText("IMPORTANT", 12, WARNING_INK, Typeface.BOLD);
        warningCard.addView(warningTitle);
        TextView warning = makeText(
                spec.warningText(),
                14,
                WARNING_INK,
                Typeface.NORMAL
        );
        warning.setPadding(0, dp(5), 0, 0);
        warning.setLineSpacing(dp(2), 1f);
        warningCard.addView(warning);

        TextView modelNote = makeText(
                "Check that these manual values match your exact Tracer 7 model and year before adjusting.",
                12,
                MUTED,
                Typeface.NORMAL
        );
        modelNote.setGravity(Gravity.CENTER);
        modelNote.setPadding(dp(8), dp(14), dp(8), 0);
        content.addView(modelNote);

        return scrollView;
    }

    private void updateSettingText(SettingPage spec, int value, TextView valueText, TextView stateText) {
        valueText.setText(spec.valueText(value));
        stateText.setText(spec.stateText(value));
    }

    private void updateDots() {
        dots.removeAllViews();
        for (int i = 0; i < pages.size(); i++) {
            View dot = new View(this);
            int size = i == currentPage ? dp(22) : dp(8);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.RECTANGLE);
            shape.setCornerRadius(dp(8));
            shape.setColor(i == currentPage ? BLUE : Color.rgb(190, 196, 207));
            dot.setBackground(shape);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, dp(8));
            params.setMargins(0, 0, dp(7), 0);
            dots.addView(dot, params);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touchDownX = event.getRawX();
                touchDownY = event.getRawY();
                touchStartedOnSeekBar = isInside(event.getRawX(), event.getRawY(), currentSeekBar);
                break;
            case MotionEvent.ACTION_UP:
                if (!touchStartedOnSeekBar) {
                    float deltaX = event.getRawX() - touchDownX;
                    float deltaY = event.getRawY() - touchDownY;
                    if (Math.abs(deltaX) >= dp(72) && Math.abs(deltaX) > Math.abs(deltaY) * 1.25f) {
                        if (deltaX < 0 && currentPage < pages.size() - 1) {
                            showPage(currentPage + 1, true, 1);
                            return true;
                        }
                        if (deltaX > 0 && currentPage > 0) {
                            showPage(currentPage - 1, true, -1);
                            return true;
                        }
                    }
                }
                break;
            default:
                break;
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean isInside(float rawX, float rawY, View view) {
        if (view == null || !view.isShown()) {
            return false;
        }
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        return rawX >= location[0]
                && rawX <= location[0] + view.getWidth()
                && rawY >= location[1]
                && rawY <= location[1] + view.getHeight();
    }

    private LinearLayout card(int backgroundColor, int borderColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(14), dp(15), dp(14));
        card.setBackground(rounded(backgroundColor, 13, borderColor, 1));
        return card;
    }

    private TextView makeText(String value, float textSize, int color, int style) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(textSize);
        text.setTextColor(color);
        text.setTypeface(Typeface.create("sans", style));
        return text;
    }

    private Button makeNavButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(11);
        button.setTextColor(Color.WHITE);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setBackground(rounded(BLUE, 10, BLUE, 0));
        return button;
    }

    private Button makeStepButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(25);
        button.setTextColor(BLUE_DARK);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setPadding(0, 0, 0, 0);
        button.setBackground(rounded(Color.rgb(232, 238, 251), 10, Color.rgb(184, 199, 234), 1));
        return button;
    }

    private GradientDrawable rounded(int fillColor, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static class SettingPage {
        final String section;
        final String title;
        final String subtitle;
        final int imageResource;
        final Rect crop;
        final String imageDescription;
        final String preferenceKey;
        final int minimum;
        final int maximum;
        final int standard;
        final int step;
        final SettingKind kind;
        final String lowEnd;
        final String highEnd;
        final String instructions;
        final String warning;

        SettingPage(
                String section,
                String title,
                String subtitle,
                int imageResource,
                Rect crop,
                String imageDescription,
                String preferenceKey,
                int minimum,
                int maximum,
                int standard,
                int step,
                SettingKind kind,
                String lowEnd,
                String highEnd,
                String instructions,
                String warning
        ) {
            this.section = section;
            this.title = title;
            this.subtitle = subtitle;
            this.imageResource = imageResource;
            this.crop = crop;
            this.imageDescription = imageDescription;
            this.preferenceKey = preferenceKey;
            this.minimum = minimum;
            this.maximum = maximum;
            this.standard = standard;
            this.step = step;
            this.kind = kind;
            this.lowEnd = lowEnd;
            this.highEnd = highEnd;
            this.instructions = instructions;
            this.warning = warning;
        }

        String rangeText() {
            if (kind == SettingKind.REBOUND) {
                return "Valid range: 0–" + maximum + " clicks  •  Standard: " + standard;
            }
            if (kind == SettingKind.TIRE_PRESSURE) {
                return "Recording range: " + barText(minimum) + "–" + barText(maximum)
                        + "\nYamaha cold setting: " + barText(standard)
                        + " (" + psi(standard) + " psi)";
            }
            return "Valid positions: " + minimum + "–" + maximum + "  •  Standard: " + standard;
        }

        String valueText(int value) {
            if (kind == SettingKind.REBOUND) {
                return value + (value == 1 ? " click out" : " clicks out");
            }
            if (kind == SettingKind.TIRE_PRESSURE) {
                return barText(value);
            }
            return "Position " + value;
        }

        String stateText(int value) {
            if (kind == SettingKind.TIRE_PRESSURE) {
                String units = value + " kPa  •  " + psi(value) + " psi";
                if (value == standard) {
                    return units + "  •  RECOMMENDED COLD";
                }
                return units + (value < standard ? "  •  BELOW RECOMMENDED" : "  •  ABOVE RECOMMENDED");
            }
            if (value == standard) {
                return "STANDARD";
            }
            if (kind == SettingKind.REBOUND) {
                if (value == 0) {
                    return "MAXIMUM DAMPING • HARD";
                }
                if (value == maximum) {
                    return "MINIMUM DAMPING • SOFT";
                }
                return value < standard ? "FIRMER THAN STANDARD" : "SOFTER THAN STANDARD";
            }
            if (value == minimum) {
                return "MINIMUM PRELOAD • SOFT";
            }
            if (value == maximum) {
                return "MAXIMUM PRELOAD • HARD";
            }
            return value < standard ? "SOFTER THAN STANDARD" : "HARDER THAN STANDARD";
        }

        int normalizeValue(int value) {
            return minimum + Math.round((value - minimum) / (float) step) * step;
        }

        String warningText() {
            if (kind == SettingKind.TIRE_PRESSURE) {
                return warning + " Maximum vehicle load is 177 kg, including rider, passenger, cargo, and accessories.";
            }
            return "Do not force the adjuster beyond its minimum or maximum setting. " + warning;
        }

        private static String barText(int kpa) {
            return String.format(Locale.US, "%.2f bar", kpa / 100f);
        }

        private static int psi(int kpa) {
            return Math.round(kpa / 6.894757f);
        }
    }

    private enum SettingKind {
        REBOUND,
        PRELOAD,
        TIRE_PRESSURE
    }

    private static class CroppedImageView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private Bitmap bitmap;
        private Rect source = new Rect();

        CroppedImageView(Context context) {
            super(context);
        }

        void setImageAndCrop(int resource, Rect crop) {
            bitmap = BitmapFactory.decodeResource(getResources(), resource);
            if (bitmap == null) {
                source.setEmpty();
            } else {
                source.set(
                        Math.max(0, crop.left),
                        Math.max(0, crop.top),
                        Math.min(bitmap.getWidth(), crop.right),
                        Math.min(bitmap.getHeight(), crop.bottom)
                );
            }
            requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) {
                width = source.width();
            }
            int drawableWidth = Math.max(1, width - getPaddingLeft() - getPaddingRight());
            float ratio = source.width() > 0 ? (float) source.height() / source.width() : 0.62f;
            int wantedHeight = Math.round(drawableWidth * ratio) + getPaddingTop() + getPaddingBottom();
            int maximumHeight = Math.round(270 * getResources().getDisplayMetrics().density);
            int height = Math.min(wantedHeight, maximumHeight);
            setMeasuredDimension(resolveSize(width, widthMeasureSpec), resolveSize(height, heightMeasureSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (bitmap == null || source.isEmpty()) {
                return;
            }
            RectF destination = new RectF(
                    getPaddingLeft(),
                    getPaddingTop(),
                    getWidth() - getPaddingRight(),
                    getHeight() - getPaddingBottom()
            );
            canvas.drawBitmap(bitmap, source, destination, paint);
        }
    }
}
