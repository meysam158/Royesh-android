package org.isoron.uhabits.utils

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import org.isoron.uhabits.R
import java.util.Locale

/** Royesh is Persian only, whatever the language of the device. */
object AppLocale {
    fun wrap(base: Context): Context {
        val locale = Locale("fa", "IR")
        Locale.setDefault(locale)

        // Preserve the device configuration (density, font scale, night mode,
        // screen size, etc.) and override only the app locale.
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return base.createConfigurationContext(config)
    }
}

object AppFonts {
    fun regular(context: Context): Typeface = context.resources.getFont(R.font.vazirmatn_regular)
    fun bold(context: Context): Typeface = context.resources.getFont(R.font.vazirmatn_bold)
}

/** Accepts numbers typed with Persian or Arabic digits. */
fun String.toLatinNumber(): String = map { c ->
    when (c) {
        in '۰'..'۹' -> '0' + (c - '۰')
        in '٠'..'٩' -> '0' + (c - '٠')
        '٫' -> '.'
        else -> c
    }
}.joinToString("")
