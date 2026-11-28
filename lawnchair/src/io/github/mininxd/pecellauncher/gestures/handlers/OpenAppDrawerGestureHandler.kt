package io.github.mininxd.pecellauncher.gestures.handlers

import android.content.Context
import io.github.mininxd.pecellauncher.PecelLauncher
import io.github.mininxd.pecellauncher.animateToAllApps

open class OpenAppDrawerGestureHandler(context: Context) : GestureHandler(context) {

    override suspend fun onTrigger(launcher: PecelLauncher) {
        launcher.animateToAllApps()
    }
}
