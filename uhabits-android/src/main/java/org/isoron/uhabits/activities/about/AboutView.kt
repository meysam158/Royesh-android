/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier
 * This file is part of the upstream Loop Habit Tracker project.
 * Customized for Royesh.
 */
package org.isoron.uhabits.activities.about

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.widget.FrameLayout
import org.isoron.uhabits.BuildConfig
import org.isoron.uhabits.R
import org.isoron.uhabits.core.models.PaletteColor
import org.isoron.uhabits.databinding.AboutBinding
import org.isoron.uhabits.utils.applyBottomInset
import org.isoron.uhabits.utils.applyRootViewInsets
import org.isoron.uhabits.utils.currentTheme
import org.isoron.uhabits.utils.setupToolbar

@SuppressLint("ViewConstructor")
class AboutView(
    context: Context,
    private val screen: AboutScreen
) : FrameLayout(context) {

    private val binding = AboutBinding.inflate(LayoutInflater.from(context))

    init {
        addView(binding.root)
        setupToolbar(
            toolbar = binding.toolbar,
            color = PaletteColor(11),
            title = "درباره رویش",
            theme = currentTheme()
        )
        binding.tvVersion.text = "نسخه ${BuildConfig.VERSION_NAME}"
        binding.outerLinearLayout.applyBottomInset()
        applyRootViewInsets()
    }
}
