package io.github.mininxd.pecellauncher.nexuslauncher

import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import android.os.Process
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.android.launcher3.R
import com.android.launcher3.qsb.QsbContainerView

class SmartspaceQsb @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : QsbContainerView(context, attrs, defStyleAttr) {
    class SmartSpaceFragment : QsbFragment() {
        override fun createHost(): QsbWidgetHost {
            return QsbWidgetHost(
                context,
                SMART_SPACE_WIDGET_HOST_ID,
            ) { c: Context -> ThemedSmartSpaceHostView(c) }
        }

        @SuppressLint("NewApi")
        override fun getSearchWidgetProvider(): AppWidgetProviderInfo? = findWidgetProvider(context)

        override fun getDefaultView(container: ViewGroup, showSetupIcon: Boolean): View {
            if (showSetupIcon) {
                // Ask once for permission to show the system At a Glance widget.
                val prefs = com.android.launcher3.LauncherPrefs.getPrefs(container.context)
                if (!prefs.getBoolean(KEY_BIND_ASKED, false)) {
                    prefs.edit().putBoolean(KEY_BIND_ASKED, true).apply()
                    requestQsbCreate()
                }
            }
            // Until the widget is bound, show the built-in At a Glance row.
            return LayoutInflater.from(container.context)
                .inflate(R.layout.smartspace_container, container, false)
        }

        override fun createBindOptions(): Bundle {
            val opts = super.createBindOptions()
            opts.putString("attached-launcher-identifier", context.packageName)
            opts.putBoolean("com.google.android.apps.gsa.widget.PREINSTALLED", true)
            return opts
        }

        companion object {
            private const val SMART_SPACE_WIDGET_HOST_ID = 1027
            private const val KEY_BIND_ASKED = "smartspace_widget_bind_asked"
        }

        init {
            mKeyWidgetId = "smart_space_widget_id"
        }
    }

    companion object {
        const val WIDGET_PACKAGE_NAME = "com.google.android.googlequicksearchbox"
        private const val WIDGET_CLASS_NAME =
            "com.google.android.apps.gsa.staticplugins.smartspace.widget.SmartspaceWidgetProvider"

        @SuppressLint("NewApi")
        @JvmStatic
        fun findWidgetProvider(context: Context): AppWidgetProviderInfo? = runCatching {
            AppWidgetManager.getInstance(context)
                .getInstalledProvidersForPackage(WIDGET_PACKAGE_NAME, Process.myUserHandle())
                .firstOrNull { it.provider.className == WIDGET_CLASS_NAME }
        }.getOrNull()

        fun getDateView(parent: ViewGroup): View {
            return LayoutInflater.from(parent.context)
                .inflate(R.layout.smart_space_date_view, parent, false)
        }
    }
}
