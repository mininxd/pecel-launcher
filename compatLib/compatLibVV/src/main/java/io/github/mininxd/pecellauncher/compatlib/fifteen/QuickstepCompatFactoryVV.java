package io.github.mininxd.pecellauncher.compatlib.fifteen;

import android.window.RemoteTransition;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import io.github.mininxd.pecellauncher.compatlib.ActivityManagerCompat;
import io.github.mininxd.pecellauncher.compatlib.ActivityOptionsCompat;
import io.github.mininxd.pecellauncher.compatlib.RemoteTransitionCompat;
import io.github.mininxd.pecellauncher.compatlib.fourteen.QuickstepCompatFactoryVU;

@RequiresApi(35)
public class QuickstepCompatFactoryVV extends QuickstepCompatFactoryVU {

    @NonNull
    @Override
    public ActivityManagerCompat getActivityManagerCompat() {
        return new ActivityManagerCompatVV();
    }

    @NonNull
    @Override
    public ActivityOptionsCompat getActivityOptionsCompat() {
        return new ActivityOptionsCompatVV();
    }

    @NonNull
    @Override
    public RemoteTransitionCompat getRemoteTransitionCompat() {
        return RemoteTransition::new;
    }
}
