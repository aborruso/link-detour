package io.github.aborruso.linkdetour;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Setup with as few taps as Android allows. The settings open by themselves, and when a step is done
 * the next screen comes up without going back. Only the user can change these settings.
 */
public class MainActivity extends Activity {
    private LinearLayout box;
    /** Package whose settings were opened last, or null. */
    private String opened;
    /** Package whose step the watch is waiting for. */
    private String waiting;
    private boolean start;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /** While the settings are open: as soon as the step is done, go on. */
    private final Runnable watch = new Runnable() {
        @Override public void run() {
            String next = next();
            if (waiting.equals(next)) {
                handler.postDelayed(this, 300);
            } else if (next != null) {
                // Android may refuse this in silence: "opened" stays as it was, so that going back still works.
                String before = opened;
                openSettings(next, toast(blocking()));
                opened = before;
            } else {
                startActivity(new Intent(MainActivity.this, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            }
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        start = state == null;
        if (state != null) opened = state.getString("opened");
        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("opened", opened);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(watch);
        String before = opened;
        opened = null;
        String next = next();
        show(blocking(), next == null, before != null);
        // First opening, or back from a step that is done: straight to the settings.
        if (next != null && (start || before != null && !next.equals(before))) openSettings(next, toast(blocking()));
        start = false;
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(watch);
        super.onDestroy();
    }

    /** The package whose settings are still to change, or null if all is set. */
    private String next() {
        Rule blocking = blocking();
        return blocking != null ? blocking.app : allMine() ? null : getPackageName();
    }

    private void show(final Rule blocking, boolean ready, boolean again) {
        box.removeAllViews();
        if (ready) {
            text(getString(R.string.ready), 24);
            text(getString(R.string.ready_more), 18);
            for (final Rule rule : rules()) {
                button(getString(R.string.try_app, rule.name), new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try {
                            startActivity(view(rule.examples[0]));
                        } catch (ActivityNotFoundException ignored) { }
                    }
                });
            }
        } else {
            text(getString(again ? R.string.again : R.string.intro), again ? 20 : 18);
            text(hint(blocking), 22);
            final String pkg = blocking != null ? blocking.app : getPackageName();
            button(getString(R.string.open_settings), new View.OnClickListener() {
                @Override public void onClick(View v) { openSettings(pkg, toast(blocking)); }
            });
        }
        text(getString(R.string.note), 14);
    }

    /** What to touch in the settings screen. */
    private String hint(Rule blocking) {
        return blocking != null ? getString(R.string.do_app, blocking.name) : getString(R.string.do_self);
    }

    /** The same, shorter: since Android 12 a toast has at most two lines. */
    private String toast(Rule blocking) {
        return blocking != null ? getString(R.string.toast_app, blocking.name) : getString(R.string.toast_self);
    }

    /** The rules of the installed apps: the others need no setup. All of them, if no app is installed. */
    private List<Rule> rules() {
        List<Rule> rules = new ArrayList<Rule>();
        for (Rule rule : Rule.ALL) if (Apps.installed(this, rule.app)) rules.add(rule);
        return rules.isEmpty() ? Arrays.asList(Rule.ALL) : rules;
    }

    /** The first rule whose app still opens its links by itself, or null. */
    private Rule blocking() {
        for (Rule rule : rules()) for (String link : rule.examples) if (rule.app.equals(owner(link))) return rule;
        return null;
    }

    private boolean allMine() {
        for (Rule rule : rules()) for (String link : rule.examples) if (!getPackageName().equals(owner(link))) return false;
        return true;
    }

    /** The app that Android would open for this link. */
    private String owner(String link) {
        ResolveInfo to = getPackageManager().resolveActivity(view(link), PackageManager.MATCH_DEFAULT_ONLY);
        return to == null ? "" : to.activityInfo.packageName;
    }

    private static Intent view(String link) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(link)).addCategory(Intent.CATEGORY_BROWSABLE);
    }

    private void openSettings(String pkg, String hint) {
        opened = pkg;
        waiting = pkg;
        Uri uri = Uri.parse("package:" + pkg);
        // Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, since Android 12
        String action = Build.VERSION.SDK_INT >= 31
                ? "android.settings.APP_OPEN_BY_DEFAULT_SETTINGS"
                : "android.settings.APPLICATION_DETAILS_SETTINGS";
        Toast.makeText(this, hint, Toast.LENGTH_LONG).show(); // stays on top of the settings
        try {
            startActivity(new Intent(action, uri));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", uri));
        }
        handler.removeCallbacks(watch);
        handler.postDelayed(watch, 600);
    }

    private void text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setPadding(0, 28, 0, 28);
        box.addView(t);
    }

    private void button(String label, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(20);
        b.setGravity(Gravity.CENTER);
        b.setPadding(24, 48, 24, 48);
        b.setOnClickListener(click);
        box.addView(b);
    }
}
