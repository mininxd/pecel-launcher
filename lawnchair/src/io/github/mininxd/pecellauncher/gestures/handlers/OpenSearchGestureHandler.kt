package io.github.mininxd.pecellauncher.gestures.handlers

import android.content.Context
import io.github.mininxd.pecellauncher.PecelLauncher
import io.github.mininxd.pecellauncher.preferences2.PreferenceManager2
import io.github.mininxd.pecellauncher.qsb.LawnQsbLayout

class OpenSearchGestureHandler(context: Context) : GestureHandler(context) {

    override suspend fun onTrigger(launcher: PecelLauncher) {
        val prefs = PreferenceManager2.getInstance(launcher)
        val searchProvider = LawnQsbLayout.getSearchProvider(launcher, prefs)
        searchProvider.launch(launcher)
    }
}
