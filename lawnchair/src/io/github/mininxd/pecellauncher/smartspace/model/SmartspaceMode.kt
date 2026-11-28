package io.github.mininxd.pecellauncher.smartspace.model

import android.content.Context
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import com.android.launcher3.R

sealed class SmartspaceMode(
    @StringRes val nameResourceId: Int,
    @LayoutRes val layoutResourceId: Int,
) {
    companion object {
        @Suppress("UNUSED_PARAMETER")
        fun fromString(value: String): SmartspaceMode = LawnchairSmartspace

        /**
         * @return The list of all smartspace options
         */
        fun values() = listOf(LawnchairSmartspace, GoogleSmartspace)

        /** The system At a Glance widget when the phone has it, otherwise the built-in one. */
        @JvmStatic
        fun preferred(context: Context): SmartspaceMode =
            if (GoogleSmartspace.isAvailable(context)) GoogleSmartspace else LawnchairSmartspace
    }

    abstract fun isAvailable(context: Context): Boolean
}

object LawnchairSmartspace : SmartspaceMode(
    nameResourceId = R.string.smartspace_mode_lawnchair,
    layoutResourceId = R.layout.smartspace_container,
) {
    override fun toString() = "lawnchair"
    override fun isAvailable(context: Context): Boolean = true
}

/** Hosts the At a Glance widget of the Google app, when it is installed. */
object GoogleSmartspace : SmartspaceMode(
    nameResourceId = R.string.smartspace_mode_lawnchair,
    layoutResourceId = R.layout.smartspace_legacy,
) {
    override fun toString(): String = "google"

    override fun isAvailable(context: Context): Boolean =
        io.github.mininxd.pecellauncher.nexuslauncher.SmartspaceQsb.findWidgetProvider(context) != null
}
