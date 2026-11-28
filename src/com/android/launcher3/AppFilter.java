package com.android.launcher3;

import android.content.ComponentName;
import android.content.Context;
import android.os.Process;

import com.android.launcher3.util.ComponentKey;
import com.patrykmichalik.opto.core.PreferenceExtensionsKt;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.mininxd.pecellauncher.preferences2.PreferenceManager2;
/**
 * Utility class to filter out components from various lists
 */
public class AppFilter {

    private final Set<ComponentName> mFilteredComponents;
    private final String mOwnPackage;

    public AppFilter(Context context) {
        mFilteredComponents = Arrays.stream(
                context.getResources().getStringArray(R.array.filtered_components))
                .map(ComponentName::unflattenFromString)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        // The launcher never lists itself in its own app drawer.
        mOwnPackage = context.getPackageName();
    }

    /** Like {@link #shouldShowApp} but also hides the launcher's own activity from the drawer. */
    public boolean shouldShowInAllApps(ComponentName app) {
        if (app != null && app.getPackageName().equals(mOwnPackage)) {
            return false;
        }
        return shouldShowApp(app);
    }

    public boolean shouldShowApp(ComponentName app) {
        return !mFilteredComponents.contains(app);
    }
}
