package io.github.mininxd.pecellauncher.smartspace.provider

import android.app.Activity
import android.content.Context
import io.github.mininxd.pecellauncher.smartspace.model.SmartspaceAction
import io.github.mininxd.pecellauncher.smartspace.model.SmartspaceTarget
import io.github.mininxd.pecellauncher.settings.HomeSettingsBinder
import io.github.mininxd.pecellauncher.util.dropWhileBusy
import com.android.launcher3.R
import com.android.launcher3.util.MainThreadInitializedObject
import com.android.launcher3.util.SafeCloseable
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

class SmartspaceProvider private constructor(context: Context) : SafeCloseable {

    val dataSources = listOf(
        OpenMeteoWeatherProvider(context),
        SmartspaceWidgetReader(context),
        BatteryStatusProvider(context),
        NowPlayingProvider(context),
    )

    private val state = dataSources
        .map { it.targets }
        .reduce { acc, flow -> flow.combine(acc) { a, b -> a + b } }
        .shareIn(
            MainScope(),
            SharingStarted.WhileSubscribed(),
            replay = 1,
        )
    val targets = state
        .map {
            if (it.requiresSetup.isNotEmpty()) {
                // Keep the date card first, like Pixel; the setup hint comes after it.
                it.targets + listOf(setupTarget)
            } else {
                it.targets
            }
        }
    val previewTargets = state
        .map { it.targets }

    private val setupTarget = SmartspaceTarget(
        id = "smartspaceSetup",
        headerAction = SmartspaceAction(
            id = "smartspaceSetupAction",
            title = context.getString(R.string.smartspace_requires_setup),
            intent = HomeSettingsBinder.createIntent(context, HomeSettingsBinder.SCREEN_SMARTSPACE),
        ),
        score = -1f,
        featureType = SmartspaceTarget.FeatureType.FEATURE_TIPS,
    )

    suspend fun startSetup(activity: Activity) {
        state
            .map { it.requiresSetup }
            .dropWhileBusy()
            .collect { sources ->
                sources.forEach {
                    it.startSetup(activity)
                    it.onSetupDone()
                }
            }
    }

    override fun close() {
        TODO("Not yet implemented")
    }

    companion object {
        @JvmField val INSTANCE = MainThreadInitializedObject(::SmartspaceProvider)
    }
}
