package com.zmlworks.stripeflow;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SettingsActivity extends Activity {
    private static final String KEY_TAB = "tab";
    private static final int[] BLUR_PX = {
            0, 4, 8, 12, 16, 20, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256
    };
    private static final int[] FORCE_DP = {
            0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 200
    };

    private int tab;
    private TextView[] tabBtns;
    private View[] tabBars;
    private LinearLayout[] panels;
    private TextView touchHint;
    private int[] osCorners = new int[4];
    private boolean updating;

    private CheckBox setBright, readLux;
    private TextView brightValue, luxUnavailable;
    private SeekBar brightBar;

    private TextView widthALabel, widthBLabel;
    private LinearLayout colorDetail, autoColorPanel, specColorPanel, startHuePanel;
    private View colorASwatch, colorBSwatch;

    private LinearLayout dirRow, speedShapePanel, rotatePanel, rotDirRow, rotShapePanel, axisShapePanel;
    private CheckBox speedWobble, rotate, rotWobble, axisWobble;

    private CheckBox antiAlias, aaWhitePriority, edgeBlur, edgeForce, edgeCutout;
    private LinearLayout aaPanel, edgeBlurPanel, cornerScaleRow, cornerForceRow, cutoutWidthRow;
    private TextView osCornerHint, osCornerWarn;

    private CheckBox solidColor, solidSetBright, solidBrightOs;
    private TextView solidBrightValue;
    private SeekBar solidBrightBar;
    private LinearLayout solidPanel;
    private View solidSwatch;
    private SeekBar solidHBar, solidSBar, solidVBar, solidRBar, solidGBar, solidBBar;
    private TextView solidHVal, solidSVal, solidVVal, solidRVal, solidGVal, solidBVal;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        tab = state != null
                ? Prefs.clamp(state.getInt(KEY_TAB, Prefs.settingsTab(this)), 0, Prefs.TAB_COUNT - 1)
                : Prefs.settingsTab(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = text(getString(R.string.app_name), 22, Ui.TEXT);
        title.setPadding(0, 0, 0, 0);
        noEllipsize(title);
        root.addView(title);
        TextView sub = text(getString(R.string.app_subtitle), 13, Ui.DIM);
        sub.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 12));
        noEllipsize(sub);
        root.addView(sub);

        Button start = new Button(this);
        start.setText(R.string.start);
        start.setTextColor(0xFF111111);
        start.setTextSize(18);
        start.setAllCaps(false);
        start.setBackgroundColor(Ui.HI);
        start.setOnClickListener(v -> startActivity(new Intent(this, StripeActivity.class)));
        LinearLayout.LayoutParams startLp = lp();
        startLp.height = Ui.dp(this, 48);
        startLp.bottomMargin = Ui.dp(this, 12);
        root.addView(start, startLp);

        root.addView(tabBar(), lp());

        panels = new LinearLayout[Prefs.TAB_COUNT];
        panels[Prefs.TAB_BRIGHTNESS] = brightnessTab();
        panels[Prefs.TAB_COLOR] = colorTab();
        panels[Prefs.TAB_MOTION] = motionTab();
        panels[Prefs.TAB_EFFECTS] = effectsTab();
        panels[Prefs.TAB_SOLID] = solidTab();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        for (LinearLayout p : panels) body.addView(p, lp());
        touchHint = text("", 13, Ui.DIM);
        touchHint.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 8));
        noEllipsize(touchHint);
        body.addView(touchHint, lp());
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(scroll, scrollLp);

        setContentView(root);
        Ui.edgeToEdge(this, root, in -> {
            osCorners = DisplayCorners.radii(in);
            refreshOsCorner();
        });
        showTab(tab);
        refreshBright();
        refreshColor();
        refreshMotion();
        refreshEffects();
        refreshSolid();
        refreshTouchHint();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(KEY_TAB, tab);
    }

    void showTab(int i) {
        tab = Prefs.clamp(i, 0, Prefs.TAB_COUNT - 1);
        Prefs.setSettingsTab(this, tab);
        for (int n = 0; n < Prefs.TAB_COUNT; n++) {
            boolean on = n == tab;
            panels[n].setVisibility(on ? View.VISIBLE : View.GONE);
            tabBtns[n].setTextColor(on ? Ui.HI : Ui.DIM);
            tabBars[n].setBackgroundColor(on ? Ui.HI : 0);
        }
        if (tab == Prefs.TAB_EFFECTS) refreshOsCorner();
    }

    private LinearLayout tabBar() {
        String[] labels = {
                getString(R.string.tab_brightness),
                getString(R.string.tab_color),
                getString(R.string.tab_motion),
                getString(R.string.tab_effects),
                getString(R.string.tab_solid)
        };
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(0, 0, 0, Ui.dp(this, 8));
        tabBtns = new TextView[labels.length];
        tabBars = new View[labels.length];
        int underline = Ui.dp(this, 2);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView t = text(labels[i], 13, Ui.DIM);
            t.setGravity(Gravity.CENTER);
            t.setPadding(Ui.dp(this, 2), Ui.dp(this, 6), Ui.dp(this, 2), Ui.dp(this, 6));
            noEllipsize(t);
            t.setMaxLines(2);
            tabBtns[i] = t;
            View u = new View(this);
            tabBars[i] = u;
            cell.addView(t, lp());
            cell.addView(u, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, underline));
            cell.setOnClickListener(v -> showTab(idx));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            bar.addView(cell, cp);
        }
        return bar;
    }

    private LinearLayout brightnessTab() {
        LinearLayout col = panel();
        setBright = check(R.string.set_brightness, Prefs.setBrightness(this));
        col.addView(setBright, lp());

        brightValue = text("", 14, Ui.DIM);
        brightValue.setPadding(0, Ui.dp(this, 8), 0, 0);
        col.addView(brightValue);
        brightBar = seek(Scales.STEPS, 0);
        col.addView(brightBar, lp());
        brightBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (updating) return;
                if (readLux.isEnabled() && readLux.isChecked()) {
                    float m = Scales.ambientMultFromProgress(p);
                    if (fromUser) Prefs.setAmbientMult(SettingsActivity.this, m);
                    brightValue.setText(getString(R.string.ambient_mult_value, formatNum(m)));
                } else {
                    float b = p / (float) Scales.STEPS;
                    if (fromUser) Prefs.setBrightnessValue(SettingsActivity.this, b);
                    brightValue.setText(getString(R.string.brightness_value, Math.round(b * 100f)));
                }
            }
        });

        boolean hasLux = LightSensors.available(this);
        readLux = check(R.string.read_lux, Prefs.ambientBrightness(this) && hasLux);
        readLux.setEnabled(hasLux);
        col.addView(readLux, lp());
        luxUnavailable = text(getString(R.string.ambient_unavailable), 13, Ui.DIM);
        luxUnavailable.setPadding(0, Ui.dp(this, 4), 0, 0);
        noEllipsize(luxUnavailable);
        luxUnavailable.setVisibility(hasLux ? View.GONE : View.VISIBLE);
        col.addView(luxUnavailable);

        setBright.setOnCheckedChangeListener((v, on) -> {
            Prefs.setSetBrightness(this, on);
            refreshBright();
        });
        readLux.setOnCheckedChangeListener((v, on) -> {
            if (v.isEnabled()) Prefs.setAmbientBrightness(this, on);
            refreshBright();
        });
        return col;
    }

    private LinearLayout colorTab() {
        LinearLayout col = panel();

        LinearLayout widthRow = new LinearLayout(this);
        widthRow.setOrientation(LinearLayout.HORIZONTAL);
        widthRow.setGravity(Gravity.CENTER_VERTICAL);
        widthALabel = text("", 13, Ui.TEXT);
        noEllipsize(widthALabel);
        widthRow.addView(widthALabel);
        widthRow.addView(intStepper(Prefs.WIDTH_MIN, Prefs.WIDTH_MAX, Prefs.widthA(this),
                v -> Prefs.setWidthA(this, v)));
        View gap = new View(this);
        widthRow.addView(gap, new LinearLayout.LayoutParams(0, 1, 1f));
        widthBLabel = text("", 13, Ui.TEXT);
        noEllipsize(widthBLabel);
        widthRow.addView(widthBLabel);
        widthRow.addView(intStepper(Prefs.WIDTH_MIN, Prefs.WIDTH_MAX, Prefs.widthB(this),
                v -> Prefs.setWidthB(this, v)));
        col.addView(widthRow, lp());

        RadioGroup mode = radios(new String[]{
                getString(R.string.color_bw), getString(R.string.color_specified_radio)
        }, new int[]{Prefs.COLOR_BW, Prefs.COLOR_MODE}, Prefs.colorScheme(this), v -> {
            Prefs.setColorScheme(this, v);
            refreshColor();
        });
        mode.setPadding(0, Ui.dp(this, 12), 0, 0);
        col.addView(mode, lp());

        colorDetail = new LinearLayout(this);
        colorDetail.setOrientation(LinearLayout.VERTICAL);
        heading(colorDetail, R.string.color_how);
        colorDetail.addView(radios(new String[]{
                getString(R.string.color_auto), getString(R.string.color_specified)
        }, new int[]{0, 1}, Prefs.colorSpecified(this) ? 1 : 0, v -> {
            Prefs.setColorSpecified(this, v == 1);
            refreshColor();
        }), lp());

        autoColorPanel = new LinearLayout(this);
        autoColorPanel.setOrientation(LinearLayout.VERTICAL);
        CheckBox startSet = check(R.string.hue_start_set, Prefs.startHueSet(this));
        autoColorPanel.addView(startSet, lp());
        startHuePanel = new LinearLayout(this);
        startHuePanel.setOrientation(LinearLayout.VERTICAL);
        addHueBar(startHuePanel, Prefs.startHue(this), v -> Prefs.setStartHue(this, v), null);
        autoColorPanel.addView(startHuePanel, lp());
        startSet.setOnCheckedChangeListener((v, on) -> {
            Prefs.setStartHueSet(this, on);
            refreshColor();
        });
        heading(autoColorPanel, R.string.hue_rate);
        TextView rateVal = text(hueRateLabel(Prefs.hueRate(this)), 14, Ui.DIM);
        autoColorPanel.addView(rateVal);
        SeekBar rateBar = seek(Scales.STEPS, Scales.progressFromHueRate(Prefs.hueRate(this)));
        autoColorPanel.addView(rateBar, lp());
        rateBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                float r = Scales.hueRateFromProgress(p);
                if (fromUser) Prefs.setHueRate(SettingsActivity.this, r);
                rateVal.setText(hueRateLabel(r));
            }
        });
        heading(autoColorPanel, R.string.hue_wobble);
        TextView wobVal = text(getString(R.string.hue_wobble_value, formatNum(Prefs.hueWobble(this))), 14, Ui.DIM);
        autoColorPanel.addView(wobVal);
        int wobMax = Math.round(Prefs.HUE_WOBBLE_MAX);
        SeekBar wobBar = seek(wobMax, Math.round(Prefs.hueWobble(this)));
        autoColorPanel.addView(wobBar, lp());
        wobBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) Prefs.setHueWobble(SettingsActivity.this, p);
                wobVal.setText(getString(R.string.hue_wobble_value, formatNum(p)));
            }
        });
        TextView wobHint = text(getString(R.string.hue_wobble_hint), 12, Ui.DIM);
        noEllipsize(wobHint);
        wobHint.setPadding(0, Ui.dp(this, 4), 0, 0);
        autoColorPanel.addView(wobHint, lp());
        colorDetail.addView(autoColorPanel, lp());

        specColorPanel = new LinearLayout(this);
        specColorPanel.setOrientation(LinearLayout.VERTICAL);
        colorASwatch = headingWithSwatch(specColorPanel, R.string.color_a, Prefs.colorA(this));
        addHueBar(specColorPanel, Prefs.colorAH(this), v -> Prefs.setColorAH(this, v), this::refreshSpecSwatches);
        addSatValBar(specColorPanel, R.string.saturation, Prefs.colorAS(this), v -> Prefs.setColorAS(this, v), this::refreshSpecSwatches);
        addSatValBar(specColorPanel, R.string.value_bright, Prefs.colorAV(this), v -> Prefs.setColorAV(this, v), this::refreshSpecSwatches);
        colorBSwatch = headingWithSwatch(specColorPanel, R.string.color_b, Prefs.colorB(this));
        addHueBar(specColorPanel, Prefs.colorBH(this), v -> Prefs.setColorBH(this, v), this::refreshSpecSwatches);
        addSatValBar(specColorPanel, R.string.saturation, Prefs.colorBS(this), v -> Prefs.setColorBS(this, v), this::refreshSpecSwatches);
        addSatValBar(specColorPanel, R.string.value_bright, Prefs.colorBV(this), v -> Prefs.setColorBV(this, v), this::refreshSpecSwatches);
        colorDetail.addView(specColorPanel, lp());

        col.addView(colorDetail, lp());
        return col;
    }

    private LinearLayout motionTab() {
        LinearLayout col = panel();
        heading(col, R.string.speed);
        TextView speedVal = text(getString(R.string.speed_value, Prefs.speed(this)), 14, Ui.DIM);
        col.addView(speedVal);
        SeekBar speedBar = seek(Scales.STEPS, Scales.progressFromSpeed(Prefs.speed(this)));
        col.addView(speedBar, lp());
        speedBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int v = Scales.speedFromProgress(p);
                if (fromUser) Prefs.setSpeed(SettingsActivity.this, v);
                speedVal.setText(getString(R.string.speed_value, v));
            }
        });

        dirRow = new LinearLayout(this);
        dirRow.setOrientation(LinearLayout.VERTICAL);
        TextView dirHead = text(getString(R.string.direction), 14, Ui.HI);
        dirHead.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 4));
        dirRow.addView(dirHead);
        dirRow.addView(radios(new String[]{
                getString(R.string.dir_down_right),
                getString(R.string.dir_up_left),
                getString(R.string.dir_random)
        }, new int[]{Prefs.DIR_DOWN_RIGHT, Prefs.DIR_UP_LEFT, Prefs.DIR_RANDOM},
                Prefs.direction(this), v -> Prefs.setDirection(this, v)), lp());
        col.addView(dirRow, lp());

        speedWobble = check(R.string.random_wobble, Prefs.speedWobble(this));
        col.addView(speedWobble, lp());
        speedShapePanel = shapePanel(Prefs.speedShapeK(this), v -> Prefs.setSpeedShapeK(this, v));
        col.addView(speedShapePanel, lp());
        speedWobble.setOnCheckedChangeListener((v, on) -> {
            Prefs.setSpeedWobble(this, on);
            refreshMotion();
        });

        divider(col);
        rotate = check(R.string.rotate, Prefs.rotate(this));
        col.addView(rotate, lp());
        rotatePanel = new LinearLayout(this);
        rotatePanel.setOrientation(LinearLayout.VERTICAL);
        heading(rotatePanel, R.string.rotate_speed);
        TextView rotVal = text(rotLabel(Prefs.rotateSpeed(this)), 14, Ui.DIM);
        rotatePanel.addView(rotVal);
        SeekBar rotBar = seek(Scales.STEPS, Scales.progressFromRot(Prefs.rotateSpeed(this)));
        rotatePanel.addView(rotBar, lp());
        rotBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                float r = Scales.rotFromProgress(p);
                if (fromUser) Prefs.setRotateSpeed(SettingsActivity.this, r);
                rotVal.setText(rotLabel(r));
            }
        });
        rotDirRow = new LinearLayout(this);
        rotDirRow.setOrientation(LinearLayout.VERTICAL);
        heading(rotDirRow, R.string.rotate_dir);
        rotDirRow.addView(radios(new String[]{
                getString(R.string.rotate_cw), getString(R.string.rotate_ccw)
        }, new int[]{Prefs.ROT_CW, Prefs.ROT_CCW}, Prefs.rotateDir(this),
                v -> Prefs.setRotateDir(this, v)), lp());
        rotatePanel.addView(rotDirRow, lp());
        rotWobble = check(R.string.random_wobble, Prefs.rotWobble(this));
        rotatePanel.addView(rotWobble, lp());
        rotShapePanel = shapePanel(Prefs.rotShapeK(this), v -> Prefs.setRotShapeK(this, v));
        rotatePanel.addView(rotShapePanel, lp());
        col.addView(rotatePanel, lp());
        rotate.setOnCheckedChangeListener((v, on) -> {
            Prefs.setRotate(this, on);
            refreshMotion();
        });
        rotWobble.setOnCheckedChangeListener((v, on) -> {
            Prefs.setRotWobble(this, on);
            if (on) {
                Prefs.setRotate(this, true);
                rotate.setChecked(true);
            }
            refreshMotion();
        });

        divider(col);
        heading(col, R.string.axis);
        TextView axisHint = text(getString(R.string.axis_hint), 12, Ui.DIM);
        noEllipsize(axisHint);
        col.addView(axisHint, lp());
        axisWobble = check(R.string.random_wobble, Prefs.axisWobble(this));
        col.addView(axisWobble, lp());
        axisShapePanel = shapePanel(Prefs.axisShapeK(this), v -> Prefs.setAxisShapeK(this, v));
        col.addView(axisShapePanel, lp());
        axisWobble.setOnCheckedChangeListener((v, on) -> {
            Prefs.setAxisWobble(this, on);
            refreshMotion();
        });
        return col;
    }

    private LinearLayout shapePanel(float current, FloatChoice onPick) {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        heading(p, R.string.non_stagnation);
        TextView val = text(getString(R.string.shape_value, formatNum(current)), 14, Ui.DIM);
        p.addView(val);
        SeekBar bar = seek(Scales.STEPS, Scales.progressFromShape(current));
        p.addView(bar, lp());
        bar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int pr, boolean fromUser) {
                float k = Scales.shapeFromProgress(pr);
                if (fromUser) onPick.pick(k);
                val.setText(getString(R.string.shape_value, formatNum(k)));
            }
        });
        return p;
    }

    private LinearLayout effectsTab() {
        LinearLayout col = panel();

        antiAlias = check(R.string.anti_alias, Prefs.antiAlias(this));
        col.addView(antiAlias, lp());
        aaPanel = new LinearLayout(this);
        aaPanel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout aaRow = new LinearLayout(this);
        aaRow.setOrientation(LinearLayout.HORIZONTAL);
        aaRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView aaLab = text(getString(R.string.aa_edge), 13, Ui.TEXT);
        noEllipsize(aaLab);
        aaRow.addView(aaLab);
        aaRow.addView(floatSpinner(aaEdgeChoices(), Prefs.aaEdge(this), " px",
                v -> Prefs.setAaEdge(this, v)), spinLp());
        aaPanel.addView(aaRow, lp());
        aaWhitePriority = check(R.string.aa_white_priority, Prefs.aaWhitePriority(this));
        aaWhitePriority.setOnCheckedChangeListener((v, on) -> Prefs.setAaWhitePriority(this, on));
        aaPanel.addView(aaWhitePriority, lp());
        col.addView(aaPanel, lp());
        antiAlias.setOnCheckedChangeListener((v, on) -> {
            Prefs.setAntiAlias(this, on);
            refreshEffects();
        });

        edgeBlur = check(R.string.edge_blur, Prefs.edgeBlur(this));
        edgeBlur.setPadding(0, Ui.dp(this, 8), 0, 0);
        col.addView(edgeBlur, lp());
        edgeBlurPanel = new LinearLayout(this);
        edgeBlurPanel.setOrientation(LinearLayout.VERTICAL);
        edgeBlurPanel.addView(labeledSpinner(R.string.edge_blur_width,
                intChoices(BLUR_PX, Prefs.edgeBlurWidth(this)), Prefs.edgeBlurWidth(this), " px",
                v -> Prefs.setEdgeBlurWidth(this, Math.round(v))));

        cornerScaleRow = labeledSpinnerView(R.string.edge_corner_scale,
                floatRange(Prefs.EDGE_CORNER_MIN, Prefs.EDGE_CORNER_MAX, 0.1f),
                Prefs.edgeCornerScale(this), " 倍",
                v -> Prefs.setEdgeCornerScale(this, v));
        edgeBlurPanel.addView(cornerScaleRow, lp());

        osCornerHint = text("", 12, Ui.DIM);
        noEllipsize(osCornerHint);
        osCornerHint.setPadding(0, Ui.dp(this, 4), 0, 0);
        edgeBlurPanel.addView(osCornerHint, lp());
        osCornerWarn = text(getString(R.string.edge_os_radius_warn), 12, Ui.WARN);
        noEllipsize(osCornerWarn);
        osCornerWarn.setPadding(0, Ui.dp(this, 4), 0, 0);
        edgeBlurPanel.addView(osCornerWarn, lp());

        edgeForce = check(R.string.edge_force_corner, Prefs.edgeForceCorner(this));
        edgeBlurPanel.addView(edgeForce, lp());
        cornerForceRow = labeledSpinnerView(R.string.edge_force_radius,
                intChoices(FORCE_DP, Prefs.edgeForceRadiusDp(this)),
                Prefs.edgeForceRadiusDp(this), " dp",
                v -> Prefs.setEdgeForceRadiusDp(this, Math.round(v)));
        edgeBlurPanel.addView(cornerForceRow, lp());
        edgeForce.setOnCheckedChangeListener((v, on) -> {
            Prefs.setEdgeForceCorner(this, on);
            refreshEffects();
        });

        col.addView(edgeBlurPanel, lp());
        edgeBlur.setOnCheckedChangeListener((v, on) -> {
            Prefs.setEdgeBlur(this, on);
            refreshEffects();
        });

        // The camera hole fade works on its own, so it stays visible with the edge blur off.
        edgeCutout = check(R.string.edge_cutout, Prefs.edgeCutout(this));
        edgeCutout.setPadding(0, Ui.dp(this, 8), 0, 0);
        col.addView(edgeCutout, lp());
        cutoutWidthRow = labeledSpinnerView(R.string.edge_cutout_width,
                intChoices(BLUR_PX, Prefs.edgeCutoutWidth(this)),
                Prefs.edgeCutoutWidth(this), " px",
                v -> Prefs.setEdgeCutoutWidth(this, Math.round(v)));
        col.addView(cutoutWidthRow, lp());
        edgeCutout.setOnCheckedChangeListener((v, on) -> {
            Prefs.setEdgeCutout(this, on);
            refreshEffects();
        });
        return col;
    }

    private LinearLayout solidTab() {
        LinearLayout col = panel();
        solidColor = check(R.string.solid_color, Prefs.solidColor(this));
        col.addView(solidColor, lp());

        solidPanel = new LinearLayout(this);
        solidPanel.setOrientation(LinearLayout.VERTICAL);
        solidSwatch = headingWithSwatch(solidPanel, R.string.solid_color_heading, Prefs.blackoutColor(this));

        heading(solidPanel, R.string.hue);
        solidHVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidHVal);
        solidHBar = seek(360, 0);
        solidPanel.addView(solidHBar, lp());
        heading(solidPanel, R.string.saturation);
        solidSVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidSVal);
        solidSBar = seek(100, 0);
        solidPanel.addView(solidSBar, lp());
        heading(solidPanel, R.string.value_bright);
        solidVVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidVVal);
        solidVBar = seek(100, 0);
        solidPanel.addView(solidVBar, lp());

        heading(solidPanel, R.string.rgb_r);
        solidRVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidRVal);
        solidRBar = seek(255, 0);
        solidPanel.addView(solidRBar, lp());
        heading(solidPanel, R.string.rgb_g);
        solidGVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidGVal);
        solidGBar = seek(255, 0);
        solidPanel.addView(solidGBar, lp());
        heading(solidPanel, R.string.rgb_b);
        solidBVal = text("", 14, Ui.DIM);
        solidPanel.addView(solidBVal);
        solidBBar = seek(255, 0);
        solidPanel.addView(solidBBar, lp());

        SimpleSeek hsvSeek = new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (updating || !fromUser) return;
                Prefs.setBlackoutH(SettingsActivity.this, solidHBar.getProgress() == 360 ? 0 : solidHBar.getProgress());
                Prefs.setBlackoutS(SettingsActivity.this, solidSBar.getProgress() / 100f);
                Prefs.setBlackoutV(SettingsActivity.this, solidVBar.getProgress() / 100f);
                refreshSolidColor(true);
            }
        };
        solidHBar.setOnSeekBarChangeListener(hsvSeek);
        solidSBar.setOnSeekBarChangeListener(hsvSeek);
        solidVBar.setOnSeekBarChangeListener(hsvSeek);
        SimpleSeek rgbSeek = new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (updating || !fromUser) return;
                int color = Color.rgb(solidRBar.getProgress(), solidGBar.getProgress(), solidBBar.getProgress());
                float[] hsv = new float[3];
                Color.colorToHSV(color, hsv);
                Prefs.setBlackoutH(SettingsActivity.this, hsv[0]);
                Prefs.setBlackoutS(SettingsActivity.this, hsv[1]);
                Prefs.setBlackoutV(SettingsActivity.this, hsv[2]);
                refreshSolidColor(true);
            }
        };
        solidRBar.setOnSeekBarChangeListener(rgbSeek);
        solidGBar.setOnSeekBarChangeListener(rgbSeek);
        solidBBar.setOnSeekBarChangeListener(rgbSeek);

        divider(solidPanel);
        solidSetBright = check(R.string.solid_set_brightness, Prefs.solidSetBrightness(this));
        solidPanel.addView(solidSetBright, lp());
        TextView brightHint = text(getString(R.string.solid_set_brightness_hint), 12, Ui.DIM);
        brightHint.setPadding(0, Ui.dp(this, 4), 0, 0);
        solidPanel.addView(brightHint, lp());
        solidBrightOs = check(R.string.solid_brightness_os, Prefs.solidBrightnessOs(this));
        solidPanel.addView(solidBrightOs, lp());
        int bp = Math.round(Prefs.solidBrightness(this) * Scales.STEPS);
        solidBrightValue = text("", 14, Ui.DIM);
        solidBrightValue.setPadding(0, Ui.dp(this, 8), 0, 0);
        solidPanel.addView(solidBrightValue);
        solidBrightBar = seek(Scales.STEPS, bp);
        solidPanel.addView(solidBrightBar, lp());
        solidBrightBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                float b = p / (float) Scales.STEPS;
                if (fromUser) Prefs.setSolidBrightnessValue(SettingsActivity.this, b);
                solidBrightValue.setText(getString(R.string.brightness_value, Math.round(b * 100f)));
            }
        });
        solidBrightValue.setText(getString(R.string.brightness_value, Math.round(bp * 100f / Scales.STEPS)));
        solidSetBright.setOnCheckedChangeListener((v, on) -> {
            Prefs.setSolidSetBrightness(this, on);
            refreshSolidBright();
        });
        solidBrightOs.setOnCheckedChangeListener((v, on) -> {
            Prefs.setSolidBrightnessOs(this, on);
            refreshSolidBright();
        });

        col.addView(solidPanel, lp());
        solidColor.setOnCheckedChangeListener((v, on) -> {
            Prefs.setSolidColor(this, on);
            refreshSolid();
            refreshTouchHint();
        });
        return col;
    }

    private void refreshBright() {
        boolean set = setBright.isChecked();
        boolean hasLux = LightSensors.available(this);
        readLux.setEnabled(set && hasLux);
        readLux.setTextColor((set && hasLux) ? Ui.TEXT : Ui.DIM);
        luxUnavailable.setVisibility(hasLux ? View.GONE : View.VISIBLE);
        brightBar.setEnabled(set);
        brightValue.setEnabled(set);
        updating = true;
        if (set && readLux.isEnabled() && readLux.isChecked()) {
            float m = Prefs.ambientMult(this);
            brightBar.setProgress(Scales.progressFromAmbientMult(m));
            brightValue.setText(getString(R.string.ambient_mult_value, formatNum(m)));
        } else {
            float b = Prefs.brightness(this);
            brightBar.setProgress(Math.round(b * Scales.STEPS));
            brightValue.setText(getString(R.string.brightness_value, Math.round(b * 100f)));
        }
        updating = false;
    }

    private void refreshColor() {
        boolean color = Prefs.colorScheme(this) == Prefs.COLOR_MODE;
        widthALabel.setText(color ? R.string.width_a_color : R.string.width_a);
        widthBLabel.setText(color ? R.string.width_b_color : R.string.width_b);
        colorDetail.setVisibility(color ? View.VISIBLE : View.GONE);
        if (!color) return;
        boolean spec = Prefs.colorSpecified(this);
        autoColorPanel.setVisibility(spec ? View.GONE : View.VISIBLE);
        specColorPanel.setVisibility(spec ? View.VISIBLE : View.GONE);
        startHuePanel.setVisibility(Prefs.startHueSet(this) ? View.VISIBLE : View.GONE);
        refreshSpecSwatches();
    }

    private void refreshSpecSwatches() {
        if (colorASwatch != null) colorASwatch.setBackgroundColor(Prefs.colorA(this));
        if (colorBSwatch != null) colorBSwatch.setBackgroundColor(Prefs.colorB(this));
    }

    private void refreshMotion() {
        boolean sw = speedWobble.isChecked();
        dirRow.setVisibility(sw ? View.GONE : View.VISIBLE);
        speedShapePanel.setVisibility(sw ? View.VISIBLE : View.GONE);
        boolean rot = rotate.isChecked();
        rotatePanel.setVisibility(rot ? View.VISIBLE : View.GONE);
        boolean rw = rot && rotWobble.isChecked();
        rotDirRow.setVisibility(rw ? View.GONE : View.VISIBLE);
        rotShapePanel.setVisibility(rw ? View.VISIBLE : View.GONE);
        axisShapePanel.setVisibility(axisWobble.isChecked() ? View.VISIBLE : View.GONE);
    }

    private void refreshEffects() {
        aaPanel.setVisibility(antiAlias.isChecked() ? View.VISIBLE : View.GONE);
        boolean blur = edgeBlur.isChecked();
        edgeBlurPanel.setVisibility(blur ? View.VISIBLE : View.GONE);
        cutoutWidthRow.setVisibility(edgeCutout.isChecked() ? View.VISIBLE : View.GONE);
        if (!blur) return;
        boolean force = edgeForce.isChecked();
        cornerScaleRow.setVisibility(force ? View.GONE : View.VISIBLE);
        cornerForceRow.setVisibility(force ? View.VISIBLE : View.GONE);
        refreshOsCorner();
    }

    private void refreshOsCorner() {
        if (osCornerHint == null || osCornerWarn == null) return;
        boolean force = edgeForce != null && edgeForce.isChecked();
        boolean have = DisplayCorners.any(osCorners);
        osCornerWarn.setVisibility(!force && !have && edgeBlur != null && edgeBlur.isChecked()
                ? View.VISIBLE : View.GONE);
        if (have && !force && edgeBlur != null && edgeBlur.isChecked()) {
            String val;
            int[] r = osCorners;
            if (r[0] == r[1] && r[1] == r[2] && r[2] == r[3]) {
                val = getString(R.string.edge_os_radius_one, r[0]);
            } else {
                val = getString(R.string.edge_os_radius_four, r[0], r[1], r[2], r[3]);
            }
            osCornerHint.setText(getString(R.string.edge_os_radius, val));
            osCornerHint.setVisibility(View.VISIBLE);
        } else {
            osCornerHint.setVisibility(View.GONE);
        }
    }

    private void refreshSolid() {
        solidPanel.setVisibility(solidColor.isChecked() ? View.VISIBLE : View.GONE);
        if (solidColor.isChecked()) refreshSolidColor(false);
        refreshSolidBright();
    }

    /** The own-brightness options stay visible, greyed out while they do not apply. */
    private void refreshSolidBright() {
        boolean own = solidSetBright.isChecked();
        solidBrightOs.setEnabled(own);
        boolean value = own && !solidBrightOs.isChecked();
        solidBrightBar.setEnabled(value);
        solidBrightValue.setEnabled(value);
        solidBrightValue.setAlpha(value ? 1f : 0.5f);
    }

    private void refreshSolidColor(boolean fromUser) {
        updating = true;
        float h = Prefs.blackoutH(this);
        float s = Prefs.blackoutS(this);
        float v = Prefs.blackoutV(this);
        int deg = hueProgress(h);
        solidHBar.setProgress(deg);
        solidSBar.setProgress(Math.round(s * 100f));
        solidVBar.setProgress(Math.round(v * 100f));
        solidHVal.setText(getString(R.string.hue_value, deg));
        solidSVal.setText(getString(R.string.percent_value, Math.round(s * 100f)));
        solidVVal.setText(getString(R.string.percent_value, Math.round(v * 100f)));
        int color = Prefs.blackoutColor(this);
        solidSwatch.setBackgroundColor(color);
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        solidRBar.setProgress(r);
        solidGBar.setProgress(g);
        solidBBar.setProgress(b);
        solidRVal.setText(getString(R.string.rgb_value, r));
        solidGVal.setText(getString(R.string.rgb_value, g));
        solidBVal.setText(getString(R.string.rgb_value, b));
        updating = false;
    }

    private void refreshTouchHint() {
        touchHint.setText(Prefs.solidColor(this) ? R.string.touch_hint_solid : R.string.touch_hint);
    }

    private String hueRateLabel(float degPerSec) {
        if (degPerSec <= 0f) return getString(R.string.hue_rate_fixed);
        float period = 360f / degPerSec;
        if (period >= 120f) {
            return getString(R.string.hue_rate_cycle_min, formatNum(period / 60f));
        }
        return getString(R.string.hue_rate_cycle_sec, formatNum(period));
    }

    private String rotLabel(float degPerSec) {
        if (degPerSec <= 0f) return getString(R.string.rotate_speed_sec, "0");
        if (degPerSec < 1f) {
            return getString(R.string.rotate_speed_min, formatNum(degPerSec * 60f));
        }
        return getString(R.string.rotate_speed_sec, formatNum(degPerSec));
    }

    private static String formatNum(float v) {
        if (Math.abs(v - Math.round(v)) < 0.05f) return String.format(Locale.US, "%d", Math.round(v));
        return String.format(Locale.US, "%.1f", v);
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        return p;
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        noEllipsize(t);
        return t;
    }

    private static void noEllipsize(TextView t) {
        t.setEllipsize(null);
        t.setSingleLine(false);
        t.setHorizontallyScrolling(false);
    }

    private static int hueProgress(float hue) {
        int p = Math.round(StripePattern.wrapHue(hue));
        return p == 360 ? 0 : p;
    }

    private interface FloatChoice { void pick(float v); }
    private interface IntChoice { void pick(int v); }

    private void addHueBar(LinearLayout col, float current, FloatChoice onPick, Runnable after) {
        heading(col, R.string.hue);
        TextView value = text(getString(R.string.hue_value, hueProgress(current)), 14, Ui.DIM);
        col.addView(value);
        SeekBar bar = seek(360, hueProgress(current));
        col.addView(bar, lp());
        bar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int deg = p == 360 ? 0 : p;
                if (fromUser) onPick.pick(deg);
                value.setText(getString(R.string.hue_value, deg));
                if (after != null) after.run();
            }
        });
    }

    private void addSatValBar(LinearLayout col, int label, float current, FloatChoice onPick, Runnable after) {
        heading(col, label);
        int pct = Math.round(Prefs.clampF(current, 0f, 1f) * 100f);
        TextView value = text(getString(R.string.percent_value, pct), 14, Ui.DIM);
        col.addView(value);
        SeekBar bar = seek(100, pct);
        col.addView(bar, lp());
        bar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) onPick.pick(p / 100f);
                value.setText(getString(R.string.percent_value, p));
                if (after != null) after.run();
            }
        });
    }

    private View headingWithSwatch(LinearLayout col, int res, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        TextView t = text(getString(res), 14, Ui.HI);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(t, tp);
        View sw = new View(this);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 24));
        sw.setBackgroundColor(color);
        row.addView(sw, sp);
        col.addView(row, lp());
        return sw;
    }

    private void heading(LinearLayout col, int res) {
        TextView t = text(getString(res), 14, Ui.HI);
        t.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 2));
        col.addView(t);
    }

    /** A thin line between groups of settings. */
    private void divider(LinearLayout col) {
        View line = new View(this);
        line.setBackgroundColor(Ui.GRID);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 1)));
        p.topMargin = Ui.dp(this, 12);
        p.bottomMargin = Ui.dp(this, 4);
        col.addView(line, p);
    }

    private SeekBar seek(int max, int progress) {
        SeekBar s = new SeekBar(this);
        s.setMax(max);
        s.setProgress(progress);
        return s;
    }

    private CheckBox check(int res, boolean on) {
        CheckBox c = new CheckBox(this);
        c.setText(res);
        c.setTextColor(Ui.TEXT);
        c.setTextSize(15);
        c.setChecked(on);
        noEllipsize(c);
        return c;
    }

    private RadioGroup radios(String[] labels, int[] values, int current, IntChoice onPick) {
        RadioGroup g = new RadioGroup(this);
        g.setOrientation(RadioGroup.HORIZONTAL);
        int[] ids = new int[labels.length];
        for (int i = 0; i < labels.length; i++) {
            RadioButton rb = new RadioButton(this);
            rb.setText(labels[i]);
            rb.setTextColor(Ui.TEXT);
            rb.setTextSize(14);
            noEllipsize(rb);
            ids[i] = View.generateViewId();
            rb.setId(ids[i]);
            g.addView(rb);
            if (values[i] == current) rb.setChecked(true);
        }
        g.setOnCheckedChangeListener((gr, id) -> {
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == id) { onPick.pick(values[i]); break; }
            }
        });
        return g;
    }

    private LinearLayout intStepper(int min, int max, int current, IntChoice onPick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView minus = stepperBtn("－");
        TextView value = text(String.valueOf(current), 14, Ui.TEXT);
        value.setGravity(Gravity.CENTER);
        value.setMinWidth(Ui.dp(this, 28));
        value.setPadding(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
        TextView plus = stepperBtn("＋");
        TextView unit = text("px", 12, Ui.DIM);
        unit.setPadding(Ui.dp(this, 2), 0, 0, 0);
        final int[] hold = { current };
        minus.setOnClickListener(v -> {
            if (hold[0] > min) {
                hold[0]--;
                value.setText(String.valueOf(hold[0]));
                onPick.pick(hold[0]);
            }
        });
        plus.setOnClickListener(v -> {
            if (hold[0] < max) {
                hold[0]++;
                value.setText(String.valueOf(hold[0]));
                onPick.pick(hold[0]);
            }
        });
        row.addView(minus);
        row.addView(value);
        row.addView(plus);
        row.addView(unit);
        return row;
    }

    private TextView stepperBtn(String label) {
        TextView t = text(label, 16, Ui.TEXT);
        t.setGravity(Gravity.CENTER);
        int p = Ui.dp(this, 6);
        t.setPadding(p, p, p, p);
        t.setBackgroundColor(Ui.PANEL);
        t.setMinWidth(Ui.dp(this, 32));
        return t;
    }

    private View labeledSpinner(int label, float[] values, float current, String suffix, FloatChoice onPick) {
        return labeledSpinnerView(label, values, current, suffix, onPick);
    }

    private LinearLayout labeledSpinnerView(Integer label, float[] values, float current,
                                            String suffix, FloatChoice onPick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        if (label != null) {
            TextView t = text(getString(label), 13, Ui.TEXT);
            noEllipsize(t);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(t, tp);
        }
        row.addView(floatSpinner(values, current, suffix, onPick), spinLp());
        return row;
    }

    private LinearLayout.LayoutParams spinLp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMarginStart(Ui.dp(this, 8));
        return p;
    }

    private Spinner floatSpinner(float[] values, float current, String suffix, FloatChoice onPick) {
        values = withCurrent(values, current);
        List<String> labels = new ArrayList<>();
        int sel = 0;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < values.length; i++) {
            labels.add(formatNum(values[i]) + suffix);
            float d = Math.abs(values[i] - current);
            if (d < best) { best = d; sel = i; }
        }
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, labels) {
            @Override public View getView(int position, View convert, ViewGroup parent) {
                TextView t = (TextView) super.getView(position, convert, parent);
                t.setTextColor(Ui.TEXT);
                t.setTextSize(14);
                noEllipsize(t);
                return t;
            }
            @Override public View getDropDownView(int position, View convert, ViewGroup parent) {
                TextView t = (TextView) super.getDropDownView(position, convert, parent);
                t.setTextColor(Ui.TEXT);
                t.setBackgroundColor(Ui.PANEL);
                t.setPadding(Ui.dp(SettingsActivity.this, 12), Ui.dp(SettingsActivity.this, 8),
                        Ui.dp(SettingsActivity.this, 12), Ui.dp(SettingsActivity.this, 8));
                noEllipsize(t);
                return t;
            }
        };
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
        sp.setPopupBackgroundDrawable(new ColorDrawable(Ui.PANEL));
        sp.setSelection(sel);
        final float[] vals = values;
        sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) {
                if (!updating) onPick.pick(vals[i]);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        return sp;
    }

    private static float[] aaEdgeChoices() {
        float[] a = new float[10];
        for (int i = 0; i < 10; i++) a[i] = 0.1f * (i + 1);
        return a;
    }

    private static float[] intChoices(int[] src, int current) {
        boolean have = false;
        for (int v : src) if (v == current) have = true;
        float[] out = new float[src.length + (have ? 0 : 1)];
        for (int i = 0; i < src.length; i++) out[i] = src[i];
        if (!have) out[src.length] = current;
        if (!have) java.util.Arrays.sort(out);
        return out;
    }

    private static float[] floatRange(float lo, float hi, float step) {
        int n = Math.round((hi - lo) / step) + 1;
        float[] a = new float[n];
        for (int i = 0; i < n; i++) a[i] = lo + i * step;
        return a;
    }

    private static float[] withCurrent(float[] values, float current) {
        for (float v : values) if (Math.abs(v - current) < 0.001f) return values;
        float[] out = new float[values.length + 1];
        System.arraycopy(values, 0, out, 0, values.length);
        out[values.length] = current;
        java.util.Arrays.sort(out);
        return out;
    }

    private static LinearLayout.LayoutParams lp() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private abstract static class SimpleSeek implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar s) {}
        @Override public void onStopTrackingTouch(SeekBar s) {}
    }
}
