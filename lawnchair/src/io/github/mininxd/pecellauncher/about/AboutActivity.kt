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

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toolbar
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import org.json.JSONArray

/**
 * Simple About screen: app name and logo, version, package, contributors, source code and
 * open source licenses. Opened from the bottom of Home settings.
 */
class AboutActivity : Activity() {

    private val showLicenses get() = intent.getBooleanExtra(EXTRA_LICENSES, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.about_activity)
        val toolbar = requireViewById<Toolbar>(R.id.about_toolbar)
        setActionBar(toolbar)
        actionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(if (showLicenses) R.string.about_licenses_title else R.string.about_title)

        val content = requireViewById<LinearLayout>(R.id.about_content)
        if (showLicenses) buildLicenses(content) else buildAbout(content)
    }

    override fun onNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun buildAbout(content: LinearLayout) {
        content.addView(header())

        content.addView(category(R.string.about_category_app))
        content.addView(row(getString(R.string.about_version), "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"))
        content.addView(row(getString(R.string.about_package), packageName))

        content.addView(category(R.string.about_category_contributors))
        resources.getStringArray(R.array.about_contributors).forEach { entry ->
            val parts = entry.split('|')
            val name = parts[0]
            val link = parts.getOrNull(1)
            content.addView(row(name, link?.removePrefix("https://"), link?.let { { openUrl(it) } }))
        }

        content.addView(category(R.string.about_category_more))
        content.addView(
            row(getString(R.string.about_source_code), SOURCE_URL.removePrefix("https://")) { openUrl(SOURCE_URL) },
        )
        content.addView(
            row(getString(R.string.about_licenses_title), getString(R.string.about_licenses_desc)) {
                startActivity(Intent(this, AboutActivity::class.java).putExtra(EXTRA_LICENSES, true))
            },
        )
    }

    private fun buildLicenses(content: LinearLayout) {
        content.addView(category(R.string.about_licenses_notice))
        content.addView(body(readRaw(R.raw.notice)))

        val libraries = readThirdPartyLibraries()
        if (libraries.isNotEmpty()) {
            content.addView(category(R.string.about_licenses_libraries))
            libraries.forEach { (name, license, url) ->
                content.addView(row(name, license, url?.let { { openUrl(it) } }))
            }
        }

        content.addView(category(R.string.about_licenses_apache))
        content.addView(body(readRaw(R.raw.apache_license)))
    }

    private fun readThirdPartyLibraries(): List<Triple<String, String, String?>> = try {
        val json = assets.open("licenses.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val name = item.optString("name").ifEmpty { "${item.optString("groupId")}:${item.optString("artifactId")}" }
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

    private fun readRaw(id: Int) = resources.openRawResource(id).bufferedReader().use { it.readText() }.trim()

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            // No browser installed.
        }
    }

    private fun header(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        setPadding(dp(24), dp(24), dp(24), dp(16))
        addView(
            ImageView(context).apply {
                setImageResource(R.mipmap.ic_launcher_home)
                layoutParams = LinearLayout.LayoutParams(dp(88), dp(88))
                contentDescription = null
            },
        )
        addView(
            TextView(context).apply {
                text = getString(R.string.derived_app_name)
                setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Large)
                setPadding(0, dp(12), 0, 0)
            },
        )
        addView(
            TextView(context).apply {
                text = getString(R.string.about_tagline)
                setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small)
                setTextColor(themeColor(android.R.attr.textColorSecondary))
            },
        )
    }

    private fun category(title: Int): View = TextView(this).apply {
        text = getString(title)
        setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small)
        setTextColor(themeColor(android.R.attr.colorAccent))
        setPadding(dp(24), dp(20), dp(24), dp(8))
    }

    private fun body(value: String): View = TextView(this).apply {
        text = value
        setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small)
        setTextColor(themeColor(android.R.attr.textColorSecondary))
        setTextIsSelectable(true)
        setPadding(dp(24), 0, dp(24), dp(8))
    }

    private fun row(title: String, summary: String?, onClick: (() -> Unit)? = null): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            minimumHeight = dp(72)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            addView(
                TextView(context).apply {
                    text = title
                    setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Medium)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                },
            )
            if (!summary.isNullOrEmpty()) {
                addView(
                    TextView(context).apply {
                        text = summary
                        setTextAppearance(android.R.style.TextAppearance_DeviceDefault_Small)
                        setTextColor(themeColor(android.R.attr.textColorSecondary))
                    },
                )
            }
            if (onClick != null) {
                val outValue = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
                setBackgroundResource(outValue.resourceId)
                setOnClickListener { onClick() }
            }
        }

    private fun Context.themeColor(attr: Int): Int {
        val a = obtainStyledAttributes(intArrayOf(attr))
        val color = a.getColor(0, 0)
        a.recycle()
        return color
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val SOURCE_URL = "https://github.com/mininxd/pecel-launcher"
        private const val EXTRA_LICENSES = "show_licenses"
    }
}
