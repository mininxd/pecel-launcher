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

import android.content.pm.LauncherApps
import android.os.Bundle
import android.os.Process
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import com.android.launcher3.AppFilter
import com.android.launcher3.R
import com.android.launcher3.util.ComponentKey
import com.patrykmichalik.opto.core.firstBlocking
import com.patrykmichalik.opto.core.setBlocking
import io.github.mininxd.pecellauncher.preferences2.PreferenceManager2
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Home settings → Hidden apps: turn a switch on to hide that app from the app list and search. */
class HiddenAppsActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.settings_activity)
        setActionBar(findViewById(R.id.action_bar))
        actionBar?.setDisplayHomeAsUpEnabled(true)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        title = getString(R.string.home_pref_hidden_apps_title)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.content_frame, HiddenAppsFragment())
                .commit()
        }
    }

    override fun onNavigateUp(): Boolean {
        finish()
        return true
    }

    class HiddenAppsFragment : PreferenceFragmentCompat() {

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            val context = preferenceManager.context
            val screen = preferenceManager.createPreferenceScreen(context)
            screen.title = getString(R.string.home_pref_hidden_apps_title)
            preferenceScreen = screen

            val prefs = PreferenceManager2.getInstance(context)
            lifecycleScope.launch {
                val apps = withContext(Dispatchers.Default) {
                    val launcherApps = context.getSystemService(LauncherApps::class.java)!!
                    val filter = AppFilter(context)
                    val user = Process.myUserHandle()
                    val collator = Collator.getInstance()
                    launcherApps.getActivityList(null, user)
                        .filter { filter.shouldShowInAllApps(it.componentName) }
                        .map { info ->
                            Triple(
                                ComponentKey(info.componentName, info.user).toString(),
                                info.label.toString(),
                                info.getBadgedIcon(0),
                            )
                        }
                        .sortedWith { a, b -> collator.compare(a.second, b.second) }
                }
                val hidden = prefs.hiddenApps.firstBlocking()
                apps.forEach { (key, label, icon) ->
                    screen.addPreference(
                        SwitchPreference(context).apply {
                            this.key = "hidden_app_$key"
                            title = label
                            this.icon = icon
                            isPersistent = false
                            isIconSpaceReserved = true
                            isChecked = key in hidden
                            setOnPreferenceChangeListener { _, newValue ->
                                val current = prefs.hiddenApps.firstBlocking()
                                prefs.hiddenApps.setBlocking(
                                    if (newValue as Boolean) current + key else current - key,
                                )
                                true
                            }
                        },
                    )
                }
            }
        }
    }
}
