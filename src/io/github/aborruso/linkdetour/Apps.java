package io.github.aborruso.linkdetour;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

/** What is installed on the phone. */
final class Apps {
    private Apps() {}

    static boolean installed(Context context, String pkg) {
        try {
            return context.getPackageManager().getApplicationInfo(pkg, 0).enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** The default browser, or the first one if none is chosen. Null if there is none. */
    static String browser(Context context) {
        PackageManager pm = context.getPackageManager();
        // A site of nobody: only browsers open it.
        Intent any = new Intent(Intent.ACTION_VIEW, Uri.parse("https://link-detour.invalid/"))
                .addCategory(Intent.CATEGORY_BROWSABLE);
        ResolveInfo chosen = pm.resolveActivity(any, PackageManager.MATCH_DEFAULT_ONLY);
        String first = null;
        for (ResolveInfo info : pm.queryIntentActivities(any, PackageManager.MATCH_ALL)) {
            String pkg = info.activityInfo.packageName;
            if (chosen != null && pkg.equals(chosen.activityInfo.packageName)) return pkg;
            if (first == null) first = pkg;
        }
        return first;
    }
}
