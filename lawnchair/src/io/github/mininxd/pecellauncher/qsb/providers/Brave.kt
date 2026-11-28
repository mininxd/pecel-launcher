package io.github.mininxd.pecellauncher.qsb.providers

import io.github.mininxd.pecellauncher.qsb.ThemingMethod
import com.android.launcher3.R

data object Brave : QsbSearchProvider(
    id = "brave",
    name = R.string.search_provider_brave,
    icon = R.drawable.ic_brave,
    themedIcon = R.drawable.ic_brave_tinted,
    themingMethod = ThemingMethod.TINT,
    packageName = "com.brave.browser",
    className = "org.chromium.chrome.browser.searchwidget.SearchWidgetProviderActivity",
    website = "https://search.brave.com/",
)
