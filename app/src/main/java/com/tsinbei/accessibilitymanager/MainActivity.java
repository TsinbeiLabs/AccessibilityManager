package com.tsinbei.accessibilitymanager;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class MainActivity extends Activity {
    private LinearLayout serviceList;
    private TextView summary;
    private int horizontal;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        enableEdgeToEdge();
        horizontal = dp(20);
        buildUi();
    }

    @Override protected void onResume() { super.onResume(); if (serviceList != null) refresh(); }

    private void enableEdgeToEdge() {
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController c = window.getInsetsController();
            if (c != null) c.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(MaterialColors.getColor(root, com.google.android.material.R.attr.colorSurface));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getInsets(WindowInsets.Type.statusBars()).top;
            int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            v.setPadding(0, top, 0, bottom);
            return insets;
        });

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("Accessibility Manager");
        toolbar.setTitleTextAppearance(this, com.google.android.material.R.style.TextAppearance_Material3_TitleLarge);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_manage);
        toolbar.setNavigationOnClickListener(v -> openGeneralSettings());
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(72)));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(horizontal, dp(8), horizontal, dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        TextView heading = new TextView(this);
        heading.setText("Services on this device");
        heading.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_HeadlineSmall);
        content.addView(heading, margins(0, 8, 0, 2));

        summary = new TextView(this);
        summary.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyLarge);
        summary.setTextColor(MaterialColors.getColor(summary, com.google.android.material.R.attr.colorOnSurfaceVariant));
        content.addView(summary, margins(0, 0, 0, 16));

        MaterialCardView info = new MaterialCardView(this);
        info.setCardBackgroundColor(MaterialColors.getColor(info, com.google.android.material.R.attr.colorSecondaryContainer));
        info.setRadius(dp(24)); info.setStrokeWidth(0); info.setClickable(true);
        LinearLayout infoRow = new LinearLayout(this); infoRow.setGravity(Gravity.CENTER_VERTICAL); infoRow.setPadding(dp(16), dp(13), dp(16), dp(13));
        TextView infoText = new TextView(this); infoText.setText("Tap a service to open its system access settings."); infoText.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium); infoText.setTextColor(MaterialColors.getColor(info, com.google.android.material.R.attr.colorOnSecondaryContainer));
        infoRow.addView(infoText, new LinearLayout.LayoutParams(0, -2, 1));
        info.setOnClickListener(v -> openGeneralSettings()); info.addView(infoRow);
        content.addView(info, margins(0, 0, 0, 20));

        serviceList = new LinearLayout(this); serviceList.setOrientation(LinearLayout.VERTICAL); content.addView(serviceList);
        MaterialButton refresh = new MaterialButton(this, null, com.google.android.material.R.attr.borderlessButtonStyle);
        refresh.setText("Refresh list"); refresh.setOnClickListener(v -> refresh()); content.addView(refresh, margins(0, 12, 0, 0));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private void refresh() {
        Set<String> enabled = readEnabledServices();
        List<ResolveInfo> services = queryServices();
        Collections.sort(services, (a, b) -> {
            boolean ae = enabled.contains(componentOf(a).flattenToString().toLowerCase(Locale.ROOT));
            boolean be = enabled.contains(componentOf(b).flattenToString().toLowerCase(Locale.ROOT));
            if (ae != be) return ae ? -1 : 1;
            return labelOf(a).compareToIgnoreCase(labelOf(b));
        });
        summary.setText("Enabled " + enabled.size() + "  ·  Installed " + services.size());
        serviceList.removeAllViews();
        for (ResolveInfo info : services) serviceList.addView(serviceCard(info, enabled));
    }

    private List<ResolveInfo> queryServices() {
        Intent intent = new Intent("android.accessibilityservice.AccessibilityService");
        return getPackageManager().queryIntentServices(intent, PackageManager.GET_META_DATA);
    }

    private Set<String> readEnabledServices() {
        Set<String> result = new HashSet<>();
        String raw = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (raw != null) for (String value : raw.split(":")) if (!value.isEmpty()) result.add(value.toLowerCase(Locale.ROOT));
        return result;
    }

    private View serviceCard(ResolveInfo info, Set<String> enabled) {
        ComponentName component = componentOf(info);
        boolean isEnabled = enabled.contains(component.flattenToString().toLowerCase(Locale.ROOT));
        MaterialCardView card = new MaterialCardView(this);
        card.setRadius(dp(22)); card.setCardElevation(0); card.setStrokeWidth(dp(1));
        card.setStrokeColor(MaterialColors.getColor(card, com.google.android.material.R.attr.colorOutlineVariant));
        card.setOnClickListener(v -> openServiceSettings(component));

        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(13), dp(10), dp(13));
        ImageView icon = new ImageView(this); icon.setImageDrawable(iconOf(info)); icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE); row.addView(icon, new LinearLayout.LayoutParams(dp(52), dp(52)));
        LinearLayout text = new LinearLayout(this); text.setOrientation(LinearLayout.VERTICAL); text.setPadding(dp(14), 0, dp(8), 0);
        TextView title = new TextView(this); title.setText(labelOf(info)); title.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium); title.setMaxLines(2);
        TextView detail = new TextView(this); detail.setText(info.serviceInfo.packageName); detail.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall); detail.setTextColor(MaterialColors.getColor(detail, com.google.android.material.R.attr.colorOnSurfaceVariant)); detail.setMaxLines(1);
        text.addView(title); text.addView(detail); row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
        MaterialSwitch toggle = new MaterialSwitch(this); toggle.setChecked(isEnabled); toggle.setClickable(false); toggle.setFocusable(false); row.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
        card.addView(row);
        LinearLayout.LayoutParams lp = margins(0, 0, 0, 10); card.setLayoutParams(lp); return card;
    }

    private Drawable iconOf(ResolveInfo info) { try { return info.loadIcon(getPackageManager()); } catch (Exception e) { return getDrawable(android.R.drawable.sym_def_app_icon); } }
    private String labelOf(ResolveInfo info) { CharSequence label = info.loadLabel(getPackageManager()); return label == null || label.length() == 0 ? info.serviceInfo.packageName : label.toString(); }
    private ComponentName componentOf(ResolveInfo info) { ServiceInfo s = info.serviceInfo; return new ComponentName(s.packageName, s.name); }
    private void openServiceSettings(ComponentName component) { try { startActivity(new Intent("android.settings.ACCESSIBILITY_DETAILS_SETTINGS").setData(Uri.parse("package:" + component.getPackageName()))); } catch (Exception e) { openGeneralSettings(); } }
    private void openGeneralSettings() { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private LinearLayout.LayoutParams margins(int l, int t, int r, int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p; }
}

