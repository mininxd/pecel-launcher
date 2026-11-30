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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wysiwyg
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.android.launcher3.R
import com.android.launcher3.notification.NotificationListener
import com.patrykmichalik.opto.core.firstBlocking
import com.patrykmichalik.opto.core.setBlocking
import com.patrykmichalik.opto.domain.Preference as OptoPreference
import io.github.mininxd.pecellauncher.about.AboutActivity
import io.github.mininxd.pecellauncher.gestures.config.GestureHandlerConfig
import io.github.mininxd.pecellauncher.preferences2.PreferenceManager2
import io.github.mininxd.pecellauncher.preferences2.asState
import io.github.mininxd.pecellauncher.preferences2.preferenceManager2
import io.github.mininxd.pecellauncher.ui.preferences.components.isNotificationServiceEnabled
import kotlin.math.roundToInt

/** The whole Home settings UI, written in pure Material 3 Expressive (Compose). */
private enum class SettingsScreen { Root, AtAGlance, Gestures, Icons, Suggestions, Search }

@Composable
fun PecelSettings(
    activity: Activity,
    rootKey: String?,
    highlightKey: String?,
    onBack: () -> Unit,
) {
    val initial = remember(rootKey, highlightKey) {
        val key = rootKey ?: highlightKey
        when {
            key == null -> SettingsScreen.Root
            key.startsWith("pref_smartspace") || key == "pref_smartspace" -> SettingsScreen.AtAGlance
            key == "pref_gestures" -> SettingsScreen.Gestures
            key == "pref_icons" -> SettingsScreen.Icons
            key == "pref_suggestions" -> SettingsScreen.Suggestions
            key == "search_settings" || key.startsWith("pref_search") -> SettingsScreen.Search
            else -> SettingsScreen.Root
        }
    }
    var screen by rememberSaveable { mutableStateOf(initial) }
    BackHandler(enabled = screen != SettingsScreen.Root) { screen = SettingsScreen.Root }

    val prefs = preferenceManager2()
    Scaffold(
        topBar = {
            SettingsTopBar(
                screen = screen,
                onNavigateBack = { if (screen == SettingsScreen.Root) onBack() else screen = SettingsScreen.Root },
            )
        },
    ) { padding ->
        when (screen) {
            SettingsScreen.Root -> RootScreen(
                activity = activity,
                prefs = prefs,
                padding = padding,
                navigate = { screen = it },
            )
            SettingsScreen.AtAGlance -> AtAGlanceScreen(activity = activity, prefs = prefs, padding = padding)
            SettingsScreen.Gestures -> GesturesScreen(prefs = prefs, padding = padding)
            SettingsScreen.Icons -> IconsScreen(prefs = prefs, padding = padding)
            SettingsScreen.Suggestions -> SuggestionsScreen(prefs = prefs, padding = padding)
            SettingsScreen.Search -> SearchScreen(prefs = prefs, padding = padding)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTopBar(screen: SettingsScreen, onNavigateBack: () -> Unit) {
    val title = stringResource(
        when (screen) {
            SettingsScreen.Root -> R.string.settings_button_text
            SettingsScreen.AtAGlance -> R.string.home_pref_smartspace_preferences_in_settings
            SettingsScreen.Gestures -> R.string.home_pref_gestures_screen_title
            SettingsScreen.Icons -> R.string.home_pref_icons_screen_title
            SettingsScreen.Suggestions -> R.string.suggestion_pref_screen_title
            SettingsScreen.Search -> R.string.home_pref_search_pref_screen_title
        },
    )
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

@Composable
private fun RootScreen(
    activity: Activity,
    prefs: PreferenceManager2,
    padding: PaddingValues,
    navigate: (SettingsScreen) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(contentPadding = padding) {
        item {
            ActionRow(
                title = stringResource(R.string.notification_dots_title),
                summary = null,
                icon = Icons.Filled.Notifications,
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }
        }
        item {
            NavRow(
                title = stringResource(R.string.home_pref_smartspace_preferences_in_settings),
                summary = stringResource(R.string.home_pref_smartspace_preferences_in_settings_desc),
                icon = Icons.Filled.Wysiwyg,
            ) { navigate(SettingsScreen.AtAGlance) }
        }
        item {
            NavRow(
                title = stringResource(R.string.home_pref_gestures_screen_title),
                summary = stringResource(R.string.home_pref_gestures_screen_desc),
                icon = Icons.Filled.Gesture,
            ) { navigate(SettingsScreen.Gestures) }
        }
        item {
            NavRow(
                title = stringResource(R.string.home_pref_icons_screen_title),
                summary = stringResource(R.string.home_pref_icons_screen_desc),
                icon = Icons.Filled.Label,
            ) { navigate(SettingsScreen.Icons) }
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_add_icon_to_home",
                defaultValue = true,
                title = stringResource(R.string.home_pref_add_icons_title),
                summary = stringResource(R.string.auto_add_shortcuts_description),
            )
        }
        item {
            var hidden by remember { mutableStateOf(!isLauncherIconVisible(context)) }
            SwitchRow(
                title = stringResource(R.string.hide_launcher_icon_title),
                summary = stringResource(R.string.hide_launcher_icon_summary),
                icon = Icons.Filled.VisibilityOff,
                checked = hidden,
            ) { newValue ->
                setLauncherIconVisible(context, !newValue)
                hidden = newValue
            }
        }
        item {
            NavRow(
                title = stringResource(R.string.suggestion_pref_screen_title),
                summary = stringResource(R.string.home_pref_suggestion_pref_screen_desc),
                icon = Icons.Filled.Wysiwyg,
            ) { navigate(SettingsScreen.Suggestions) }
        }
        item {
            NavRow(
                title = stringResource(R.string.home_pref_search_pref_screen_title),
                summary = stringResource(R.string.home_pref_search_pref_screen_desc),
                icon = Icons.Filled.Search,
            ) { navigate(SettingsScreen.Search) }
        }
        item {
            ActionRow(
                title = stringResource(R.string.home_pref_hidden_apps_title),
                summary = stringResource(R.string.home_pref_hidden_apps_desc),
                icon = Icons.Filled.VisibilityOff,
            ) { context.startActivity(Intent(context, HiddenAppsActivity::class.java)) }
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_allowRotation",
                defaultValue = false,
                title = stringResource(R.string.allow_rotation_title),
                summary = stringResource(R.string.allow_rotation_desc),
            )
        }
        item {
            ActionRow(
                title = stringResource(R.string.about_title),
                summary = stringResource(R.string.about_pref_summary),
                icon = Icons.Filled.Info,
            ) { context.startActivity(Intent(context, AboutActivity::class.java)) }
        }
    }
}

@Composable
private fun AtAGlanceScreen(activity: Activity, prefs: PreferenceManager2, padding: PaddingValues) {
    val weatherOn = prefs.smartspaceWeather.firstBlocking()
    // Same dead-end fix as the classic screen: weather already on but the location
    // permission still missing -> ask for it as soon as this screen opens.
    LaunchedEffect(Unit) {
        if (weatherOn &&
            activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 4211)
        }
    }
    LazyColumn(contentPadding = padding) {
        item {
            PmSwitchRow(
                pref = prefs.smartspaceWeather,
                title = stringResource(R.string.home_pref_smartspace_pref_weather_title),
                summary = stringResource(R.string.home_pref_smartspace_pref_weather_desc),
                icon = Icons.Filled.WbSunny,
            ) { enabled ->
                if (enabled &&
                    activity.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 4211)
                }
            }
        }
        item {
            PmSwitchRow(
                pref = prefs.smartspaceBatteryStatus,
                title = stringResource(R.string.home_pref_smartspace_pref_battery_title),
                summary = stringResource(R.string.home_pref_smartspace_pref_battery_desc),
                icon = Icons.Filled.BatteryChargingFull,
            )
        }
        item {
            PmSwitchRow(
                pref = prefs.smartspaceNowPlaying,
                title = stringResource(R.string.home_pref_smartspace_pref_media_title),
                summary = stringResource(R.string.home_pref_smartspace_pref_media_desc),
                icon = Icons.Filled.MusicNote,
            ) { enabled ->
                if (enabled && !isNotificationServiceEnabled(activity)) {
                    activity.startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            .putExtra(
                                ":settings:fragment_args_key",
                                ComponentName(activity, NotificationListener::class.java).flattenToString(),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun GesturesScreen(prefs: PreferenceManager2, padding: PaddingValues) {
    LazyColumn(contentPadding = padding) {
        item {
            GestureSwitchRow(
                pref = prefs.doubleTapGestureHandler,
                onConfig = GestureHandlerConfig.Sleep,
                title = stringResource(R.string.home_pref_double_tap_lock_title),
                summary = stringResource(R.string.home_pref_double_tap_lock_desc),
                icon = Icons.Filled.Lock,
            )
        }
        item {
            GestureSwitchRow(
                pref = prefs.swipeDownGestureHandler,
                onConfig = GestureHandlerConfig.OpenNotifications,
                title = stringResource(R.string.home_pref_swipe_down_notifications_title),
                summary = stringResource(R.string.home_pref_swipe_down_notifications_desc),
                icon = Icons.Filled.Notifications,
            )
        }
    }
}

@Composable
private fun IconsScreen(prefs: PreferenceManager2, padding: PaddingValues) {
    LazyColumn(contentPadding = padding) {
        item {
            PmSwitchRow(
                pref = prefs.showIconLabelsOnHomeScreen,
                title = stringResource(R.string.home_pref_home_icon_labels_title),
                icon = Icons.Filled.Label,
            )
        }
        item {
            PmSwitchRow(
                pref = prefs.showIconLabelsInDrawer,
                title = stringResource(R.string.home_pref_drawer_icon_labels_title),
                icon = Icons.Filled.Label,
            )
        }
        item {
            IconSizeRow(
                pref = prefs.homeIconSizeFactor,
                title = stringResource(R.string.home_pref_home_icon_size_title),
            )
        }
        item {
            IconSizeRow(
                pref = prefs.drawerIconSizeFactor,
                title = stringResource(R.string.home_pref_drawer_icon_size_title),
            )
        }
    }
}

@Composable
private fun SuggestionsScreen(prefs: PreferenceManager2, padding: PaddingValues) {
    LazyColumn(contentPadding = padding) {
        item {
            PmSwitchRow(
                pref = prefs.showSuggestedAppsInDrawer,
                title = stringResource(R.string.home_pref_suggestion_pref_all_apps_title),
                summary = stringResource(R.string.home_pref_suggestion_pref_all_apps_desc),
                icon = Icons.Filled.Wysiwyg,
            )
        }
    }
}

@Composable
private fun SearchScreen(prefs: PreferenceManager2, padding: PaddingValues) {
    LazyColumn(contentPadding = padding) {
        item {
            PmSwitchRow(
                pref = prefs.autoShowKeyboardInDrawer,
                title = stringResource(R.string.home_pref_keyboard_show),
                summary = stringResource(R.string.home_pref_keyboard_show_desc),
                icon = Icons.Filled.Search,
            )
        }
        item {
            Text(
                text = stringResource(R.string.home_pref_search_pref_category_result_types),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
            )
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_searchResultShortcuts",
                defaultValue = true,
                title = stringResource(R.string.home_pref_search_pref_result_shortcuts_title),
                summary = stringResource(R.string.home_pref_search_pref_result_shortcuts_desc),
            )
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_searchResultPeople",
                defaultValue = true,
                title = stringResource(R.string.search_pref_result_people_title),
                summary = stringResource(R.string.home_pref_search_pref_result_people_desc),
            )
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_searchResultSettingsEntry",
                defaultValue = true,
                title = stringResource(R.string.home_pref_search_pref_result_settings_title),
                summary = null,
            )
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_searchResultStartPageSuggestion",
                defaultValue = true,
                title = stringResource(R.string.home_pref_search_pref_result_websuggest_title),
                summary = null,
            )
        }
        item {
            SharedPrefSwitchRow(
                key = "pref_searchResultRecentSuggestion",
                defaultValue = true,
                title = stringResource(R.string.home_pref_search_pref_result_on_device_results_title),
                summary = stringResource(R.string.home_pref_search_pref_result_on_device_results_desc),
            )
        }
    }
}

// ---- Rows ----------------------------------------------------------------------------

@Composable
private fun SwitchRow(
    title: String,
    summary: String?,
    icon: ImageVector?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) },
        modifier = Modifier.clickable { onCheckedChange(!checked) },
    )
}

@Composable
private fun NavRow(title: String, summary: String?, icon: ImageVector?, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
        trailingContent = { Icon(Icons.Filled.ChevronRight, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun ActionRow(title: String, summary: String?, icon: ImageVector?, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun PmSwitchRow(
    pref: OptoPreference<Boolean, Boolean, *>,
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    onChanged: (Boolean) -> Unit = {},
) {
    val checked by pref.asState()
    SwitchRow(title = title, summary = summary, icon = icon, checked = checked) { newValue ->
        pref.setBlocking(newValue)
        onChanged(newValue)
    }
}

@Composable
private fun GestureSwitchRow(
    pref: OptoPreference<GestureHandlerConfig, String, *>,
    onConfig: GestureHandlerConfig,
    title: String,
    summary: String?,
    icon: ImageVector?,
) {
    val handler by pref.asState()
    SwitchRow(title = title, summary = summary, icon = icon, checked = handler == onConfig) { newValue ->
        pref.setBlocking(if (newValue) onConfig else GestureHandlerConfig.NoOp)
    }
}

@Composable
private fun IconSizeRow(pref: OptoPreference<Float, Float, *>, title: String) {
    val factor by pref.asState()
    Column {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text("${(factor * 100).roundToInt()}%") },
            leadingContent = { Icon(Icons.Filled.PhotoSizeSelectLarge, contentDescription = null) },
        )
        Slider(
            value = factor,
            onValueChange = { pref.setBlocking(it) },
            valueRange = 0.8f..1.2f,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp))
    }
}

@Composable
private fun SharedPrefSwitchRow(
    key: String,
    defaultValue: Boolean,
    title: String,
    summary: String?,
    icon: ImageVector? = null,
) {
    val context = LocalContext.current
    var checked by remember(key) {
        mutableStateOf(
            PreferenceManager.getDefaultSharedPreferences(context).getBoolean(key, defaultValue),
        )
    }
    SwitchRow(title = title, summary = summary, icon = icon, checked = checked) { newValue ->
        checked = newValue
        PreferenceManager.getDefaultSharedPreferences(context).edit { putBoolean(key, newValue) }
    }
}

// ---- Hide launcher icon ---------------------------------------------------------------
// The launcher icon lives on LauncherIconAlias (MAIN + LAUNCHER only); PecelLauncher itself
// keeps the HOME category, so toggling the alias never affects the home role.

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
