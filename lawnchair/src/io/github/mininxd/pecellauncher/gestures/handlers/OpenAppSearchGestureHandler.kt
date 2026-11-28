package io.github.mininxd.pecellauncher.gestures.handlers

import android.content.Context
import io.github.mininxd.pecellauncher.PecelLauncher

class OpenAppSearchGestureHandler(context: Context) : OpenAppDrawerGestureHandler(context) {

    override suspend fun onTrigger(launcher: PecelLauncher) {
        super.onTrigger(launcher)
        launcher.appsView.searchUiManager.editText?.showKeyboard()
    }
}
