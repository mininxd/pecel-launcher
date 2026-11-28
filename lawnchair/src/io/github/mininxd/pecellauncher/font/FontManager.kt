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

package io.github.mininxd.pecellauncher.font

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.core.content.res.use
import com.android.launcher3.R
import com.android.launcher3.util.MainThreadInitializedObject
import com.android.launcher3.util.SafeCloseable

/**
 * Applies the device's system fonts to launcher text, like the stock Pixel launcher does with
 * the system font. There is no font customization.
 */
class FontManager private constructor(@Suppress("UNUSED_PARAMETER") context: Context) : SafeCloseable {

    private val regular: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    private val medium: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    private fun typefaceFor(@IdRes type: Int, style: Int): Typeface? {
        val base = when (type) {
            R.id.font_base_icon, R.id.font_heading, R.id.font_body -> regular
            R.id.font_button, R.id.font_heading_medium, R.id.font_body_medium -> medium
            else -> return null
        }
        return if (style >= 0 && android.os.Build.VERSION.SDK_INT >= 28) {
            Typeface.create(base, style.coerceIn(1, 1000), false)
        } else {
            base
        }
    }

    fun overrideFont(textView: TextView, attrs: AttributeSet?) {
        try {
            val context = textView.context
            var fontType = -1
            var fontWeight = -1
            var ap = -1
            context.obtainStyledAttributes(attrs, R.styleable.CustomFont).use { a ->
                fontType = a.getResourceId(R.styleable.CustomFont_customFontType, -1)
                fontWeight = a.getInt(R.styleable.CustomFont_customFontWeight, -1)
                ap = a.getResourceId(R.styleable.CustomFont_android_textAppearance, -1)
            }
            if (ap != -1) {
                context.obtainStyledAttributes(ap, R.styleable.CustomFont).use { a ->
                    if (fontType == -1) fontType = a.getResourceId(R.styleable.CustomFont_customFontType, -1)
                    if (fontWeight == -1) fontWeight = a.getInt(R.styleable.CustomFont_customFontWeight, -1)
                }
            }
            if (fontType != -1) setCustomFont(textView, fontType, fontWeight)
        } catch (_: Exception) {
        }
    }

    @JvmOverloads
    fun setCustomFont(textView: TextView, @IdRes type: Int, style: Int = -1) {
        val typeface = typefaceFor(type, style) ?: return
        if (textView.typeface != typeface) textView.typeface = typeface
    }

    override fun close() {}

    companion object {
        @JvmField
        val INSTANCE = MainThreadInitializedObject(::FontManager)
    }
}
