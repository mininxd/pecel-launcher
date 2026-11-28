/*
 * Copyright 2026 mininxd
 * Licensed under the Apache License, Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0).
 */

package io.github.mininxd.pecellauncher.ui.preferences.components

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.android.launcher3.notification.NotificationListener
import com.android.launcher3.util.SettingsCache
import com.android.launcher3.util.SettingsCache.NOTIFICATION_BADGING_URI
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

/** Values for showing hidden apps in search results. */
object HiddenAppsInSearch {
    const val NEVER = "off"
    const val IF_NAME_TYPED = "if_name_typed"
    const val ALWAYS = "on"
}

/** Values for the launcher theme. */
object ThemeChoice {
    const val LIGHT = "light"
    const val DARK = "dark"
    const val SYSTEM = "system"
}

fun notificationDotsEnabled(context: Context) = callbackFlow {
    val observer = SettingsCache.OnChangeListener {
        trySend(SettingsCache.INSTANCE.get(context).getValue(NOTIFICATION_BADGING_URI))
    }
    val settingsCache = SettingsCache.INSTANCE.get(context)
    observer.onSettingsChanged(false)
    settingsCache.register(NOTIFICATION_BADGING_URI, observer)
    awaitClose { settingsCache.unregister(NOTIFICATION_BADGING_URI, observer) }
}

fun isNotificationServiceEnabled(context: Context): Boolean {
    val enabledListeners = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    val myListener = ComponentName(context, NotificationListener::class.java)
    return enabledListeners != null &&
        (enabledListeners.contains(myListener.flattenToString()) || enabledListeners.contains(myListener.flattenToShortString()))
}
