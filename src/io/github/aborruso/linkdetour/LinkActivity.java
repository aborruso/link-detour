package io.github.aborruso.linkdetour;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import java.util.List;

/** Receives the links, applies the rule of their site and opens the app. In doubt, the browser. */
public class LinkActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final String url = getIntent().getDataString();
        final Rule rule = url == null ? null : Rule.of(url);
        if (rule == null) {
            finish();
        } else if (!Apps.installed(this, rule.app)) {
            browser(url);
        } else if (!rule.readsPage()) {
            app(rule, rule.apply(url), url);
        } else if (!rule.matches(url)) {
            browser(url);
        } else {
            wait(rule, url);
        }
    }

    private void wait(final Rule rule, final String url) {
        FrameLayout frame = new FrameLayout(this);
        frame.addView(new ProgressBar(this), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        setContentView(frame);
        new Thread(new Runnable() {
            @Override public void run() {
                final String link = Page.find(rule, rule.apply(url));
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        if (isFinishing() || isDestroyed()) return; // the user went away
                        if (link != null) app(rule, link, url); else browser(url);
                    }
                });
            }
        }).start();
    }

    private void app(Rule rule, String link, String original) {
        Intent intent = view(link).setPackage(rule.app);
        // Explicit component: the app opens even if its own links are set to open in the browser.
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_ALL);
        if (!found.isEmpty()) intent.setComponent(new ComponentName(rule.app, found.get(0).activityInfo.name));
        try {
            startActivity(intent);
            finish();
        } catch (RuntimeException e) { // activity missing or not accessible
            browser(original);
        }
    }

    /** The browser by name, or the link would come back here. */
    private void browser(String url) {
        String browser = Apps.browser(this);
        try {
            if (browser == null) throw new IllegalStateException();
            startActivity(view(url).setPackage(browser));
        } catch (RuntimeException e) {
            Toast.makeText(this, R.string.cannot_open, Toast.LENGTH_LONG).show();
        }
        finish();
    }

    private static Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}
