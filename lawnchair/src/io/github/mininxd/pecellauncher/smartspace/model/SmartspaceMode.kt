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
        fun values() = listOf<SmartspaceMode>(LawnchairSmartspace)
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
