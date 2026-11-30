/*
 * Copyright 2026 mininxd
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.mininxd.pecellauncher.settings

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.preference.Preference
import androidx.preference.SeekBarPreference
import androidx.preference.TwoStatePreference
import io.github.mininxd.pecellauncher.gestures.config.GestureHandlerConfig
import io.github.mininxd.pecellauncher.preferences2.PreferenceManager2
import kotlin.math.roundToInt
import io.github.mininxd.pecellauncher.ui.preferences.components.isNotificationServiceEnabled
import com.android.launcher3.notification.NotificationListener
import com.patrykmichalik.opto.core.firstBlocking
import com.patrykmichalik.opto.core.setBlocking
import com.patrykmichalik.opto.domain.Preference as OptoPreference

/**
 * Connects the switches of the classic Home settings screen to the launcher's preference store.
 * Returns false from [bind] for preferences that should be hidden.
 */
object HomeSettingsBinder {

    const val SCREEN_SMARTSPACE = "pref_smartspace"
    const val SCREEN_SEARCH = "search_settings"

    /** Opens Home settings, optionally directly on one of its nested screens. */
    @JvmStatic
    @JvmOverloads
    fun createIntent(context: android.content.Context, rootKey: String? = null): Intent {
        val intent = Intent(context, com.android.launcher3.settings.SettingsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (rootKey != null) {
            intent.putExtra(com.android.launcher3.settings.SettingsActivity.EXTRA_FRAGMENT_ROOT_KEY, rootKey)
        }
        return intent
    }

    @JvmStatic
    fun bind(activity: Activity, preference: Preference): Boolean {
        val prefs = PreferenceManager2.getInstance(activity)
        when (preference.key) {
            "pref_smartspace_weather" -> {
                bindSwitch(preference, prefs.smartspaceWeather) { enabled ->
                    if (enabled && activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 4211)
                    }
                }
                // The At a Glance "Tap to set up" card lands on this screen: if weather is
                // already on but the location permission is still missing, ask for it right
                // away instead of leaving the user at a dead end.
                if (prefs.smartspaceWeather.firstBlocking() &&
                    activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 4211)
                }
            }
            "pref_smartspace_battery" -> bindSwitch(preference, prefs.smartspaceBatteryStatus)
            "pref_smartspace_media" -> bindSwitch(preference, prefs.smartspaceNowPlaying) { enabled ->
                if (enabled && !isNotificationServiceEnabled(activity)) {
                    activity.startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            .putExtra(
                                ":settings:fragment_args_key",
                                android.content.ComponentName(activity, NotificationListener::class.java).flattenToString(),
                            ),
                    )
                }
            }
            "pref_double_tap_lock" -> bindGestureSwitch(
                preference,
                prefs.doubleTapGestureHandler,
                GestureHandlerConfig.Sleep,
            )
            "pref_swipe_down_notifications" -> bindGestureSwitch(
                preference,
                prefs.swipeDownGestureHandler,
                GestureHandlerConfig.OpenNotifications,
            )
            "pref_home_icon_labels" -> bindSwitch(preference, prefs.showIconLabelsOnHomeScreen)
            "pref_drawer_icon_labels" -> bindSwitch(preference, prefs.showIconLabelsInDrawer)
            "pref_home_icon_size" -> bindIconSize(preference, prefs.homeIconSizeFactor)
            "pref_drawer_icon_size" -> bindIconSize(preference, prefs.drawerIconSizeFactor)
            "pref_suggestions_all_apps" -> bindSwitch(preference, prefs.showSuggestedAppsInDrawer)
            "pref_search_show_keyboard" -> bindSwitch(preference, prefs.autoShowKeyboardInDrawer)
            "pref_hide_launcher_icon" -> (preference as? TwoStatePreference)?.let { switch ->
                switch.isChecked = !isLauncherIconVisible(activity)
                switch.setOnPreferenceChangeListener { _, newValue ->
                    setLauncherIconVisible(activity, !(newValue as Boolean))
                    true
                }
            }
            "pref_hidden_apps" -> preference.intent = Intent(activity, HiddenAppsActivity::class.java)
            "pref_about" -> preference.intent =
                Intent(activity, io.github.mininxd.pecellauncher.about.AboutActivity::class.java)
        }
        return true
    }

    private fun bindGestureSwitch(
        preference: Preference,
        store: OptoPreference<GestureHandlerConfig, String, *>,
        onConfig: GestureHandlerConfig,
    ) {
        val twoState = preference as? TwoStatePreference ?: return
        twoState.isChecked = store.firstBlocking() == onConfig
        twoState.setOnPreferenceChangeListener { _, newValue ->
            store.setBlocking(if (newValue as Boolean) onConfig else GestureHandlerConfig.NoOp)
            true
        }
    }

    private fun bindIconSize(
        preference: Preference,
        store: OptoPreference<Float, Float, *>,
    ) {
        val seekBar = preference as? SeekBarPreference ?: return
        seekBar.value = (store.firstBlocking() * 100).roundToInt()
        seekBar.setOnPreferenceChangeListener { _, newValue ->
            store.setBlocking((newValue as Int) / 100f)
            true
        }
    }

    // The launcher icon lives on LauncherIconAlias (MAIN + LAUNCHER only); PecelLauncher
    // itself keeps the HOME category, so toggling the alias never affects the home role.
    private fun launcherIconAlias(context: Context) = ComponentName(
        context.packageName,
        "io.github.mininxd.pecellauncher.LauncherIconAlias",
    )

    private fun isLauncherIconVisible(context: Context): Boolean =
        context.packageManager.getComponentEnabledSetting(launcherIconAlias(context)) !=
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    private fun setLauncherIconVisible(context: Context, visible: Boolean) {
        context.packageManager.setComponentEnabledSetting(
            launcherIconAlias(context),
            if (visible) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            },
            PackageManager.DONT_KILL_APP,
        )
    }

    private fun bindSwitch(
        preference: Preference,
        store: OptoPreference<Boolean, Boolean, *>,
        onChanged: (Boolean) -> Unit = {},
    ) {
        val twoState = preference as? TwoStatePreference ?: return
        twoState.isChecked = store.firstBlocking()
        twoState.setOnPreferenceChangeListener { _, newValue ->
            val enabled = newValue as Boolean
            store.setBlocking(enabled)
            onChanged(enabled)
            true
        }
    }
}
