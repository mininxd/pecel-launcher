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

package io.github.mininxd.pecellauncher.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import io.github.mininxd.pecellauncher.ui.theme.EdgeToEdge
import io.github.mininxd.pecellauncher.ui.theme.LawnchairTheme
import org.json.JSONArray

/**
 * About screen in pure Material 3 Expressive: app name and logo, version, package,
 * contributors, source code and open source licenses. Opened from Home settings.
 */
class AboutActivity : ComponentActivity() {

    private val showLicenses get() = intent.getBooleanExtra(EXTRA_LICENSES, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val licenses = showLicenses
        setContent {
            LawnchairTheme {
                EdgeToEdge()
                AboutScreen(showLicenses = licenses, onBack = { finish() })
            }
        }
    }

    companion object {
        const val SOURCE_URL = "https://github.com/mininxd/pecel-launcher"
        private const val EXTRA_LICENSES = "show_licenses"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AboutScreen(showLicenses: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (showLicenses) R.string.about_licenses_title else R.string.about_title))
                },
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
        if (showLicenses) LicensesContent(context, padding) else AboutContent(context, padding)
    }
}

@Composable
private fun AboutContent(context: Context, padding: PaddingValues) {
    LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxWidth()) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_launcher_home),
                    contentDescription = null,
                    modifier = Modifier.size(88.dp),
                )
                Text(
                    text = stringResource(R.string.derived_app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
        item { CategoryHeader(stringResource(R.string.about_category_app)) }
        item {
            AboutRow(
                title = stringResource(R.string.about_version),
                summary = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            )
        }
        item { AboutRow(title = stringResource(R.string.about_package), summary = context.packageName) }
        item { CategoryHeader(stringResource(R.string.about_category_contributors)) }
        val contributors = remember {
            context.resources.getStringArray(R.array.about_contributors).map { entry ->
                val parts = entry.split('|')
                Triple(parts[0], parts.getOrNull(1)?.removePrefix("https://"), parts.getOrNull(1))
            }
        }
        items(contributors.size) { index ->
            val (name, display, link) = contributors[index]
            AboutRow(title = name, summary = display) { link?.let { openUrl(context, it) } }
        }
        item { CategoryHeader(stringResource(R.string.about_category_more)) }
        item {
            AboutRow(
                title = stringResource(R.string.about_source_code),
                summary = AboutActivity.SOURCE_URL.removePrefix("https://"),
            ) { openUrl(context, AboutActivity.SOURCE_URL) }
        }
        item {
            AboutRow(
                title = stringResource(R.string.about_licenses_title),
                summary = stringResource(R.string.about_licenses_desc),
            ) {
                context.startActivity(
                    Intent(context, AboutActivity::class.java).putExtra("show_licenses", true),
                )
            }
        }
    }
}

@Composable
private fun LicensesContent(context: Context, padding: PaddingValues) {
    val notice = remember { readRaw(context, R.raw.notice) }
    val apache = remember { readRaw(context, R.raw.apache_license) }
    val libraries = remember { readThirdPartyLibraries(context) }
    LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxWidth()) {
        item { CategoryHeader(stringResource(R.string.about_licenses_notice)) }
        item { BodyText(notice) }
        if (libraries.isNotEmpty()) {
            item { CategoryHeader(stringResource(R.string.about_licenses_libraries)) }
            items(libraries.size) { index ->
                val (name, license, url) = libraries[index]
                AboutRow(title = name, summary = license) { url?.let { openUrl(context, it) } }
            }
        }
        item { CategoryHeader(stringResource(R.string.about_licenses_apache)) }
        item { BodyText(apache) }
    }
}

@Composable
private fun CategoryHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun AboutRow(title: String, summary: String?, onClick: (() -> Unit)? = null) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = summary?.let { { Text(it) } },
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
}

@Composable
private fun BodyText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
    )
}

private fun readRaw(context: Context, id: Int) =
    context.resources.openRawResource(id).bufferedReader().use { it.readText() }.trim()

private fun readThirdPartyLibraries(context: Context): List<Triple<String, String, String?>> = try {
    val json = context.assets.open("licenses.json").bufferedReader().use { it.readText() }
    val array = JSONArray(json)
    (0 until array.length()).map { index ->
        val item = array.getJSONObject(index)
        val name = item.optString("name")
            .ifEmpty { "${item.optString("groupId")}:${item.optString("artifactId")}" }
        val spdx = item.optJSONArray("spdxLicenses")
        val unknown = item.optJSONArray("unknownLicenses")
        val license = spdx?.optJSONObject(0) ?: unknown?.optJSONObject(0)
        Triple(
            "$name ${item.optString("version")}".trim(),
            license?.optString("name").orEmpty().ifEmpty { license?.optString("identifier").orEmpty() },
            license?.optString("url")?.takeIf { it.isNotEmpty() },
        )
    }.distinctBy { it.first }.sortedBy { it.first.lowercase() }
} catch (e: Exception) {
    emptyList()
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        // No browser installed.
    }
}
