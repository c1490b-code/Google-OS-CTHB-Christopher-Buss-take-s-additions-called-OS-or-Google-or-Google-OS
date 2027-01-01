package org.openhome.launcher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<InstalledApp> installedApps = new ArrayList<>();
    private GridLayout appGrid;
    private TextView searchStatus;
    private EditText searchField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadInstalledApps();
        setContentView(createHomeScreen());
        renderApps("");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInstalledApps();
        if (appGrid != null) {
            renderApps(searchField == null ? "" : searchField.getText().toString());
        }
    }

    private View createHomeScreen() {
        int padding = dp(20);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, padding, padding, padding);
        content.setBackgroundColor(Color.rgb(245, 247, 251));

        TextView title = new TextView(this);
        title.setText("OpenHome");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(Color.rgb(24, 35, 57));
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your device, your apps");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.rgb(91, 103, 125));
        content.addView(subtitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));

        searchField = new EditText(this);
        searchField.setSingleLine(true);
        searchField.setHint("Find an app");
        searchField.setTextSize(16);
        searchField.setPadding(dp(14), 0, dp(14), 0);
        content.addView(searchField, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        searchStatus = new TextView(this);
        searchStatus.setTextColor(Color.rgb(91, 103, 125));
        searchStatus.setTextSize(13);
        content.addView(searchStatus, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(32)));

        ScrollView appScroll = new ScrollView(this);
        appGrid = new GridLayout(this);
        appGrid.setColumnCount(3);
        appScroll.addView(appGrid);
        content.addView(appScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        TextView servicesTitle = new TextView(this);
        servicesTitle.setText("Google services");
        servicesTitle.setTextSize(17);
        servicesTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        servicesTitle.setTextColor(Color.rgb(24, 35, 57));
        content.addView(servicesTitle, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));

        LinearLayout services = new LinearLayout(this);
        services.setOrientation(LinearLayout.HORIZONTAL);
        addServiceButton(services, "Search", "com.google.android.googlequicksearchbox",
                "https://www.google.com/");
        addServiceButton(services, "Gmail", "com.google.android.gm", "https://mail.google.com/");
        addServiceButton(services, "Drive", "com.google.android.apps.docs",
                "https://drive.google.com/");
        content.addView(services);
        LinearLayout moreServices = new LinearLayout(this);
        moreServices.setOrientation(LinearLayout.HORIZONTAL);
        addServiceButton(moreServices, "YouTube", "com.google.android.youtube",
                "https://www.youtube.com/");
        addServiceButton(moreServices, "Maps", "com.google.android.apps.maps",
                "https://maps.google.com/");
        addServiceButton(moreServices, "Calendar", "com.google.android.calendar",
                "https://calendar.google.com/");
        content.addView(moreServices);

        Button assistant = new Button(this);
        assistant.setText("Open device assistant");
        assistant.setOnClickListener(view -> openSystemAssistant());
        content.addView(assistant, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                renderApps(value.toString());
            }

            @Override
            public void afterTextChanged(Editable value) { }
        });
        return content;
    }

    private void addServiceButton(LinearLayout parent, String label, String packageName, String url) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setOnClickListener(view -> openService(packageName, url));
        parent.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1));
    }

    private void loadInstalledApps() {
        installedApps.clear();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager packageManager = getPackageManager();
        List<ResolveInfo> activities = packageManager.queryIntentActivities(launcherIntent, 0);
        for (ResolveInfo activity : activities) {
            CharSequence label = activity.loadLabel(packageManager);
            String packageName = activity.activityInfo.packageName;
            Intent launchIntent = packageManager.getLaunchIntentForPackage(packageName);
            if (label != null && launchIntent != null) {
                installedApps.add(new InstalledApp(label.toString(), packageName));
            }
        }
        Collections.sort(installedApps,
                (left, right) -> left.label.compareToIgnoreCase(right.label));
    }

    private void renderApps(String rawFilter) {
        if (appGrid == null) {
            return;
        }
        appGrid.removeAllViews();
        String filter = rawFilter.trim().toLowerCase(Locale.ROOT);
        int matches = 0;
        for (InstalledApp app : installedApps) {
            if (!app.label.toLowerCase(Locale.ROOT).contains(filter)) {
                continue;
            }
            TextView tile = new TextView(this);
            tile.setText(app.label);
            tile.setTextSize(14);
            tile.setTextColor(Color.rgb(24, 35, 57));
            tile.setGravity(Gravity.CENTER);
            tile.setBackgroundColor(Color.WHITE);
            tile.setPadding(dp(6), dp(12), dp(6), dp(12));
            tile.setOnClickListener(view -> launchApp(app.packageName));
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dp(64);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(dp(4), dp(4), dp(4), dp(4));
            appGrid.addView(tile, params);
            matches++;
        }
        searchStatus.setText(matches == 0
                ? "No matching apps. Use the assistant button for other questions."
                : matches + (matches == 1 ? " app" : " apps"));
    }

    private void launchApp(String packageName) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent != null) {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, "That app is no longer available.", Toast.LENGTH_SHORT).show();
                loadInstalledApps();
                renderApps(searchField.getText().toString());
            }
        }
    }

    private void openService(String packageName, String url) {
        Intent appIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        try {
            if (appIntent != null) {
                startActivity(appIntent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "No app or browser is available for this service.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openSystemAssistant() {
        Intent intent = new Intent(Intent.ACTION_ASSIST);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this,
                    "No device assistant is configured. You can still search and open apps here.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class InstalledApp {
        private final String label;
        private final String packageName;

        private InstalledApp(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }
}
