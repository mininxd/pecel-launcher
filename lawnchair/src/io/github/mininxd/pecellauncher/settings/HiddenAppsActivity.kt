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
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.android.launcher3.AppFilter
import com.android.launcher3.R
import com.android.launcher3.util.ComponentKey
import com.patrykmichalik.opto.core.firstBlocking
import com.patrykmichalik.opto.core.setBlocking
import io.github.mininxd.pecellauncher.preferences2.asState
import io.github.mininxd.pecellauncher.preferences2.preferenceManager2
import io.github.mininxd.pecellauncher.ui.theme.EdgeToEdge
import io.github.mininxd.pecellauncher.ui.theme.LawnchairTheme
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Home settings → Hidden apps: turn a switch on to hide that app from the app list and search. */
class HiddenAppsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LawnchairTheme {
                EdgeToEdge()
                HiddenAppsScreen(onBack = { finish() })
            }
        }
    }
}

private data class HiddenAppEntry(val key: String, val label: String, val icon: Drawable)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HiddenAppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = preferenceManager2()
    val apps by produceState<List<HiddenAppEntry>>(initialValue = emptyList()) {
        value = withContext(Dispatchers.Default) {
            val launcherApps = context.getSystemService(LauncherApps::class.java)!!
            val filter = AppFilter(context)
            val user = Process.myUserHandle()
            val collator = Collator.getInstance()
            launcherApps.getActivityList(null, user)
                .filter { filter.shouldShowInAllApps(it.componentName) }
                .map { info ->
                    HiddenAppEntry(
                        key = ComponentKey(info.componentName, info.user).toString(),
                        label = info.label.toString(),
                        icon = info.getBadgedIcon(0),
                    )
                }
                .sortedWith { a, b -> collator.compare(a.label, b.label) }
        }
    }
    val hidden by prefs.hiddenApps.asState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_pref_hidden_apps_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(apps, key = { it.key }) { app ->
                val isHidden = app.key in hidden
                val bitmap = remember(app.key) { app.icon.toBitmap(96, 96).asImageBitmap() }
                ListItem(
                    headlineContent = { Text(app.label) },
                    leadingContent = {
                        Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(40.dp))
                    },
                    trailingContent = { Switch(checked = isHidden, onCheckedChange = null) },
                    modifier = Modifier.clickable {
                        val current = prefs.hiddenApps.firstBlocking()
                        prefs.hiddenApps.setBlocking(
                            if (isHidden) current - app.key else current + app.key,
                        )
                    },
                )
            }
        }
    }
}
