/*
 * Copyright 2026 mininxd
 * Licensed under the Apache License, Version 2.0 (http://www.apache.org/licenses/LICENSE-2.0).
 */

package io.github.mininxd.pecellauncher.ui.preferences.components.controls

import androidx.compose.runtime.Composable

class ListPreferenceEntry<T>(
    val value: T,
    val enabled: Boolean = true,
    val endWidget: (@Composable () -> Unit)? = null,
    val label: @Composable () -> String,
)
