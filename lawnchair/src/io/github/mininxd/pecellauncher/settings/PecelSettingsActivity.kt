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

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.mininxd.pecellauncher.settings.PecelSettings
import io.github.mininxd.pecellauncher.smartspace.provider.SmartspaceProvider
import io.github.mininxd.pecellauncher.ui.theme.EdgeToEdge
import io.github.mininxd.pecellauncher.ui.theme.LawnchairTheme

/**
 * Home settings host. The UI itself is pure Material 3 Expressive Compose
 * (see PecelSettings); this activity only wires the theme, the deep-link extras the
 * classic preference UI used, and the At a Glance weather permission result.
 */
class PecelSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rootKey = intent.getStringExtra(EXTRA_FRAGMENT_ROOT_KEY)
        val highlightKey = intent.getStringExtra(EXTRA_FRAGMENT_HIGHLIGHT_KEY)
        setContent {
            LawnchairTheme {
                EdgeToEdge()
                PecelSettings(
                    activity = this@PecelSettingsActivity,
                    rootKey = rootKey,
                    highlightKey = highlightKey,
                    onBack = { finish() },
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Request code 4211 is the At a Glance weather location request. The smartspace
        // data flows stop after reporting "setup required", so restart them once the
        // permission lands; otherwise the weather would never appear.
        if (requestCode == 4211 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            SmartspaceProvider.INSTANCE.get(this).dataSources.forEach { it.restart() }
        }
    }

    companion object {
        const val EXTRA_FRAGMENT_ARGS = ":settings:fragment_args"
        const val EXTRA_SHOW_FRAGMENT_ARGS = ":settings:show_fragment_args"
        const val EXTRA_FRAGMENT_HIGHLIGHT_KEY = ":settings:fragment_args_key"
        const val EXTRA_FRAGMENT_ROOT_KEY = ":settings:fragment_args_root"
    }
}
