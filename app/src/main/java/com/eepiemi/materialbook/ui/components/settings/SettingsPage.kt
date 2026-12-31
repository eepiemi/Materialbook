package com.eepiemi.materialbook.ui.components.settings

import androidx.annotation.StringRes
import com.eepiemi.materialbook.R

enum class SettingsPage(@param:StringRes val title: Int) {
    Main(R.string.materialbook_settings),
    ContentMedia(R.string.content_media_title),
    CustomizeFeed(R.string.customize_feed_title),
    LayoutDisplay(R.string.layout_display_title),
    Appearance(R.string.appearance_title),
    Updates(R.string.updates_title),
    Debug(R.string.debug_title);

    val parent: SettingsPage
        get() = Main
}
