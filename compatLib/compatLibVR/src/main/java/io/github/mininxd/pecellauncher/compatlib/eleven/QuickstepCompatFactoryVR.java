package io.github.mininxd.pecellauncher.compatlib.eleven;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import io.github.mininxd.pecellauncher.compatlib.ActivityManagerCompat;
import io.github.mininxd.pecellauncher.compatlib.ActivityOptionsCompat;
import io.github.mininxd.pecellauncher.compatlib.ten.QuickstepCompatFactoryVQ;

@RequiresApi(30)
public class QuickstepCompatFactoryVR extends QuickstepCompatFactoryVQ {

    @NonNull
    @Override
    public ActivityManagerCompat getActivityManagerCompat() {
        return new ActivityManagerCompatVR();
    }

    @NonNull
    @Override
    public ActivityOptionsCompat getActivityOptionsCompat() {
        return new ActivityOptionsCompatVR();
    }
}
